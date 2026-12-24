package com.nik.sendtocar

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * The internet relay runs over a public ntfy server, so the pairing code never appears in it:
 * the topic name is a hash of the code, and every message is sealed with AES-GCM under a key
 * derived from the code. Only a phone and a car that share the code can read or forge messages.
 */
object RelayCrypto {
    private const val PREFIX = "s1:"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private val SALT = "send-to-car relay v1".toByteArray()

    private class Keys(val topic: String, val key: SecretKeySpec)

    private val cache = ConcurrentHashMap<String, Keys>()
    private val random = SecureRandom()

    // PBKDF2 makes guessing the code from a captured message slow. It runs once per code; on a
    // slow head unit that is a fraction of a second, so the result is cached.
    private fun keys(code: String): Keys = cache.getOrPut(code.uppercase(Locale.US)) {
        val spec = PBEKeySpec(code.uppercase(Locale.US).toCharArray(), SALT, 60_000, 256)
        val master = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        val topic = sha256("topic".toByteArray() + master).copyOf(12).joinToString("") { "%02x".format(it) }
        Keys("stc-$topic", SecretKeySpec(sha256("key".toByteArray() + master), "AES"))
    }

    private fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b)

    fun topic(code: String): String = keys(code).topic

    @OptIn(ExperimentalEncodingApi::class)
    fun seal(code: String, text: String): String {
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, keys(code).key, GCMParameterSpec(TAG_BITS, iv))
        return PREFIX + Base64.encode(iv + c.doFinal(text.toByteArray(Charsets.UTF_8)))
    }

    /** Null when the message wasn't sealed with this code, or was changed on the way. */
    @OptIn(ExperimentalEncodingApi::class)
    fun open(code: String, sealed: String): String? = try {
        if (!sealed.startsWith(PREFIX)) null else {
            val raw = Base64.decode(sealed.substring(PREFIX.length).trim())
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, keys(code).key, GCMParameterSpec(TAG_BITS, raw, 0, IV_BYTES))
            String(c.doFinal(raw, IV_BYTES, raw.size - IV_BYTES), Charsets.UTF_8)
        }
    } catch (e: Exception) { null }
}
