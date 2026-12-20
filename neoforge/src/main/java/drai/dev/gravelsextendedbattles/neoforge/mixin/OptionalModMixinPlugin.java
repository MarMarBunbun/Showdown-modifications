package drai.dev.gravelsextendedbattles.neoforge.mixin;

import net.neoforged.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Applies the mixins for another mod only when that mod is loaded. */
public class OptionalModMixinPlugin implements IMixinConfigPlugin {

    private static final String MIXIN_PACKAGE = "drai.dev.gravelsextendedbattles.mixin.";

    /** A mod id, and a class of that mod to look for while the mod list is not built yet. */
    private record OptionalMod(String modId, String classResource) {
    }

    /** Mixin subpackage -> the mod it needs. */
    private static final Map<String, OptionalMod> OPTIONAL_PACKAGES = Map.of(
            MIXIN_PACKAGE + "megashowdown.",
            new OptionalMod("mega_showdown", "com/github/yajatkaul/mega_showdown/MegaShowdown.class"),
            MIXIN_PACKAGE + "battleextras.",
            new OptionalMod("cobblemon_battle_extras", "name/modid/client/BattleEntityOverlayRenderer.class"),
            MIXIN_PACKAGE + "partyextras.",
            new OptionalMod("cobblemon_party_extras", "party/extras/cobblemon/client/gui/PokemonWeaknessHelper.class")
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
        for (Map.Entry<String, OptionalMod> entry : OPTIONAL_PACKAGES.entrySet()) {
            if (mixinClassName.startsWith(entry.getKey())) {
                return isLoaded(entry.getValue());
            }
        }

        return true;
    }

    private static boolean isLoaded(OptionalMod mod) {
        ModList modList = ModList.get();
        return modList != null
                ? modList.isLoaded(mod.modId())
                : OptionalModMixinPlugin.class.getClassLoader().getResource(mod.classResource()) != null;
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
