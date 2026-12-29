package com.aether.os.core.model

import org.junit.Assert.assertTrue
import org.junit.Test

class AetherEngineBudgetTest {

    @Test
    fun performanceProfileEnumHasExpectedThreeTiers() {
        val tiers = PerformanceProfile.entries.map { it.name }
        assertTrue(tiers.contains("LITE"))
        assertTrue(tiers.contains("BALANCED"))
        assertTrue(tiers.contains("ULTRA"))
    }
}
