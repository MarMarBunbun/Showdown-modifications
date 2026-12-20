package drai.dev.gravelsextendedbattles.mixin.battleextras;

import drai.dev.gravelsextendedbattles.client.renderer.*;
import name.modid.client.*;
import net.minecraft.resources.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/**
 * Cobblemon Battle Extras draws the type icons above battling Pokemon itself, dividing by the
 * width of Cobblemon's 18-type sheet. Draw them from Gravelmon's sheet at its real width.
 * Applied only when Battle Extras is loaded; require = 0 so a later version that changes this
 * method loses the fix instead of crashing the game.
 */
@Mixin(BattleEntityOverlayRenderer.class)
public abstract class BattleEntityOverlayRendererMixin {
    @ModifyArg(
            method = "renderTypeIcons",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"),
            index = 1,
            require = 0
    )
    private static ResourceLocation gravels_extended_battles$gravelmonTypeSheet(ResourceLocation texture) {
        return TypeSheetRedirect.sheetFor(texture);
    }

    @ModifyConstant(method = "renderTypeIcons", constant = @Constant(floatValue = 648.0F), require = 0)
    private static float gravels_extended_battles$gravelmonTypeSheetWidth(float vanillaWidth) {
        return TypeSheetRedirect.sheetWidth(vanillaWidth);
    }
}
