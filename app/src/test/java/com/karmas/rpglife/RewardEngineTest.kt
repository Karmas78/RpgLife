package com.karmas.rpglife

import com.karmas.rpglife.data.ActivityEntity
import com.karmas.rpglife.data.Categories
import com.karmas.rpglife.domain.RewardEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardEngineTest {
    private val bike = ActivityEntity(
        id = "bicicleta", name = "Bicicleta", description = "", category = Categories.FISICA,
        baseXp = 10, skillId = "vitalidad", modality = "TIME", xpPerUnit = 2, dailyLimitXp = 240
    )

    @Test
    fun `recompensa por tiempo base mas minutos por unidad`() {
        val r = RewardEngine.activityReward(bike, quantity = 1, minutes = 30, xpAlreadyToday = 0)
        assertEquals(70, r.totalXp)
        assertEquals(35, r.skillXp)
        assertFalse(r.capped)
        assertTrue(r.breakdown.contains("10 base"))
        assertTrue(r.breakdown.contains("70 XP"))
    }

    @Test
    fun `limite diario recorta la recompensa`() {
        val r = RewardEngine.activityReward(bike, quantity = 1, minutes = 30, xpAlreadyToday = 200)
        assertEquals(40, r.totalXp)
        assertTrue(r.capped)
    }

    @Test
    fun `limite diario alcanzado devuelve cero`() {
        val r = RewardEngine.activityReward(bike, quantity = 1, minutes = 30, xpAlreadyToday = 240)
        assertEquals(0, r.totalXp)
        assertEquals(0, r.skillXp)
        assertTrue(r.capped)
    }

    @Test
    fun `actividad de completado ignora cantidad y usa xp base`() {
        val movie = ActivityEntity(
            id = "pelicula", name = "Película", description = "", category = Categories.ENTRETENIMIENTO,
            baseXp = 40, skillId = "concentracion", modality = "COMPLETION", xpPerUnit = 0, dailyLimitXp = 40
        )
        val r = RewardEngine.activityReward(movie, quantity = 5, minutes = 120, xpAlreadyToday = 0)
        assertEquals(40, r.totalXp)
        assertEquals(20, r.skillXp)
    }
}
