package drai.dev.gravelsextendedbattles.mixin.battleextras;

import drai.dev.gravelsextendedbattles.client.renderer.ExtrasTypes;
import name.modid.client.OpponentInfoSideRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cobblemon Battle Extras lists the 18 vanilla types itself (TYPE_ORDER): the types its weaknesses and matchups are checked against,
 * and, by their place in it, the column of their icon. Use GEB's implemented types instead, and their column on GEB's type sheet.
 * See {@link ExtrasTypes}; require = 0 so a later version that changes these loses the fix instead of crashing the game.
 */
@Mixin(OpponentInfoSideRenderer.class)
public abstract class OpponentInfoSideRendererMixin {
    @Redirect(
            method = "*",
            at = @At(value = "FIELD", target = "Lname/modid/client/OpponentInfoSideRenderer;TYPE_ORDER:[Ljava/lang/String;", opcode = org.objectweb.asm.Opcodes.GETSTATIC),
            require = 0
    )
    private static String[] gravels_extended_battles$typeOrder() {
        return ExtrasTypes.typeNames();
    }

    @Inject(method = "getTypeIndex", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gravels_extended_battles$sheetColumn(String type, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(ExtrasTypes.sheetColumn(type));
    }
}
