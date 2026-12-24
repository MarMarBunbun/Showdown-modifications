package drai.dev.gravelsextendedbattles.registries

import com.cobblemon.mod.common.api.pokemon.feature.ChoiceSpeciesFeatureProvider
import com.cobblemon.mod.common.api.pokemon.feature.SpeciesFeatures
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles

/**
 * Adds the types of Gravelmon's plates (`sound`, `cosmic`, ...) to the choices of Cobblemon's `multitype` feature, which knows only the
 * vanilla types. A plate sets `multitype=sound`, but Cobblemon drops a value that is not one of the choices whenever it checks the
 * Pokemon's features again: when the Pokemon is loaded (after leaving the game) or copied (for a PvP battle). Arceus then lost its
 * `sound-plate` aspect and went back to its Normal form while still holding the plate.
 */
object ArceusPlateChoices {
    private const val FEATURE = "multitype"

    /** Once the species features are loaded; they reach the client when a player joins, after this. */
    fun apply() {
        val feature = SpeciesFeatures.getFeature(FEATURE) as? ChoiceSpeciesFeatureProvider
            ?: return GravelsExtendedBattles.LOGGER.warn("Cannot add the plate types to Arceus: Cobblemon has no '$FEATURE' choice feature")
        feature.choices = withPlateTypes(feature.choices, GEBItems.plateTypes)
    }

    /** [choices] followed by each of [plateTypes] they lack, lowercase as Cobblemon wants them. */
    internal fun withPlateTypes(choices: List<String>, plateTypes: Collection<String>): List<String> =
        (choices + plateTypes.map(String::lowercase)).distinct()
}
