package drai.dev.gravelsextendedbattles.additions.moves

import com.cobblemon.mod.common.api.moves.MoveTemplate
import com.cobblemon.mod.common.api.moves.Moves.getByName
import com.cobblemon.mod.common.api.pokemon.moves.Learnset
import com.cobblemon.mod.common.api.tms.TechnicalMachines
import com.cobblemon.mod.common.api.types.ElementalType
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import drai.dev.gravelsextendedbattles.additions.moves.addition.MoveAddition
import drai.dev.gravelsextendedbattles.additions.moves.substitution.MoveSubstitution
import drai.dev.gravelsextendedbattles.additions.moves.substitution.TypeMoveSubstitution
import drai.dev.gravelsextendedbattles.additions.types.Type
import drai.dev.gravelsextendedbattles.mixin.accessors.PokemonSpeciesAccessor
import java.util.Collections
import java.util.IdentityHashMap
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import org.apache.commons.lang3.math.NumberUtils

object MoveManager {
    /** Each move with a variant of an enabled type, to its (first) variant: for the moves Pokemon already know ([KnownMoves]). */
    @Volatile
    var knownMoveReplacements: Map<MoveTemplate, MoveTemplate> = emptyMap()
        private set

    /**
     * Swaps each move for its variant of an enabled type (`asteroidbelt` -> `asteroidbeltcosmic`) and takes out every move of a disabled
     * type (Star Shot while Cosmic is off), in every learnset there is.
     */
    fun processMoveSubstitutions(moveSubstitutions: MutableSet<MoveSubstitution>) {
        val replacements: Map<MoveTemplate, List<MoveTemplate>> = moveSubstitutions
            .filter { it.shouldSubstitute() }
            .groupBy { it.oldMoveTemplate }
            .mapNotNull { (old, subs) -> old?.let { it to subs.mapNotNull(MoveSubstitution::newMoveTemplate) } }
            .toMap()
        knownMoveReplacements = replacements.mapNotNull { (old, new) -> new.firstOrNull()?.let { old to it } }.toMap()
        val substitutes = { move: MoveTemplate -> replacements[move] }
        val disabled = { move: MoveTemplate -> isDisabledType(move.elementalType) }
        allLearnsets().forEach { moves ->
            rewriteMoves(moves.tmMoves, substitutes, disabled)
            rewriteMoves(moves.eggMoves, substitutes, disabled)
            rewriteMoves(moves.tutorMoves, substitutes, disabled)
            rewriteMoves(moves.formChangeMoves, substitutes, disabled)
            rewriteMoves(moves.legacyMoves, substitutes, disabled)
            rewriteMoves(moves.specialMoves, substitutes, disabled)
            rewriteMoves(moves.evolutionMoves, substitutes, disabled)
            moves.levelUpMoves.values.forEach { rewriteMoves(it, substitutes, disabled) }
        }
        applyTMChanges(moveSubstitutions)
    }

    /**
     * Every learnset once: the species' own and each form's. A species that declares no forms has an empty `forms` list, so going
     * through the forms alone missed the learnset of every Pokemon with a single form (the fakemon of other mods most of all).
     */
    private fun allLearnsets(): Collection<Learnset> {
        val learnsets = Collections.newSetFromMap(IdentityHashMap<Learnset, Boolean>())
        PokemonSpeciesAccessor.getSpeciesByIdentifier().values.forEach { species ->
            learnsets += species.moves
            species.forms.forEach { learnsets += it.moves }
        }
        return learnsets
    }

    /**
     * [moves] with each move that has [substitutes] replaced by them, then without the [disabled] ones and without repeats, in order. A
     * move whose substitutes are all missing (an empty list) stays as it is.
     */
    internal fun <M> rewriteMoves(moves: MutableCollection<M>, substitutes: (M) -> List<M>?, disabled: (M) -> Boolean) {
        val rewritten = moves
            .flatMap { move -> substitutes(move)?.takeIf { it.isNotEmpty() } ?: listOf(move) }
            .filterNot(disabled)
            .distinct()
        if (rewritten == moves.toList()) return
        moves.clear()
        moves.addAll(rewritten)
    }

    /** A type Gravelmon adds (it has a type to stand in for it) that the config's `implementedTypes` leaves out. */
    fun isDisabledType(type: ElementalType): Boolean {
        val gravelmonType = Type.getByName(type.name) ?: return false
        if (gravelmonType.substitutionType == null) return false
        return GravelsExtendedBattles.CONFIG.implementedTypes.none { it.equals(type.name, ignoreCase = true) }
    }
    
    private fun applyTMChanges(moveSubstitutions: Collection<MoveSubstitution>) {
        val substitutionsByMove = moveSubstitutions
            .filter { it.shouldSubstitute() }
            .groupBy { it.oldMoveTemplate }

        TechnicalMachines.tmMap.entries
            .filter { (_, tm) -> substitutionsByMove.containsKey(tm.moveName) }
            .forEach { (resourceLocation, tm) ->
                val substitution = substitutionsByMove[tm.moveName]
                    ?.firstOrNull { it.newMoveTemplate != null }
                    ?: return@forEach
                val newMove = substitution.newMoveTemplate ?: return@forEach
                val newMoveAlreadyHasTM = TechnicalMachines.tmMap.any { (otherLocation, otherTm) ->
                    otherLocation != resourceLocation && otherTm.moveName == newMove
                }
                if (newMoveAlreadyHasTM) {
                    // Another TM already teaches the new move; keeping both would add identical stacks to the creative tab.
                    TechnicalMachines.tmMap.remove(resourceLocation)
                    if (TechnicalMachines.moveToTM[tm.moveName] === tm) {
                        TechnicalMachines.moveToTM.remove(tm.moveName)
                    }
                    return@forEach
                }
                val newRecipe = tm.recipe?.map { recipe ->
                    val typeSubstitution = substitution as? TypeMoveSubstitution
                    val oldGem = typeSubstitution?.let { findTypeGem(tm.type) }
                    val newGem = typeSubstitution?.let { findTypeGem(newMove.elementalType.name) }

                    if (oldGem != null && newGem != null &&
                        recipe.ingredient.test(ItemStack(oldGem))
                    ) {
                        recipe.copy(ingredient = Ingredient.of(newGem))
                    } else {
                        recipe
                    }
                }
                val replacement = com.cobblemon.mod.common.api.tms.TechnicalMachine(
                    moveName = newMove,
                    recipe = newRecipe,
                    obtainMethods = tm.obtainMethods,
                    type = newMove.elementalType.name
                )

                TechnicalMachines.tmMap[resourceLocation] = replacement
                TechnicalMachines.moveToTM.remove(tm.moveName)
                TechnicalMachines.moveToTM[newMove] = replacement
                replacement.id = resourceLocation
            }
    }

    private fun findTypeGem(typeName: String) =
        BuiltInRegistries.ITEM.entrySet()
            .firstOrNull { (resourceLocation, item) ->
                resourceLocation.location().path.equals("${typeName.lowercase()}_gem", ignoreCase = true)
            }
            ?.value

    fun processMoveAdditions(moveAdditions: MutableSet<MoveAddition>) {
        moveAdditions.forEach { moveAddition: MoveAddition ->
            // Never another Pokemon's learnset: a recipient that does not exist (disabled, banned) is skipped, and an alternate form that
            // learns the species' moves gets its own copy first, so the base form does not learn them too.
            val moves = SpeciesManager.resolve(moveAddition.recipient)?.let(SpeciesManager::ownLearnset) ?: return@forEach
            moveAddition.learnsetEntries.forEach { learnsetEntry ->
                val condition = learnsetEntry.split(":")[0]
                val move = getByName(learnsetEntry.split(":").getOrNull(1) ?: return@forEach) ?: return@forEach
                // A move of a disabled type is not learned, whatever adds it.
                if (isDisabledType(move.elementalType)) return@forEach
                // An entry the learnset already has is not added twice (a change can list the whole learnset).
                fun MutableList<MoveTemplate>.addNew() { if (move !in this) add(move) }
                if (condition.equals("tm", ignoreCase = true)) {
                    moves.tmMoves.addNew()
                } else if (condition.equals("egg", ignoreCase = true)) {
                    moves.eggMoves.addNew()
                } else if (condition.equals("tutor", ignoreCase = true)) {
                    moves.tutorMoves.addNew()
                } else if (condition.equals("legacy", ignoreCase = true)) {
                    moves.legacyMoves.addNew()
                } else if (condition.equals("special", ignoreCase = true)) {
                    moves.specialMoves.addNew()
                } else if (condition.equals("form_change", ignoreCase = true)) {
                    moves.formChangeMoves.addNew()
                } else if (NumberUtils.isCreatable(condition)) {
                    moves.levelUpMoves.computeIfAbsent(condition.toInt()) { ArrayList() }.addNew()
                }
            }
        }
    }
}
