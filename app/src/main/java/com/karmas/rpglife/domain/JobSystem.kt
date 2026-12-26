package com.karmas.rpglife.domain

import com.karmas.rpglife.data.CharacterClass

/**
 * Sistema de profesiones inspirado en los RPG clásicos (Novato → 1.ª → 2.ª → 3.ª)
 * y con renacimiento al nivel máximo.
 *
 * Ciclo normal (rebirths = 0):
 *   1-9    Aprendiz
 *   10-29  1.ª profesión (Guerrero / Mago / Pícaro / Sacerdote)
 *   30-69  2.ª profesión (Caballero / Brujo / Asesino / Sumo Sacerdote)
 *   70-99  profesión máxima (Lord Caballero / Archimago / Asesino Cruz / Alto Sacerdote)
 *
 * Ciclo renacido (rebirths >= 1):
 *   1-9    Alto Aprendiz
 *   10-49  profesión alta (Alto Guerrero / Alto Mago / Alto Pícaro / Alto Sacerdote)
 *   50-99  profesión trascendente (Lord Caballero Supremo / Archimago Supremo / ...)
 */
data class JobInfo(
    val name: String,
    val stage: Int,
    val spriteKey: String,
    val minLevel: Int,
    val nextLevel: Int?,
    val description: String
) {
    val isMaxInCycle: Boolean get() = nextLevel == null
}

object JobSystem {
    const val MAX_LEVEL = 99
    const val FIRST_ADVANCE_LEVEL = 10
    const val SECOND_ADVANCE_LEVEL = 30
    const val THIRD_ADVANCE_LEVEL = 70
    const val REBORN_ADVANCE_LEVEL = 10
    const val REBORN_TRANSCEND_LEVEL = 50

    private val FIRST_NAMES = mapOf(
        CharacterClass.WARRIOR to "Guerrero",
        CharacterClass.MAGE to "Mago",
        CharacterClass.ROGUE to "Pícaro",
        CharacterClass.PRIEST to "Sacerdote"
    )
    private val SECOND_NAMES = mapOf(
        CharacterClass.WARRIOR to "Caballero",
        CharacterClass.MAGE to "Brujo",
        CharacterClass.ROGUE to "Asesino",
        CharacterClass.PRIEST to "Sumo Sacerdote"
    )
    private val THIRD_NAMES = mapOf(
        CharacterClass.WARRIOR to "Lord Caballero",
        CharacterClass.MAGE to "Archimago",
        CharacterClass.ROGUE to "Asesino Cruz",
        CharacterClass.PRIEST to "Alto Sacerdote"
    )
    private val HIGH_FIRST_NAMES = mapOf(
        CharacterClass.WARRIOR to "Alto Guerrero",
        CharacterClass.MAGE to "Alto Mago",
        CharacterClass.ROGUE to "Alto Pícaro",
        CharacterClass.PRIEST to "Alto Sacerdote"
    )
    private val TRANSCENDENT_NAMES = mapOf(
        CharacterClass.WARRIOR to "Lord Caballero Supremo",
        CharacterClass.MAGE to "Archimago Supremo",
        CharacterClass.ROGUE to "Asesino Cruz Supremo",
        CharacterClass.PRIEST to "Alto Sacerdote Supremo"
    )
    private val SECOND_SPRITES = mapOf(
        CharacterClass.WARRIOR to "warrior_s2",
        CharacterClass.MAGE to "mage_s2",
        CharacterClass.ROGUE to "rogue_s2",
        CharacterClass.PRIEST to "priest_s2"
    )
    private val THIRD_SPRITES = mapOf(
        CharacterClass.WARRIOR to "warrior_s3",
        CharacterClass.MAGE to "mage_s3",
        CharacterClass.ROGUE to "rogue_s3",
        CharacterClass.PRIEST to "priest_s3"
    )

    private fun branch(characterClass: String): String =
        CharacterClass.all.firstOrNull { it == characterClass } ?: CharacterClass.WARRIOR

    fun jobFor(characterClass: String, level: Int, rebirths: Int): JobInfo {
        val branch = branch(characterClass)
        val lvl = level.coerceIn(1, MAX_LEVEL)
        val reborn = rebirths > 0
        return if (reborn) {
            when {
                lvl < REBORN_ADVANCE_LEVEL -> JobInfo(
                    name = "Alto Aprendiz", stage = 4, spriteKey = "high_novice",
                    minLevel = 1, nextLevel = REBORN_ADVANCE_LEVEL,
                    description = "Has renacido. Niveles 1–9 antes de elegir una profesión alta."
                )
                lvl < REBORN_TRANSCEND_LEVEL -> JobInfo(
                    name = HIGH_FIRST_NAMES.getValue(branch), stage = 5,
                    spriteKey = SECOND_SPRITES.getValue(branch),
                    minLevel = REBORN_ADVANCE_LEVEL, nextLevel = REBORN_TRANSCEND_LEVEL,
                    description = "Profesión alta del ciclo renacido. Niveles 10–49."
                )
                else -> JobInfo(
                    name = TRANSCENDENT_NAMES.getValue(branch), stage = 6,
                    spriteKey = THIRD_SPRITES.getValue(branch),
                    minLevel = REBORN_TRANSCEND_LEVEL, nextLevel = null,
                    description = "Profesión trascendente. Niveles 50–99; renace al 99 para otra vida."
                )
            }
        } else {
            when {
                lvl < FIRST_ADVANCE_LEVEL -> JobInfo(
                    name = "Aprendiz", stage = 0, spriteKey = "novice",
                    minLevel = 1, nextLevel = FIRST_ADVANCE_LEVEL,
                    description = "Primeros pasos. Todavía no eliges una profesión."
                )
                lvl < SECOND_ADVANCE_LEVEL -> JobInfo(
                    name = FIRST_NAMES.getValue(branch), stage = 1,
                    spriteKey = branch.lowercase(),
                    minLevel = FIRST_ADVANCE_LEVEL, nextLevel = SECOND_ADVANCE_LEVEL,
                    description = "Profesión inicial. Niveles 10–29."
                )
                lvl < THIRD_ADVANCE_LEVEL -> JobInfo(
                    name = SECOND_NAMES.getValue(branch), stage = 2,
                    spriteKey = SECOND_SPRITES.getValue(branch),
                    minLevel = SECOND_ADVANCE_LEVEL, nextLevel = THIRD_ADVANCE_LEVEL,
                    description = "Profesión avanzada. Niveles 30–69."
                )
                else -> JobInfo(
                    name = THIRD_NAMES.getValue(branch), stage = 3,
                    spriteKey = THIRD_SPRITES.getValue(branch),
                    minLevel = THIRD_ADVANCE_LEVEL, nextLevel = null,
                    description = "Profesión máxima del primer ciclo. Niveles 70–99; renace al 99 para continuar."
                )
            }
        }
    }

    /** Profesiones del ciclo actual, en orden de aparición, para mostrar el camino en la ficha. */
    fun jobPath(characterClass: String, rebirths: Int): List<JobInfo> {
        val branch = branch(characterClass)
        return if (rebirths > 0) {
            listOf(
                jobFor(branch, 1, rebirths),
                jobFor(branch, REBORN_ADVANCE_LEVEL, rebirths),
                jobFor(branch, REBORN_TRANSCEND_LEVEL, rebirths)
            )
        } else {
            listOf(
                jobFor(branch, 1, rebirths),
                jobFor(branch, FIRST_ADVANCE_LEVEL, rebirths),
                jobFor(branch, SECOND_ADVANCE_LEVEL, rebirths),
                jobFor(branch, THIRD_ADVANCE_LEVEL, rebirths)
            )
        }
    }

    fun canRebirth(level: Int): Boolean = level >= MAX_LEVEL

    fun nextJob(characterClass: String, level: Int, rebirths: Int): JobInfo? {
        val next = jobFor(characterClass, level, rebirths).nextLevel ?: return null
        return jobFor(characterClass, next, rebirths)
    }
}
