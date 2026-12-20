package drai.dev.gravelsextendedbattles.moves

import drai.dev.gravelsextendedbattles.additions.moves.MoveManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MoveRewriteTest {
    private val substitutions = mapOf("asteroidbelt" to listOf("asteroidbeltcosmic"), "broken" to emptyList<String>())
    private val cosmic = setOf("starshot", "asteroidbeltcosmic")

    private fun rewrite(
        moves: MutableCollection<String>,
        disabled: Set<String> = emptySet(),
        substitutes: Map<String, List<String>> = substitutions,
    ) = MoveManager.rewriteMoves(moves, { substitutes[it] }, { it in disabled })

    @Test
    fun rewriteMoves_WhenAMoveHasASubstitute_ReplacesItInPlace() {
        val moves = mutableListOf("tackle", "asteroidbelt", "ember")
        rewrite(moves)
        assertEquals(listOf("tackle", "asteroidbeltcosmic", "ember"), moves)
    }

    @Test
    fun rewriteMoves_WhenAMoveIsOfADisabledType_TakesItOut() {
        // Cosmic is off, so its substitutions do not apply either: the non-cosmic Asteroid Belt stays.
        val moves = mutableListOf("tackle", "starshot", "asteroidbelt", "asteroidbeltcosmic")
        rewrite(moves, disabled = cosmic, substitutes = emptyMap())
        assertEquals(listOf("tackle", "asteroidbelt"), moves)
    }

    @Test
    fun rewriteMoves_WhenEverySubstituteIsMissing_KeepsTheMove() {
        val moves = mutableListOf("broken")
        rewrite(moves)
        assertEquals(listOf("broken"), moves)
    }

    @Test
    fun rewriteMoves_WhenTheSubstituteIsLearnedAlready_DoesNotRepeatIt() {
        val moves = mutableSetOf("asteroidbeltcosmic", "asteroidbelt")
        rewrite(moves)
        assertEquals(setOf("asteroidbeltcosmic"), moves)
    }
}
