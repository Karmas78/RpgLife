package com.karmas.rpglife

import com.karmas.rpglife.domain.ExperienceManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExperienceManagerTest {

    @Test
    fun `xp para siguiente nivel es nivel por cien`() {
        assertEquals(100, ExperienceManager.xpForLevel(1))
        assertEquals(200, ExperienceManager.xpForLevel(2))
        assertEquals(1000, ExperienceManager.xpForLevel(10))
        assertEquals(5000, ExperienceManager.xpForLevel(50))
        assertEquals(0, ExperienceManager.xpForLevel(99))
    }

    @Test
    fun `sube un nivel y conserva excedente`() {
        val out = ExperienceManager.apply(level = 1, currentXp = 40, totalXp = 40, gained = 70)
        assertEquals(2, out.level)
        assertEquals(10, out.currentXp)
        assertEquals(110, out.totalXp)
        assertEquals(listOf(2), out.levelsGained)
    }

    @Test
    fun `sube varios niveles conservando excedentes`() {
        // Nivel 1: 100, Nivel 2: 200. Con 100+200+50 = 350 -> nivel 3 con 50 de XP
        val out = ExperienceManager.apply(level = 1, currentXp = 0, totalXp = 0, gained = 350)
        assertEquals(3, out.level)
        assertEquals(50, out.currentXp)
        assertEquals(350L, out.totalXp)
        assertEquals(listOf(2, 3), out.levelsGained)
    }

    @Test
    fun `nivel maximo 99 no permite nivel 100 y sigue sumando xp total`() {
        val out = ExperienceManager.apply(level = 99, currentXp = 10, totalXp = 99999, gained = 500)
        assertEquals(99, out.level)
        assertEquals(510, out.currentXp)
        assertEquals(100499L, out.totalXp)
        assertTrue(out.levelsGained.isEmpty())
    }

    @Test
    fun `xp negativa lanza excepcion`() {
        var threw = false
        try {
            ExperienceManager.apply(1, 0, 0, -5)
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
    }
}
