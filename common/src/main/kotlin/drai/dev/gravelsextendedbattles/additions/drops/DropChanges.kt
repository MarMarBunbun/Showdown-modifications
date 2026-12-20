package drai.dev.gravelsextendedbattles.additions.drops

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.SpeciesManager
import net.minecraft.resources.ResourceLocation

object DropChanges : SpeciesChangeRegistry<DropChange>("drop_changes") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(DropChange::class.java, DropChangeAdapter)
        .create()

    override val typeToken: TypeToken<DropChange> = TypeToken.get(DropChange::class.java)
    override val observable = SimpleObservable<DropChanges>()

    override fun reload(data: Map<ResourceLocation, DropChange>) {
        SpeciesManager.processDropChanges(data.values)
    }
}
