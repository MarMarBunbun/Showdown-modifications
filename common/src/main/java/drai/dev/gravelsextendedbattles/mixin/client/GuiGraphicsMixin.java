package drai.dev.gravelsextendedbattles.mixin.client;

import drai.dev.gravelsextendedbattles.client.renderer.*;
import net.minecraft.client.gui.*;
import net.minecraft.resources.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/**
 * Every public GuiGraphics.blit that takes a texture size ends here. Draws from Cobblemon's
 * type sheets that assume its 18 types (Cobblemon Battle Extras, Cobblemon Party Extras, ...)
 * are drawn from Gravelmon's sheets instead, so the added types show their own icons.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    abstract void blit(ResourceLocation atlasLocation, int x1, int x2, int y1, int y2, int blitOffset,
                       int uWidth, int vHeight, float uOffset, float vOffset, int textureWidth, int textureHeight);

    @Inject(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIIIIIFFII)V", at = @At("HEAD"), cancellable = true)
    private void gravels_extended_battles$drawGravelmonTypeSheet(ResourceLocation atlasLocation, int x1, int x2, int y1, int y2, int blitOffset,
                                                                 int uWidth, int vHeight, float uOffset, float vOffset, int textureWidth, int textureHeight,
                                                                 CallbackInfo ci) {
        ResourceLocation sheet = TypeSheetRedirect.redirect(atlasLocation, textureWidth, textureHeight);
        if (sheet == null) return;
        blit(sheet, x1, x2, y1, y2, blitOffset, uWidth, vHeight, uOffset, vOffset, TypeSheetRedirect.sheetWidth(textureHeight), textureHeight);
        ci.cancel();
    }
}
