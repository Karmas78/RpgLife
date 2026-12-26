package com.karmas.rpglife

import com.karmas.rpglife.domain.SkillManager
import org.junit.Assert.assertEquals
import org.junit.Test

class SkillManagerTest {
    @Test
    fun `progresion de habilidad independiente`() {
        val out = SkillManager.apply(level = 1, currentXp = 90, totalXp = 90, gained = 20)
        assertEquals(2, out.level)
        assertEquals(10, out.currentXp)
        assertEquals(110L, out.totalXp)
        assertEquals(listOf(2), out.levelsGained)
    }

    @Test
    fun `xp de habilidad por nivel`() {
        assertEquals(100, SkillManager.xpForLevel(1))
        assertEquals(300, SkillManager.xpForLevel(3))
    }
}
