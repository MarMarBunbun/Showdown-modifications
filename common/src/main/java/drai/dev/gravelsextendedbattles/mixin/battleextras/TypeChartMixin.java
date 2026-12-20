package drai.dev.gravelsextendedbattles.mixin.battleextras;

import drai.dev.gravelsextendedbattles.showdown.ShowdownTypeChart;
import name.modid.client.TypeChart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cobblemon Battle Extras works out type effectiveness from its own chart of the 18 vanilla types, so every matchup with one of GEB's
 * types showed as neutral. Take each matchup from the Showdown type chart GEB battles with instead, whenever it has both types.
 * Every effectiveness Battle Extras shows (move tints, matchup strips, weakness tooltips) goes through this method. require = 0 so a
 * later version that changes it loses the fix instead of crashing the game.
 */
@Mixin(TypeChart.class)
public abstract class TypeChartMixin {
    @Inject(method = "getTypeMultiplier", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$showdownMultiplier(String attacker, String defender, CallbackInfoReturnable<Float> cir) {
        if (attacker == null || defender == null) return;
        Float multiplier = ShowdownTypeChart.multiplier(attacker, defender);
        if (multiplier != null) cir.setReturnValue(multiplier);
    }
}
