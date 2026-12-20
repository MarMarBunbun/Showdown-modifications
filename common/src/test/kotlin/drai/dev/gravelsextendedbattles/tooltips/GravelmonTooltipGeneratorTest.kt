package drai.dev.gravelsextendedbattles.tooltips

import drai.dev.gravelsextendedbattles.tooltips.GravelmonTooltipGenerator.Line
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class GravelmonTooltipGeneratorTest {
    private val lang = mapOf(
        "item.gravelmon.coral_ball.tooltip" to "1× catch rate",
        "item.gravelmon.nuzlocke_ball.tooltip1" to "2.5× catch rate",
        "item.gravelmon.nuzlocke_ball.tooltip2" to "RELEASES YOUR POKEMON WHEN THEY FAINT",
        "item.gravelmon.long_club.tooltip" to "Raises Farfetch'd's critical-hit ratio",
        "item.gravelmon.long_club.tooltip_1" to "Held item",
    )

    private fun lines(vararg bases: String) = GravelmonTooltipGenerator.tooltipLines(bases.toList(), lang::containsKey, lang::get)

    @Test
    fun aBall_IsFoundByItsItem_NotByItsCobblemonBallName() {
        assertEquals(
            listOf(Line("item.gravelmon.coral_ball.tooltip")),
            lines("item.gravelmon.coral_ball.tooltip", "item.cobblemon.coral_ball.tooltip"),
        )
    }

    @Test
    fun numberedLines_WithoutTheBaseLine_AndAShoutedOneIsAWarning() {
        assertEquals(
            listOf(Line("item.gravelmon.nuzlocke_ball.tooltip1"), Line("item.gravelmon.nuzlocke_ball.tooltip2", warning = true)),
            lines("item.gravelmon.nuzlocke_ball.tooltip"),
        )
    }

    @Test
    fun underscoredNumberedLines_FollowTheBaseLine() {
        assertEquals(
            listOf(Line("item.gravelmon.long_club.tooltip"), Line("item.gravelmon.long_club.tooltip_1")),
            lines("item.gravelmon.long_club.tooltip"),
        )
    }

    @Test
    fun theBallNameIsTheFallback_AndNothingKnownGivesNoLines() {
        assertEquals(listOf(Line("item.gravelmon.coral_ball.tooltip")), lines("item.gravelmon.other.tooltip", "item.gravelmon.coral_ball.tooltip"))
        assertEquals(emptyList<Line>(), lines("item.gravelmon.other.tooltip", "item.cobblemon.other.tooltip"))
    }
}
