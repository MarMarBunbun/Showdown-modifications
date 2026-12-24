package drai.dev.gravelsextendedbattles.moves

import drai.dev.gravelsextendedbattles.additions.moves.KnownMoves
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class KnownMovesTest {
    private val replacements = mapOf("diamondstorm" to "diamondstormcrystal", "asteroidbelt" to "asteroidbeltcosmic")

    private fun replace(moves: List<String>, knownElsewhere: Set<String> = emptySet()) =
        KnownMoves.replaceKnownMoves(moves, { it }, knownElsewhere) { replacements[it] }

    @Test
    fun replaceKnownMoves_WhenAMoveHasAVariant_SwapsItInPlace() {
        assertEquals(listOf("harden", "diamondstormcrystal", "tackle"), replace(listOf("harden", "diamondstorm", "tackle")))
    }

    @Test
    fun replaceKnownMoves_WhenNoMoveHasAVariant_ReturnsNull() {
        assertNull(replace(listOf("harden", "diamondstormcrystal", "tackle")))
    }

    @Test
    fun replaceKnownMoves_WhenTheVariantIsKnownAfterIt_KeepsOneInTheFirstSlot() {
        // The reported case: the Rock Diamond Storm from before, then the Crystal one learned next to it.
        assertEquals(
            listOf("guardpress", "diamondstormcrystal", "harden"),
            replace(listOf("guardpress", "diamondstorm", "harden", "diamondstormcrystal")),
        )
    }

    @Test
    fun replaceKnownMoves_WhenTheVariantIsKnownBeforeIt_DropsTheSwappedOne() {
        assertEquals(listOf("diamondstormcrystal", "harden"), replace(listOf("diamondstormcrystal", "diamondstorm", "harden")))
    }

    @Test
    fun replaceKnownMoves_WhenTheVariantIsKnownElsewhere_DropsTheSwappedOne() {
        // A benched Rock Diamond Storm, while the Crystal one is among the current moves.
        assertEquals(listOf("tackle"), replace(listOf("diamondstorm", "tackle"), knownElsewhere = setOf("diamondstormcrystal")))
    }

    @Test
    fun replaceKnownMoves_KeepsMovesKnownElsewhereThatAreNotSwapped() {
        assertNull(replace(listOf("tackle"), knownElsewhere = setOf("tackle")))
    }
}
