package com.karmas.rpglife.domain

import com.karmas.rpglife.data.ActivityEntity

data class ActivityReward(
    val totalXp: Int,
    val skillXp: Int,
    val capped: Boolean,
    val breakdown: String
)

data class LibraryReward(val xp: Int, val skillId: String, val label: String)

/**
 * Cálculo transparente de recompensas. Nunca modifica la fórmula de niveles:
 * solo entrega XP, que luego ExperienceManager reparte.
 */
object RewardEngine {

    fun activityReward(
        activity: ActivityEntity,
        quantity: Int,
        minutes: Int,
        xpAlreadyToday: Int = 0
    ): ActivityReward {
        val units: Int = when (activity.modality) {
            "TIME" -> minutes.coerceAtLeast(1)
            "COMPLETION" -> 1
            else -> quantity.coerceAtLeast(1)
        }
        val raw = activity.baseXp + units * activity.xpPerUnit
        val cap = activity.dailyLimitXp
        val remaining = if (cap != null && cap > 0) (cap - xpAlreadyToday).coerceAtLeast(0) else Int.MAX_VALUE
        val xp = raw.coerceAtMost(remaining)
        val skillXp = if (xp > 0) (xp / 2).coerceAtLeast(1) else 0
        val unitLabel = modalityUnitLabel(activity.modality)
        val base = buildString {
            append(activity.baseXp).append(" base")
            if (activity.xpPerUnit > 0 && activity.modality != "COMPLETION") {
                append(" + ").append(units).append(" ").append(unitLabel)
                append(" × ").append(activity.xpPerUnit)
            }
            append(" = ").append(raw).append(" XP")
        }
        val breakdown = when {
            xp == raw -> base
            xp == 0 -> "$base · Límite diario alcanzado (0 XP)"
            else -> "$base · Límite diario: se otorgan $xp XP (restante $xp/$cap hoy)"
        }
        return ActivityReward(totalXp = xp, skillXp = skillXp, capped = xp < raw, breakdown = breakdown)
    }

    fun modalityUnitLabel(modality: String): String = when (modality) {
        "TIME" -> "min"
        "PAGES" -> "pág."
        "CHAPTERS" -> "cap."
        "COMPLETION" -> "completado"
        else -> "uds."
    }

    fun modalityTitle(modality: String): String = when (modality) {
        "TIME" -> "Por tiempo"
        "PAGES" -> "Por páginas"
        "CHAPTERS" -> "Por capítulos"
        "COMPLETION" -> "Por objetivo completado"
        else -> "Por cantidad"
    }

    fun libraryReward(kind: String): LibraryReward = when (kind) {
        "BOOK" -> LibraryReward(100, "sabiduria", "Libro terminado")
        "AUDIOBOOK" -> LibraryReward(60, "sabiduria", "Audiolibro terminado")
        "GAME" -> LibraryReward(80, "concentracion", "Videojuego completado")
        "COURSE" -> LibraryReward(150, "intelecto", "Curso o proyecto terminado")
        else -> LibraryReward(50, "disciplina", "Objetivo completado")
    }
}
