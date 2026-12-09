package com.hermeticvm.linkahest.data.models

import com.hermeticvm.linkahest.ui.screens.isRedirectingInstance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultInstancesTest {
    @Test
    fun nitterUsesRedirectorAsDefault() {
        assertEquals("xnotme.com", DefaultInstances.NITTER_INSTANCES.first())
        assertTrue(DefaultInstances.NITTER_INSTANCES.first() in DefaultInstances.NITTER_REDIRECTORS)
    }

    @Test
    fun identifiesNitterRedirectors() {
        assertTrue(isRedirectingInstance("https://xnotme.com/"))
        assertTrue(isRedirectingInstance("xxcancel.com"))
        assertFalse(isRedirectingInstance("twiiit.com"))
    }

    @Test
    fun everyFrontendHasDistinctBuiltInInstances() {
        Frontend.entries.forEach { frontend ->
            assertEquals(frontend.instances.distinct(), frontend.instances)
        }
    }
}
