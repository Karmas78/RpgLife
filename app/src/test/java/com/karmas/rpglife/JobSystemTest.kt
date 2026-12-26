package com.karmas.rpglife

import com.karmas.rpglife.data.CharacterClass
import com.karmas.rpglife.domain.JobSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JobSystemTest {

    @Test
    fun `progresion normal en sus cuatro etapas`() {
        assertEquals("Aprendiz", JobSystem.jobFor(CharacterClass.WARRIOR, 1, 0).name)
        assertEquals("Aprendiz", JobSystem.jobFor(CharacterClass.WARRIOR, 9, 0).name)
        assertEquals("Guerrero", JobSystem.jobFor(CharacterClass.WARRIOR, 10, 0).name)
        assertEquals("Guerrero", JobSystem.jobFor(CharacterClass.WARRIOR, 29, 0).name)
        assertEquals("Caballero", JobSystem.jobFor(CharacterClass.WARRIOR, 30, 0).name)
        assertEquals("Caballero", JobSystem.jobFor(CharacterClass.WARRIOR, 69, 0).name)
        assertEquals("Lord Caballero", JobSystem.jobFor(CharacterClass.WARRIOR, 70, 0).name)
        assertEquals("Lord Caballero", JobSystem.jobFor(CharacterClass.WARRIOR, 99, 0).name)
        assertEquals("warrior_s3", JobSystem.jobFor(CharacterClass.WARRIOR, 70, 0).spriteKey)
    }

    @Test
    fun `las cuatro ramas cambian de nombre y sprite`() {
        assertEquals("Mago", JobSystem.jobFor(CharacterClass.MAGE, 10, 0).name)
        assertEquals("Brujo", JobSystem.jobFor(CharacterClass.MAGE, 30, 0).name)
        assertEquals("Archimago", JobSystem.jobFor(CharacterClass.MAGE, 70, 0).name)
        assertEquals("Pícaro", JobSystem.jobFor(CharacterClass.ROGUE, 10, 0).name)
        assertEquals("Asesino", JobSystem.jobFor(CharacterClass.ROGUE, 30, 0).name)
        assertEquals("Asesino Cruz", JobSystem.jobFor(CharacterClass.ROGUE, 70, 0).name)
        assertEquals("Sacerdote", JobSystem.jobFor(CharacterClass.PRIEST, 10, 0).name)
        assertEquals("Sumo Sacerdote", JobSystem.jobFor(CharacterClass.PRIEST, 30, 0).name)
        assertEquals("Alto Sacerdote", JobSystem.jobFor(CharacterClass.PRIEST, 70, 0).name)
        assertEquals("priest_s3", JobSystem.jobFor(CharacterClass.PRIEST, 70, 0).spriteKey)
    }

    @Test
    fun `al renacer se reinicia el arbol de profesiones`() {
        val reborn = JobSystem.jobFor(CharacterClass.WARRIOR, 1, 1)
        assertEquals("Alto Aprendiz", reborn.name)
        assertEquals("high_novice", reborn.spriteKey)
        assertEquals("Alto Guerrero", JobSystem.jobFor(CharacterClass.WARRIOR, 10, 1).name)
        assertEquals(50, JobSystem.jobFor(CharacterClass.WARRIOR, 10, 1).nextLevel)
        assertEquals("Lord Caballero Supremo", JobSystem.jobFor(CharacterClass.WARRIOR, 50, 1).name)
        assertEquals("Lord Caballero Supremo", JobSystem.jobFor(CharacterClass.WARRIOR, 99, 1).name)
        assertEquals("Archimago Supremo", JobSystem.jobFor(CharacterClass.MAGE, 50, 2).name)
    }

    @Test
    fun `camino de profesiones y siguiente cambio`() {
        val path = JobSystem.jobPath(CharacterClass.ROGUE, 0)
        assertEquals(4, path.size)
        assertEquals(listOf("Aprendiz", "Pícaro", "Asesino", "Asesino Cruz"), path.map { it.name })
        val rebornPath = JobSystem.jobPath(CharacterClass.ROGUE, 1)
        assertEquals(3, rebornPath.size)
        assertEquals("Pícaro", JobSystem.nextJob(CharacterClass.ROGUE, 9, 0)?.name)
        assertEquals("Alto Pícaro", JobSystem.nextJob(CharacterClass.ROGUE, 9, 1)?.name)
        assertNull(JobSystem.nextJob(CharacterClass.ROGUE, 70, 0))
        assertTrue(JobSystem.canRebirth(99))
        assertTrue(!JobSystem.canRebirth(98))
    }
}
