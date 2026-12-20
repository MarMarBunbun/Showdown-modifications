package drai.dev.gravelsextendedbattles.additions.evolutions

import com.cobblemon.mod.common.api.pokedex.entry.DexEntries
import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import net.minecraft.resources.ResourceLocation

object AdditionalEvolutions : SpeciesChangeRegistry<AdditionalEvolution>("additional_evolutions") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(AdditionalEvolution::class.java, AdditionalEvolutionAdapter)
        .create()

    override val typeToken: TypeToken<AdditionalEvolution> = TypeToken.get(AdditionalEvolution::class.java)
    override val observable = SimpleObservable<AdditionalEvolutions>()

    override fun reload(data: Map<ResourceLocation, AdditionalEvolution>) {
        SpeciesManager.processFormEvolutionAdditions(data.values)
        // Cobblemon builds the Pokedex's evolution entries when its own data loads, before these are added.
        DexEntries.computeEvolutionDisplays()
    }
}
