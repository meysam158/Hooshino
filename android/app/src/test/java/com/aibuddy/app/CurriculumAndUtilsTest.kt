package com.aibuddy.app

import com.aibuddy.app.data.curriculum.CurriculumRepository
import com.aibuddy.app.util.PersianUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndUtilsTest {
    @Test
    fun curriculum_has10WorldsAnd100PlusAuthoredLessons() {
        assertEquals(10, CurriculumRepository.worlds.size)
        assertEquals(500, CurriculumRepository.totalBlueprintCount)
        assertTrue(
            "Expected at least 100 authored lessons, found ${CurriculumRepository.totalAuthoredCount}",
            CurriculumRepository.totalAuthoredCount >= 100
        )
    }

    @Test
    fun allAuthoredLessons_haveConceptsAndExercises() {
        CurriculumRepository.authoredLessons.forEach { lesson ->
            assertTrue("Missing concepts in ${lesson.id}", lesson.conceptCards.isNotEmpty())
            assertTrue("Missing exercises in ${lesson.id}", lesson.exercises.isNotEmpty())
        }
    }

    @Test
    fun persianDigits_convertCorrectly() {
        assertEquals("۱۲۳۴۵", PersianUtils.toPersianDigits(12345))
        assertEquals("۱،۲۵۰", PersianUtils.formatNumber(1250))
    }
}
