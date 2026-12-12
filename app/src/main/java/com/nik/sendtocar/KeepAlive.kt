package com.nik.sendtocar

import android.app.Activity
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import java.io.File

/**
 * Everything that keeps the car receiver alive on a head unit that stops background apps.
 *
 * Layers, each one a separate way back:
 *  1. Foreground service with an ongoing notification, START_STICKY, restart on task removed/destroy.
 *  2. Watchdog alarm every minute and a persisted 15-minute job (both survive a plain process kill).
 *  3. Boot / wake broadcasts (BootReceiver), including FYT and other head-unit ACC-on actions.
 *  4. Notification access: Android itself binds the listener, which starts the receiver.
 *  5. "Navigation (Send to Car)" launcher entry: pick it as the unit's navigation app, it starts the
 *     receiver and opens the map app.
 *  6. Optional: start when a USB device connects (activity start, works even after a force-stop).
 *
 * FYT units force-stop every app that isn't on their whitelist (/oem/app/pwctl_config.xml) when the
 * ignition goes off. A force-stopped app gets no alarms, jobs or broadcasts until something opens it,
 * which is why layers 4 to 6 exist and why the settings screen shows the whitelist state.
 *
 * No wakeup alarms and no wake locks: keeping the unit's CPU awake during sleep makes the MCU cut power
 * (cold boot) and drains the car battery.
 */
object KeepAlive {
    private const val JOB_ID = 4711
    const val FYT_WHITELIST = "/oem/app/pwctl_config.xml"

    fun armAll(ctx: Context) {
        Watchdog.arm(ctx)
        scheduleJob(ctx)
        rebindListener(ctx)
    }

    private fun scheduleJob(ctx: Context) {
        try {
            val js = ctx.getSystemService(JobScheduler::class.java) ?: return
            if (js.allPendingJobs.any { it.id == JOB_ID }) return
            js.schedule(
                JobInfo.Builder(JOB_ID, ComponentName(ctx, KeepAliveJob::class.java))
                    .setPeriodic(15 * 60_000L)
                    .setPersisted(true)
                    .build(),
            )
        } catch (e: Exception) { ProbeLog.i("Keep-alive job not scheduled: $e") }
    }

    /** Brings the receiver back a few seconds after it was removed or destroyed. */
    fun restartSoon(ctx: Context, why: String) {
        if (Prefs(ctx).role != Prefs.CAR) return
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = PendingIntent.getBroadcast(
                ctx, 1, Intent(ctx, WatchdogReceiver::class.java).putExtra("why", why), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            am.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 3_000L, pi)
        } catch (e: Exception) { ProbeLog.i("Restart alarm failed: $e") }
    }

    // ---- Battery optimisation (Doze / app standby)

    fun batteryExempt(ctx: Context): Boolean = Build.VERSION.SDK_INT < 23 ||
        (ctx.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(ctx.packageName)

    @android.annotation.SuppressLint("BatteryLife")
    fun batteryIntent(ctx: Context): Intent =
        if (Build.VERSION.SDK_INT >= 23 && !batteryExempt(ctx))
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}"))
        else Intent(if (Build.VERSION.SDK_INT >= 23) Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS else Settings.ACTION_SETTINGS)

    // ---- Android 8 "background activity" switch (app op RUN_IN_BACKGROUND), Android 9+ background restriction

    fun backgroundAllowed(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 28) {
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            if (am.isBackgroundRestricted) return false
        }
        if (Build.VERSION.SDK_INT < 26) return true
        return try {
            val ops = ctx.getSystemService(AppOpsManager::class.java)
            val mode = if (Build.VERSION.SDK_INT >= 29) ops.unsafeCheckOpNoThrow("android:run_in_background", Process.myUid(), ctx.packageName)
            else @Suppress("DEPRECATION") ops.checkOpNoThrow("android:run_in_background", Process.myUid(), ctx.packageName)
            mode != AppOpsManager.MODE_IGNORED && mode != AppOpsManager.MODE_ERRORED
        } catch (e: Exception) { true }
    }

    fun appDetailsIntent(ctx: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))

    // ---- Notification access: the system binds our listener on boot and when the app comes back

    fun listenerEnabled(ctx: Context): Boolean = try {
        Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners").orEmpty()
            .split(':').any { ComponentName.unflattenFromString(it)?.packageName == ctx.packageName }
    } catch (e: Exception) { false }

    fun listenerIntent(): Intent = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")

    private fun rebindListener(ctx: Context) {
        if (Build.VERSION.SDK_INT < 24 || !listenerEnabled(ctx)) return
        try { NotificationListenerService.requestRebind(ComponentName(ctx, KeepAliveListener::class.java)) }
        catch (e: Exception) { }
    }

    // ---- FYT whitelist of apps the unit does not kill at ignition off

    fun fytWhitelist(ctx: Context): String {
        val f = File(FYT_WHITELIST)
        return try {
            when {
                !f.exists() -> "no FYT whitelist file on this unit ($FYT_WHITELIST)"
                !f.canRead() -> "FYT whitelist exists but can't be read"
                f.readText().contains(ctx.packageName) -> "on the FYT whitelist: the unit won't kill it at ignition off"
                else -> "NOT on the FYT whitelist ($FYT_WHITELIST): the unit kills it at ignition off"
            }
        } catch (e: Exception) { "FYT whitelist: $e" }
    }

    // ---- Optional entry points, switched on/off as components

    fun syncComponents(ctx: Context) {
        val car = Prefs(ctx).role == Prefs.CAR
        setEnabled(ctx, MapLauncherActivity::class.java, car && Prefs(ctx).mapLauncher)
        setEnabled(ctx, UsbWakeActivity::class.java, car && Prefs(ctx).usbWake)
    }

    private fun setEnabled(ctx: Context, cls: Class<*>, on: Boolean) {
        try {
            ctx.packageManager.setComponentEnabledSetting(
                ComponentName(ctx, cls),
                if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        } catch (e: Exception) { ProbeLog.i("Can't switch ${cls.simpleName}: $e") }
    }

    /** First time the car screen opens: ask for the battery exemption once (a system dialog). */
    fun askOnce(ctx: Context) {
        val prefs = Prefs(ctx)
        if (prefs.askedBattery || batteryExempt(ctx)) return
        prefs.askedBattery = true
        open(ctx, batteryIntent(ctx))
    }

    fun open(ctx: Context, i: Intent) {
        try { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (e: Exception) {
            ProbeLog.i("Can't open ${i.action}: $e")
            try { ctx.startActivity(appDetailsIntent(ctx).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e2: Exception) { }
        }
    }

    fun status(ctx: Context): List<String> = listOf(
        "Battery optimisation: ${if (batteryExempt(ctx)) "exempt" else "ON (may stop the receiver)"}",
        "Background activity: ${if (backgroundAllowed(ctx)) "allowed" else "RESTRICTED"}",
        "Notification access: ${if (listenerEnabled(ctx)) "on" else "off"}",
        "Navigation launcher: ${if (Prefs(ctx).mapLauncher) "on" else "off"}, USB start: ${if (Prefs(ctx).usbWake) "on" else "off"}",
        "Whitelist: ${fytWhitelist(ctx)}",
    )

    /** Shared by the wake activities and the job. */
    fun wake(ctx: Context, via: String) {
        ProbeLog.init(ctx)
        if (Prefs(ctx).role != Prefs.CAR) return
        if (!CarService.running) { ProbeLog.i("Started by $via"); CarService.start(ctx) }
    }
}

/** Every 15 minutes, persisted across reboots. A second watchdog next to the 1-minute alarm. */
class KeepAliveJob : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean { KeepAlive.wake(this, "keep-alive job"); return false }
    override fun onStopJob(params: JobParameters?): Boolean = true
}

/**
 * Never reads notifications. With notification access on, Android binds this service at boot and
 * rebinds it when the app process comes back, and each bind starts the receiver.
 */
class KeepAliveListener : NotificationListenerService() {
    override fun onCreate() { super.onCreate(); KeepAlive.wake(this, "notification access") }
    override fun onListenerConnected() { KeepAlive.wake(this, "notification access") }
}

/**
 * "Navigation (Send to Car)" in the app list: starts the receiver, then opens the chosen map app.
 * Set it as the unit's navigation app so the NAVI button and navigation-at-boot also start the receiver.
 */
class MapLauncherActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KeepAlive.wake(this, "navigation launcher")
        val e = Prefs(this).navEngine
        val pkg = (if (e == NavEngine.ASK) null else Nav.installedPackage(this, e)) ?: Nav.installedPackage(this, NavEngine.WAZE)
        val launch = pkg?.let { packageManager.getLaunchIntentForPackage(it) } ?: Intent(this, MainActivity::class.java)
        try { startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (ex: Exception) { ProbeLog.i("Navigation launcher: $ex") }
        finish()
    }
}

/** Opened by Android when a USB device connects (if switched on): starts the receiver, shows nothing. */
class UsbWakeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KeepAlive.wake(this, "USB device connected")
        finish()
    }
}
