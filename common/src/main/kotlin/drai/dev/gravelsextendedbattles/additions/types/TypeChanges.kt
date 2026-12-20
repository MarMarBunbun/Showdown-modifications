package drai.dev.gravelsextendedbattles.additions.types

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import net.minecraft.resources.ResourceLocation

object TypeChanges : SpeciesChangeRegistry<TypeChange>("type_changes") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(TypeChange::class.java, TypeChangeAdapter)
        .create()

    override val typeToken: TypeToken<TypeChange> = TypeToken.get(TypeChange::class.java)
    override val observable = SimpleObservable<TypeChanges>()

    override fun reload(data: Map<ResourceLocation, TypeChange>) {
        SpeciesManager.processTypeChanges(data.values)
    }
}
