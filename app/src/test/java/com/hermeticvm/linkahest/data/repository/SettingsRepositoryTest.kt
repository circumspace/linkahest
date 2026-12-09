package com.hermeticvm.linkahest.data.repository

import com.hermeticvm.linkahest.data.models.DefaultInstances
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsRepositoryTest {
    @Test
    fun migratesRemovedBuiltInNitterInstancesToCurrentDefault() {
        listOf(
            null,
            "farside.link/nitter",
            "twiiit.com",
            "nitter.privacyredirect.com",
            "nitter.net",
            "nitter.space",
            "nitter.meowing.monster",
            "nitter.xitter.cc",
            "xxcancel.com"
        ).forEach { instance ->
            assertEquals("xnotme.com", migrateNitterInstance(instance))
        }
    }

    @Test
    fun preservesOtherNitterInstances() {
        assertEquals("nitter.example.com", migrateNitterInstance("nitter.example.com"))
        assertEquals("nitter.tiekoetter.com", migrateNitterInstance("nitter.tiekoetter.com"))
    }

    @Test
    fun migratesRetiredInstancesForOtherFrontends() {
        assertEquals(
            DefaultInstances.INVIDIOUS_INSTANCES.first(),
            migrateInstance("inv.thepixora.com", setOf("inv.thepixora.com"), DefaultInstances.INVIDIOUS_INSTANCES)
        )
        assertEquals(
            "redlib.example.com",
            migrateInstance("redlib.example.com", setOf("redlib.cow.rip"), DefaultInstances.REDLIB_INSTANCES)
        )
    }
}
