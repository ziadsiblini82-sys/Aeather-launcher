package com.aether.os.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherModulesConfigTest {

    @Test
    fun catalogContainsAllTwentyThreeModules() {
        assertEquals(25, AetherModuleCatalog.all.size)
        assertEquals(25, AetherModuleId.entries.size)
    }

    @Test
    fun disablingModulePreservesCustomConfig() {
        val customized = AetherModulesConfig()
            .updateState(AetherModuleId.EDGE_LIGHTING) { it.copy(enabled = true, intensity = 0.92f, styleVariant = "Glass") }
        val disabled = customized.withEnabled(AetherModuleId.EDGE_LIGHTING, false)
        assertFalse(disabled.isEnabled(AetherModuleId.EDGE_LIGHTING))
        assertEquals(0.92f, disabled.stateOf(AetherModuleId.EDGE_LIGHTING).intensity, 0.001f)
        assertEquals("Glass", disabled.stateOf(AetherModuleId.EDGE_LIGHTING).styleVariant)
    }

    @Test
    fun dependentsDetectsEnabledDependentModules() {
        val cfg = AetherModulesConfig()
            .withEnabled(AetherModuleId.BACKUP, true)
            .withEnabled(AetherModuleId.SYNC, true)
        val deps = cfg.dependentsOf(AetherModuleId.BACKUP).map { it.id }
        assertTrue(deps.contains(AetherModuleId.SYNC))
    }

    @Test
    fun disableAllOptionalDropsActiveCountAndRamBudgetToZero() {
        val cfg = AetherModulesConfig().disableAllOptional()
        assertEquals(0, cfg.activeCount())
        assertEquals(0, cfg.estimatedRamMb())
    }
}
