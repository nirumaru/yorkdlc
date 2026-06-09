package com.example.yorkdlc.unit

import org.junit.Assert.*
import org.junit.Test

/**
 * Tests the flavour-score average arithmetic that mirrors what
 * MealItemDao.avgFlavourScore() computes in SQL.
 * The DB-backed accuracy is verified in integration tests.
 */
class RestaurantFlavourAverageTest {

    private fun avg(scores: List<Int>): Double =
        if (scores.isEmpty()) 0.0 else scores.map { it.toDouble() }.average()

    @Test
    fun singleScoreAverageEqualsThatScore() {
        assertEquals(4.0, avg(listOf(4)), 0.001)
    }

    @Test
    fun averageAcrossTwoMealsIsCorrect() {
        // e.g. meal 1: scores [5, 3], meal 2: scores [4, 2] → avg of all = 3.5
        assertEquals(3.5, avg(listOf(5, 3, 4, 2)), 0.001)
    }

    @Test
    fun fractionalAverageIsPreserved() {
        assertEquals(1.5, avg(listOf(1, 2)), 0.001)
    }

    @Test
    fun allMaxScoresReturn5() {
        assertEquals(5.0, avg(listOf(5, 5, 5)), 0.001)
    }

    @Test
    fun allMinScoresReturn1() {
        assertEquals(1.0, avg(listOf(1, 1, 1)), 0.001)
    }

    @Test
    fun emptyScoreListReturnsZero() {
        assertEquals(0.0, avg(emptyList()), 0.001)
    }
}
