package drai.dev.gravelsextendedbattles.additions.moves.addition

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.moves.MoveManager
import net.minecraft.resources.ResourceLocation

object MoveAdditions : SpeciesChangeRegistry<MoveAddition>("move_additions") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(MoveAddition::class.java, MoveAdditionAdapter)
        .create()

    override val typeToken: TypeToken<MoveAddition> = TypeToken.get(MoveAddition::class.java)
    override val observable = SimpleObservable<MoveAdditions>()

    override fun reload(data: Map<ResourceLocation, MoveAddition>) {
        MoveManager.processMoveAdditions(data.values.toMutableSet())
    }
}
