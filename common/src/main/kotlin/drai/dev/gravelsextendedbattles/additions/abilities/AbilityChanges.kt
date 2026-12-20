package drai.dev.gravelsextendedbattles.additions.abilities

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import net.minecraft.resources.ResourceLocation

object AbilityChanges : SpeciesChangeRegistry<AbilityChange>("ability_changes") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(AbilityChange::class.java, AbilityChangeAdapter)
        .create()

    override val typeToken: TypeToken<AbilityChange> = TypeToken.get(AbilityChange::class.java)
    override val observable = SimpleObservable<AbilityChanges>()

    override fun reload(data: Map<ResourceLocation, AbilityChange>) {
        SpeciesManager.processAbilityChanges(data.values)
    }
}
