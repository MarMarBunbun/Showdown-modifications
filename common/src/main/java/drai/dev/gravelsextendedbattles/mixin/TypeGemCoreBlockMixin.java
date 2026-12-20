package drai.dev.gravelsextendedbattles.mixin;

import com.cobblemon.mod.common.block.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.level.block.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import java.util.*;

// Cobblemon's gem growth looks clusters up in a hard-coded map of its own 18 types, so GEB's gem blocks never sprout clusters.
// Add every gem block registered in TypeGemClusterBlock.gemToClusterMap (which GEBBlocks fills) to that map.
@Mixin(TypeGemCoreBlock.Companion.class)
public class TypeGemCoreBlockMixin {
    @Unique
    private static Map<ResourceLocation, Block> gravelsextendedbattles$blockToCluster;

    @Inject(method = "getBLOCK_TO_CLUSTER", at = @At("RETURN"), cancellable = true, remap = false)
    private void gravelsextendedbattles$addGEBGems(CallbackInfoReturnable<Map<ResourceLocation, Block>> cir) {
        if (gravelsextendedbattles$blockToCluster == null) {
            Map<ResourceLocation, Block> merged = new HashMap<>(cir.getReturnValue());
            TypeGemClusterBlock.Companion.getGemToClusterMap().forEach((gemBlock, cluster) ->
                    merged.putIfAbsent(BuiltInRegistries.BLOCK.getKey(gemBlock), cluster));
            gravelsextendedbattles$blockToCluster = merged;
        }
        cir.setReturnValue(gravelsextendedbattles$blockToCluster);
    }
}
