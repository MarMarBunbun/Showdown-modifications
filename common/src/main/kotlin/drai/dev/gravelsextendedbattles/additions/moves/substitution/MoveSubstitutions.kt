package drai.dev.gravelsextendedbattles.additions.moves.substitution

import com.cobblemon.mod.common.api.reactive.SimpleObservable
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import drai.dev.gravelsextendedbattles.additions.SpeciesChangeRegistry
import drai.dev.gravelsextendedbattles.additions.moves.MoveManager
import net.minecraft.resources.ResourceLocation

/** Also waits for Cobblemon's TMs ([tmsFinished]), whose moves are substituted too. */
object MoveSubstitutions : SpeciesChangeRegistry<MoveSubstitution>("move_substitutions") {
    override val gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(MoveSubstitution::class.java, MoveSubstitutionAdapter)
        .create()

    override val typeToken: TypeToken<MoveSubstitution> = TypeToken.get(MoveSubstitution::class.java)
    override val observable = SimpleObservable<MoveSubstitutions>()

    @Volatile
    var tmsFinished: Boolean = false

    override fun readyToApply() = tmsFinished

    override fun applied() {
        tmsFinished = false
    }

    override fun reload(data: Map<ResourceLocation, MoveSubstitution>) {
        MoveManager.processMoveSubstitutions(data.values.toMutableSet())
    }
}
