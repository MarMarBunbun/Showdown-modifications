package drai.dev.gravelsextendedbattles.showdown

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ShowdownTypeChartTest {
    private fun chart(file: String): Map<String, Map<String, Float>> {
        val text = javaClass.getResourceAsStream("/drai/dev/gravelsextendedbattles/$file")!!.use { it.readBytes().decodeToString() }
        return ShowdownTypeChart.parse(text)
    }

    @Test
    fun `reads every type of both charts against every type`() {
        for (file in listOf("typechart.js", "typechart2.js")) {
            val chart = chart(file)
            // GEB's 31 types and Stellar, the Tera type
            assertEquals(32, chart.size, file)
            chart.forEach { (defender, row) -> assertTrue(chart.keys.containsAll(row.keys), "$file: $defender") }
            // Every matchup is there, except Mystery on Light in typechart2.js
            val missing = chart.values.sumOf { row -> chart.size - row.size }
            assertEquals(if (file == "typechart2.js") 1 else 0, missing, file)
        }
    }

    @Test
    fun `turns Showdown's codes into multipliers`() {
        val chart = chart("typechart.js")
        assertEquals(2f, chart["grass"]!!["fire"])
        assertEquals(0.5f, chart["fire"]!!["grass"])
        assertEquals(0f, chart["ghost"]!!["normal"])
        assertEquals(1f, chart["water"]!!["normal"])
        // GEB's own types
        assertEquals(2f, chart["nuclear"]!!["fire"])
        assertEquals(0.5f, chart["nuclear"]!!["plastic"])
        assertEquals(0f, chart["nuclear"]!!["nuclear"])
    }

    @Test
    fun `leaves out weather and status immunities`() {
        val nuclear = chart("typechart.js")["nuclear"]!!
        assertFalse("fallout" in nuclear)
        assertNull(ShowdownTypeChart.parse("const TypeChart = {\n    fire: {\n        damageTaken: { brn: 3, Water: 1 },\n    },\n};")["fire"]!!["brn"])
    }

    @Test
    fun `a matchup the chart leaves out is neutral, a type it lacks is unknown`() {
        val chart = chart("typechart2.js")
        assertEquals(1f, ShowdownTypeChart.multiplier(chart, "Mystery", "light"))
        assertEquals(2f, ShowdownTypeChart.multiplier(chart, "FIRE", "Grass"))
        assertNull(ShowdownTypeChart.multiplier(chart, "sugar", "grass"))
        assertNull(ShowdownTypeChart.multiplier(chart, "fire", "sugar"))
    }
}
