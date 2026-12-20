package drai.dev.gravelsextendedbattles.mixin.partyextras;

import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.Pokemon;
import drai.dev.gravelsextendedbattles.client.renderer.ExtrasTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import party.extras.cobblemon.client.gui.PokemonWeaknessHelper;

import java.util.List;

/**
 * Cobblemon Party Extras works out a Pokemon's weaknesses, resistances and immunities from its own chart of the 18 vanilla types,
 * checking only those 18 as attackers and knowing only their names. Work them out from the Showdown chart GEB battles with, over
 * every implemented type. require = 0 so a later version that changes these loses the fix instead of crashing the game.
 */
@Mixin(PokemonWeaknessHelper.class)
public abstract class PokemonWeaknessHelperMixin {
    @Inject(method = "getElementalType", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$type(String name, CallbackInfoReturnable<ElementalType> cir) {
        ElementalType type = ExtrasTypes.type(name);
        if (type != null) cir.setReturnValue(type);
    }

    @Inject(method = "getSingleTypeEffectiveness", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$multiplier(String attacker, String defender, CallbackInfoReturnable<Double> cir) {
        if (attacker != null) cir.setReturnValue((double) ExtrasTypes.multiplier(attacker, defender));
    }

    @Inject(method = "getWeaknesses", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$weaknesses(Pokemon pokemon, CallbackInfoReturnable<List<ElementalType>> cir) {
        if (pokemon == null) return;
        cir.setReturnValue(ExtrasTypes.attackers(pokemon.getPrimaryType(), pokemon.getSecondaryType(), 1.01f, Float.MAX_VALUE));
    }

    @Inject(method = "getWeaknessesCategorized", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$weaknessesCategorized(Pokemon pokemon, CallbackInfoReturnable<PokemonWeaknessHelper.WeaknessResult> cir) {
        if (pokemon == null) return;
        ElementalType primary = pokemon.getPrimaryType();
        ElementalType secondary = pokemon.getSecondaryType();
        PokemonWeaknessHelper.WeaknessResult result = new PokemonWeaknessHelper.WeaknessResult();
        result.x4Weaknesses = ExtrasTypes.attackers(primary, secondary, 4f, Float.MAX_VALUE);
        result.x2Weaknesses = ExtrasTypes.attackers(primary, secondary, 2f, 3.99f);
        cir.setReturnValue(result);
    }

    @Inject(method = "getFullTypeMatchup", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$fullTypeMatchup(Pokemon pokemon, CallbackInfoReturnable<PokemonWeaknessHelper.TypeMatchupResult> cir) {
        if (pokemon == null) return;
        ElementalType primary = pokemon.getPrimaryType();
        ElementalType secondary = pokemon.getSecondaryType();
        PokemonWeaknessHelper.TypeMatchupResult result = new PokemonWeaknessHelper.TypeMatchupResult();
        result.x4Weaknesses = ExtrasTypes.attackers(primary, secondary, 4f, Float.MAX_VALUE);
        result.x2Weaknesses = ExtrasTypes.attackers(primary, secondary, 2f, 3.99f);
        result.x2Resistances = ExtrasTypes.attackers(primary, secondary, 0.26f, 0.5f);
        result.x4Resistances = ExtrasTypes.attackers(primary, secondary, 0.01f, 0.25f);
        result.immunities = ExtrasTypes.attackers(primary, secondary, 0f, 0f);
        cir.setReturnValue(result);
    }
}
