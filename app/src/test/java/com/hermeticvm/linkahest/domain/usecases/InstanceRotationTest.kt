package com.hermeticvm.linkahest.domain.usecases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class InstanceRotationTest {
    @Test
    fun startsWithUsedInstanceAndCyclesThroughAlternatives() {
        val rotation = InstanceRotation.of(
            transformedUrl = "https://xnotme.com/jack/status/20?s=1",
            usedInstance = "xnotme.com",
            alternatives = listOf("xnotme.com", "nitter.mie.foundation", "xitter.cf")
        )!!

        assertEquals("https://xnotme.com/jack/status/20?s=1", rotation.url)
        assertEquals("https://nitter.mie.foundation/jack/status/20?s=1", rotation.next().url)
        assertEquals("https://xitter.cf/jack/status/20?s=1", rotation.next().next().url)
        assertEquals(rotation.url, rotation.next().next().next().url)
    }

    @Test
    fun keepsCustomInstanceFirstEvenWithPath() {
        val rotation = InstanceRotation.of(
            transformedUrl = "https://example.org/nitter/jack",
            usedInstance = "example.org/nitter",
            alternatives = listOf("xnotme.com")
        )!!

        assertEquals("https://xnotme.com/jack", rotation.next().url)
    }

    @Test
    fun refusesUrlsNotBuiltFromTheInstance() {
        assertNull(InstanceRotation.of("https://youtube.com/watch?v=x", "inv.example", listOf("inv.example")))
    }

    @Test
    fun singleInstanceCannotRotate() {
        assertFalse(InstanceRotation.of("https://a.example/x", "a.example", listOf("a.example"))!!.canRotate)
    }
}
