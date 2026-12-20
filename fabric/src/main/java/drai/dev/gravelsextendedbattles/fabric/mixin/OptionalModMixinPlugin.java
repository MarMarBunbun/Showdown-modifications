package drai.dev.gravelsextendedbattles.fabric.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.*;

import java.util.*;

/** Applies the mixins for another mod only when that mod is loaded. */
public class OptionalModMixinPlugin implements IMixinConfigPlugin {

    private static final String MIXIN_PACKAGE = "drai.dev.gravelsextendedbattles.mixin.";

    /** Mixin package -> the mod id it needs. */
    private static final Map<String, String> OPTIONAL_PACKAGES = Map.of(
            MIXIN_PACKAGE + "megashowdown.", "mega_showdown",
            "drai.dev.gravelsextendedbattles.fabric.mixin.mega_showdown.", "mega_showdown",
            MIXIN_PACKAGE + "battleextras.", "cobblemon-battle-extras",
            MIXIN_PACKAGE + "partyextras.", "cobblemon_party_extras"
    );

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        for (Map.Entry<String, String> entry : OPTIONAL_PACKAGES.entrySet()) {
            if (mixinClassName.startsWith(entry.getKey())) {
                return FabricLoader.getInstance().isModLoaded(entry.getValue());
            }
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo
    ) {
    }

    @Override
    public void postApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo
    ) {
    }
}
