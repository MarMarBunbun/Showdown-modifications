package drai.dev.gravelsextendedbattles.additions.evolutions

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.util.cobblemonResource
import net.minecraft.resources.ResourceLocation

/**
 * The opposite of Cobblemon's `friendship` requirement: holds while [Pokemon.friendship] is strictly below [amount].
 * Registered by `CobblemonRequirementAdapterMixin`, so it is the only `friendship_below` (Gravelmon uses this one too).
 *
 * ```json
 * { "variant": "friendship_below", "amount": 20 }
 * ```
 */
class FriendshipBelowRequirement : Requirement {
    var amount: Int = 0
    override fun check(pokemon: Pokemon): Boolean {
        return pokemon.friendship < this.amount
    }

    /** The Pokedex shows a requirement only when it has both an icon and a tooltip; Cobblemon's `friendship` uses the Soothe Bell. */
    override val pokedexIcon: ResourceLocation
        get() = Requirement.pokedexIconOverrides[this] ?: cobblemonResource("soothe_bell")

    // Shown as-is, as it is not a translation key.
    override val pokedexTooltip: String
        get() = Requirement.pokedexTooltipOverrides[this] ?: "Requires less than $amount friendship"

    companion object {
        var ADAPTER_VARIANT: String = "friendship_below"
    }
}
