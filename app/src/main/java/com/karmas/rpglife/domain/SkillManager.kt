package com.karmas.rpglife.domain

/**
 * Progresión independiente de habilidades. Misma fórmula que el personaje,
 * centralizada aquí para no acoplarla a la UI ni al repositorio.
 */
object SkillManager {
    const val MAX_LEVEL = 99

    fun xpForLevel(level: Int): Int {
        if (level >= MAX_LEVEL) return 0
        return level.coerceAtLeast(1) * 100
    }

    fun fromTotalXp(totalXp: Long): XpOutcome {
        var remaining = totalXp.coerceAtLeast(0L)
        var level = 1
        while (level < MAX_LEVEL && remaining >= xpForLevel(level)) {
            remaining -= xpForLevel(level)
            level += 1
        }
        return XpOutcome(level = level, currentXp = remaining.toInt().coerceAtLeast(0), totalXp = totalXp.coerceAtLeast(0L))
    }

    fun apply(level: Int, currentXp: Int, totalXp: Long, gained: Int): XpOutcome {
        require(gained >= 0) { "La experiencia de habilidad no puede ser negativa" }
        var l = level.coerceIn(1, MAX_LEVEL)
        var xp = currentXp.coerceAtLeast(0) + gained
        val total = totalXp.coerceAtLeast(0L) + gained
        val gainedLevels = mutableListOf<Int>()
        while (l < MAX_LEVEL && xp >= xpForLevel(l)) {
            xp -= xpForLevel(l)
            l += 1
            gainedLevels.add(l)
        }
        return XpOutcome(level = l, currentXp = xp, totalXp = total, levelsGained = gainedLevels)
    }
}
