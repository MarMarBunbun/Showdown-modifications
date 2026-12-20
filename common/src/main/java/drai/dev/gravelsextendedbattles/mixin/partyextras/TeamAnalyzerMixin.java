package drai.dev.gravelsextendedbattles.mixin.partyextras;

import com.cobblemon.mod.common.api.types.ElementalType;
import drai.dev.gravelsextendedbattles.client.renderer.ExtrasTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import party.extras.cobblemon.client.gui.TeamAnalyzer;

/**
 * Cobblemon Party Extras' team analyzer has its own chart of the 18 vanilla types too: take each matchup from the Showdown chart GEB
 * battles with, and know GEB's types by name. require = 0 so a later version that changes these loses the fix instead of crashing.
 */
@Mixin(TeamAnalyzer.class)
public abstract class TeamAnalyzerMixin {
    @Inject(method = "getSingleTypeEffectiveness", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$multiplier(String attacker, String defender, CallbackInfoReturnable<Double> cir) {
        if (attacker != null) cir.setReturnValue((double) ExtrasTypes.multiplier(attacker, defender));
    }

    @Inject(method = "getElementalTypeFromName", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$type(String name, CallbackInfoReturnable<ElementalType> cir) {
        ElementalType type = ExtrasTypes.type(name);
        if (type != null) cir.setReturnValue(type);
    }
}
