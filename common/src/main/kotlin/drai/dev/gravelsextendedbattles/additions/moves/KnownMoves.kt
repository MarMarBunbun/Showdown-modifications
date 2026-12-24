package drai.dev.gravelsextendedbattles.additions.moves

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.moves.BenchedMove
import com.cobblemon.mod.common.api.moves.Move
import com.cobblemon.mod.common.api.moves.MoveTemplate
import com.cobblemon.mod.common.pokemon.Pokemon
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles
import net.minecraft.server.level.ServerPlayer

/**
 * Swaps the moves Pokemon already know for their variant of an enabled type, as the learnsets are swapped (see
 * [MoveManager.processMoveSubstitutions]). Without this, a Pokemon that learned Diamond Storm before Crystal was on (or before
 * 2.0.0-Beta.5 swapped the moves of single-form Pokemon) kept the Rock one and could then learn the Crystal one next to it: two moves
 * called Diamond Storm.
 */
object KnownMoves {
    /** Each player's party and PCs, when they log in. */
    fun updateStoredPokemon(player: ServerPlayer) {
        if (MoveManager.knownMoveReplacements.isEmpty()) return
        try {
            val storage = Cobblemon.storage
            val stores = listOf(storage.getParty(player)) + storage.getPCs(player.uuid, player.registryAccess())
            val changed = stores.sumOf { store -> store.count { update(it) } }
            if (changed > 0) GravelsExtendedBattles.LOGGER.info("Swapped the known moves of $changed of ${player.scoreboardName}'s Pokemon for their type variants")
        } catch (exception: Exception) {
            GravelsExtendedBattles.LOGGER.error("Could not swap the known moves of ${player.scoreboardName}'s Pokemon", exception)
        }
    }

    /** Swaps [pokemon]'s current and benched moves; true if anything changed. */
    fun update(pokemon: Pokemon, replacements: Map<MoveTemplate, MoveTemplate> = MoveManager.knownMoveReplacements): Boolean {
        if (replacements.isEmpty()) return false

        val moves = replaceKnownMoves(pokemon.moveSet.getMoves(), Move::template) { move ->
            replacements[move.template]?.let { template ->
                val maxPp = template.pp + move.raisedPpStages * template.pp / 5
                template.create(move.currentPp.coerceAtMost(maxPp), move.raisedPpStages)
            }
        }
        if (moves != null) {
            pokemon.moveSet.doWithoutEmitting {
                pokemon.moveSet.clear()
                moves.forEach { pokemon.moveSet.add(it) }
            }
            pokemon.moveSet.update()
        }

        val knownTemplates = pokemon.moveSet.getMoveTemplates().toSet()
        val benched = replaceKnownMoves(pokemon.benchedMoves.toList(), BenchedMove::moveTemplate, knownTemplates) { move ->
            replacements[move.moveTemplate]?.let { BenchedMove(it, move.ppRaisedStages) }
        }
        if (benched != null) {
            pokemon.benchedMoves.doWithoutEmitting {
                pokemon.benchedMoves.clear()
                pokemon.benchedMoves.addAll(benched)
            }
            pokemon.benchedMoves.update()
        }

        return moves != null || benched != null
    }

    /**
     * [moves] with each move that has a [replacement] swapped for it in place, or null when none has one. A swapped move whose
     * replacement is known already, in [moves] or in [knownElsewhere], is dropped instead of repeated.
     */
    internal fun <M, K> replaceKnownMoves(
        moves: List<M>,
        key: (M) -> K,
        knownElsewhere: Set<K> = emptySet(),
        replacement: (M) -> M?,
    ): List<M>? {
        var replaced = false
        val seen = mutableSetOf<K>()
        val result = mutableListOf<M>()
        for (move in moves) {
            val newMove = replacement(move)
            if (newMove == null) {
                if (seen.add(key(move))) result += move
                continue
            }
            replaced = true
            val newKey = key(newMove)
            if (newKey !in knownElsewhere && seen.add(newKey)) result += newMove
        }
        return result.takeIf { replaced }
    }
}
