package drai.dev.gravelsextendedbattles.additions.preevolutions

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import net.minecraft.resources.ResourceLocation

object PreEvolutionChanges : SpeciesChangeRegistry<PreEvolutionChange>("pre_evolution_changes") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(PreEvolutionChange::class.java, PreEvolutionChangeAdapter)
        .create()

    override val typeToken: TypeToken<PreEvolutionChange> = TypeToken.get(PreEvolutionChange::class.java)
    override val observable = SimpleObservable<PreEvolutionChanges>()

    override fun reload(data: Map<ResourceLocation, PreEvolutionChange>) {
        SpeciesManager.processPreEvolutionChanges(data.values)
    }
}
