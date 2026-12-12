package com.nik.sendtocar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RelayCryptoTest {

    private val code = "ABCD2345"

    @Test fun roundTrip() {
        val text = """{"id":"1","type":"place","code":"ABCD2345","name":"Café Nero"}"""
        assertEquals(text, RelayCrypto.open(code, RelayCrypto.seal(code, text)))
    }

    @Test fun sealedTextHidesTheMessage() {
        val sealed = RelayCrypto.seal(code, "Louvre Abu Dhabi")
        assertFalse(sealed.contains("Louvre"))
        assertNotEquals(sealed, RelayCrypto.seal(code, "Louvre Abu Dhabi"))
    }

    @Test fun wrongCodeCannotOpen() {
        assertNull(RelayCrypto.open("ZZZZ9999", RelayCrypto.seal(code, "hello")))
    }

    @Test fun tamperedMessageIsRejected() {
        val sealed = RelayCrypto.seal(code, "hello")
        val flipped = sealed.dropLast(2) + (if (sealed[sealed.length - 2] == 'A') 'B' else 'A') + sealed.last()
        assertNull(RelayCrypto.open(code, flipped))
    }

    @Test fun plainMessagesAreRejected() {
        assertNull(RelayCrypto.open(code, """{"id":"1","type":"ping","code":"ABCD2345"}"""))
    }

    @Test fun topicIsStableAndDoesNotNameTheCode() {
        val topic = RelayCrypto.topic(code)
        assertEquals(topic, RelayCrypto.topic(code.lowercase()))
        assertFalse(topic.contains(code.lowercase()))
        assertTrue(topic.matches(Regex("stc-[0-9a-f]{24}")))
        assertNotEquals(topic, RelayCrypto.topic("ZZZZ9999"))
    }

    @Test fun reportPartFitsUnderTheRelayLimit() {
        val part = "R1700000000000 1/9\n" + "x".repeat(2500)
        assertTrue(RelayCrypto.seal(code, part).toByteArray().size < 4096)
    }
}
