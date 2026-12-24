package drai.dev.gravelsextendedbattles.registries

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.CobblemonBlocks
import com.cobblemon.mod.common.CobblemonItems
import com.cobblemon.mod.common.api.moves.Moves
import com.cobblemon.mod.common.api.types.ElementalType
import com.cobblemon.mod.common.api.types.ElementalTypes
import com.cobblemon.mod.common.block.BerryBlock
import com.cobblemon.mod.common.item.GemItem
import com.cobblemon.mod.common.item.berry.BerryItem
import com.cobblemon.mod.common.item.berry.StatusCuringBerryItem
import com.cobblemon.mod.common.item.interactive.StatusCureItem
import com.cobblemon.mod.common.platform.PlatformRegistry
import com.cobblemon.mod.common.pokemon.helditem.CobblemonHeldItemManager
import com.cobblemon.mod.common.util.cobblemonResource
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles.megaShowdownIsLoaded
import drai.dev.gravelsextendedbattles.additions.status.GravelmonStatus
import drai.dev.gravelsextendedbattles.additions.types.GravelmonElementalTypes
import drai.dev.gravelsextendedbattles.fossils.GEBLootPoolManager
import drai.dev.gravelsextendedbattles.gravelmonResource
import drai.dev.gravelsextendedbattles.items.GEBArceusPlateItem
import drai.dev.gravelsextendedbattles.items.GEBMemoryItem
import drai.dev.gravelsextendedbattles.items.GEBTeraShardItem
import drai.dev.gravelsextendedbattles.items.GEBZCrystal
import drai.dev.gravelsextendedbattles.mixin.accessors.CobblemonItemsAccessor
import drai.dev.gravelsextendedbattles.msd.MegaShowdownCompat
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.block.Block
import kotlin.collections.set

object GEBItems : PlatformRegistry<Registry<Item>, ResourceKey<Registry<Item>>, Item>() {
    @JvmField
    val teraShardsByType = mutableMapOf<ElementalType, Item>()
    private var berriesRegistered = false
    override val registry: Registry<Item> = BuiltInRegistries.ITEM
    override val resourceKey: ResourceKey<Registry<Item>> = Registries.ITEM

    val gems = mutableSetOf<Item>()
    val BLOOD_GEM = registerGemItem("blood_gem", GEBBlocks.BLOOD_GEM_CLUSTER,"mossy_oubliette_ruins","deserted_town_center_ruins","hidden_bunker_ruins")
    val COSMIC_GEM = registerGemItem("cosmic_gem", GEBBlocks.COSMIC_GEM_CLUSTER, "mossy_oubliette_ruins", "luna_henge_ruins")
    val CRYSTAL_GEM = registerGemItem("crystal_gem", GEBBlocks.CRYSTAL_GEM_CLUSTER, "deserted_town_center_ruins", "hidden_bunker_ruins")
    val DIGITAL_GEM = registerGemItem("digital_gem", GEBBlocks.DIGITAL_GEM_CLUSTER, "deserted_town_center_ruins", "luna_henge_ruins")
    val ELDRITCH_GEM = registerGemItem("eldritch_gem", GEBBlocks.ELDRITCH_GEM_CLUSTER, "sol_henge_ruins", "stonjourner_henge_ruins")
    val LIGHT_GEM = registerGemItem("light_gem", GEBBlocks.LIGHT_GEM_CLUSTER, "sol_henge_ruins", "stonjourner_henge_ruins")
    val MYSTERY_GEM = registerGemItem("mystery_gem", GEBBlocks.MYSTERY_GEM_CLUSTER, "crumbling_arch_ruins", "deserted_house_ruins")
    val NUCLEAR_GEM = registerGemItem("nuclear_gem", GEBBlocks.NUCLEAR_GEM_CLUSTER,"rooted_arch_ruins","crumbling_arch_ruins","hidden_bunker_ruins")
    val PLASTIC_GEM = registerGemItem("plastic_gem", GEBBlocks.PLASTIC_GEM_CLUSTER, "unstable_cave_ruins", "deserted_house_ruins")
    val SHADOW_GEM = registerGemItem("shadow_gem", GEBBlocks.SHADOW_GEM_CLUSTER, "fallen_statue_ruins", "luna_henge_ruins")
    val SLIME_GEM = registerGemItem("slime_gem", GEBBlocks.SLIME_GEM_CLUSTER, "rooted_arch_ruins", "decaying_crypt_ruins")
    val SOUND_GEM = registerGemItem("sound_gem", GEBBlocks.SOUND_GEM_CLUSTER,"toppled_pillars_ruins","fallen_statue_ruins","decaying_crypt_ruins")
    val WIND_GEM = registerGemItem("wind_gem", GEBBlocks.WIND_GEM_CLUSTER, "toppled_pillars_ruins", "fallen_statue_ruins")

    val BLOOD_GEM_BLOCK = blockItem("blood_gem_block", GEBBlocks.BLOOD_GEM_BLOCK)
    val COSMIC_GEM_BLOCK = blockItem("cosmic_gem_block", GEBBlocks.COSMIC_GEM_BLOCK)
    val CRYSTAL_GEM_BLOCK = blockItem("crystal_gem_block", GEBBlocks.CRYSTAL_GEM_BLOCK)
    val DIGITAL_GEM_BLOCK = blockItem("digital_gem_block", GEBBlocks.DIGITAL_GEM_BLOCK)
    val ELDRITCH_GEM_BLOCK = blockItem("eldritch_gem_block", GEBBlocks.ELDRITCH_GEM_BLOCK)
    val LIGHT_GEM_BLOCK = blockItem("light_gem_block", GEBBlocks.LIGHT_GEM_BLOCK)
    val MYSTERY_GEM_BLOCK = blockItem("mystery_gem_block", GEBBlocks.MYSTERY_GEM_BLOCK)
    val NUCLEAR_GEM_BLOCK = blockItem("nuclear_gem_block", GEBBlocks.NUCLEAR_GEM_BLOCK)
    val PLASTIC_GEM_BLOCK = blockItem("plastic_gem_block", GEBBlocks.PLASTIC_GEM_BLOCK)
    val SHADOW_GEM_BLOCK = blockItem("shadow_gem_block", GEBBlocks.SHADOW_GEM_BLOCK)
    val SLIME_GEM_BLOCK = blockItem("slime_gem_block", GEBBlocks.SLIME_GEM_BLOCK)
    val SOUND_GEM_BLOCK = blockItem("sound_gem_block", GEBBlocks.SOUND_GEM_BLOCK)
    val WIND_GEM_BLOCK = blockItem("wind_gem_block", GEBBlocks.WIND_GEM_BLOCK)

    val BLOOD_GEM_CLUSTER = blockItem("blood_gem_cluster", GEBBlocks.BLOOD_GEM_CLUSTER)
    val COSMIC_GEM_CLUSTER = blockItem("cosmic_gem_cluster", GEBBlocks.COSMIC_GEM_CLUSTER)
    val CRYSTAL_GEM_CLUSTER = blockItem("crystal_gem_cluster", GEBBlocks.CRYSTAL_GEM_CLUSTER)
    val DIGITAL_GEM_CLUSTER = blockItem("digital_gem_cluster", GEBBlocks.DIGITAL_GEM_CLUSTER)
    val ELDRITCH_GEM_CLUSTER = blockItem("eldritch_gem_cluster", GEBBlocks.ELDRITCH_GEM_CLUSTER)
    val LIGHT_GEM_CLUSTER = blockItem("light_gem_cluster", GEBBlocks.LIGHT_GEM_CLUSTER)
    val MYSTERY_GEM_CLUSTER = blockItem("mystery_gem_cluster", GEBBlocks.MYSTERY_GEM_CLUSTER)
    val NUCLEAR_GEM_CLUSTER = blockItem("nuclear_gem_cluster", GEBBlocks.NUCLEAR_GEM_CLUSTER)
    val PLASTIC_GEM_CLUSTER = blockItem("plastic_gem_cluster", GEBBlocks.PLASTIC_GEM_CLUSTER)
    val SHADOW_GEM_CLUSTER = blockItem("shadow_gem_cluster", GEBBlocks.SHADOW_GEM_CLUSTER)
    val SLIME_GEM_CLUSTER = blockItem("slime_gem_cluster", GEBBlocks.SLIME_GEM_CLUSTER)
    val SOUND_GEM_CLUSTER = blockItem("sound_gem_cluster", GEBBlocks.SOUND_GEM_CLUSTER)
    val WIND_GEM_CLUSTER = blockItem("wind_gem_cluster", GEBBlocks.WIND_GEM_CLUSTER)

    val plates = mutableSetOf<Item>()
    /** The type of every plate there is, enabled or not: the `multitype` values Arceus can take ([ArceusPlateChoices]). */
    val plateTypes = mutableSetOf<String>()
    val BLOOD_PLATE = registerPlateItem("ichor_plate", "blood")
    val COSMIC_PLATE = registerPlateItem("galaxy_plate", "cosmic")
    val CRYSTAL_PLATE = registerPlateItem("larimar_plate", "crystal")
    val DIGITAL_PLATE = registerPlateItem("binary_plate", "digital")
    val ELDRITCH_PLATE = registerPlateItem("unearthly_plate", "eldritch")
    val LIGHT_PLATE = registerPlateItem("lumen_plate", "light")
    val MYSTERY_PLATE = registerPlateItem("mystery_plate", "mystery")
    val NUCLEAR_PLATE = registerPlateItem("fission_plate", "nuclear")
    val PLASTIC_PLATE = registerPlateItem("polymer_plate", "plastic")
    val SHADOW_PLATE = registerPlateItem("penumbra_plate", "shadow")
    val SLIM_PLATE = registerPlateItem("sticky_plate", "slime")
    val SOUND_PLATE = registerPlateItem("bass_plate", "sound")
    val WIND_PLATE = registerPlateItem("cyclone_plate", "wind")
    
    val zCrystals = mutableSetOf<Item>()
    val BLOODIUM_Z = registerZCrystalItem("bloodium_z", BLOOD_GEM, "blood")
    val COSMIUM_Z = registerZCrystalItem("cosmium_z", COSMIC_GEM, "cosmic")
    val CRYSTALIUM_Z = registerZCrystalItem("crystalium_z", CRYSTAL_GEM, "crystal")
    val DIGIUM_Z = registerZCrystalItem("digium_z", DIGITAL_GEM, "digital")
    val ELDRIUM_Z = registerZCrystalItem("eldrium_z", ELDRITCH_GEM, "eldritch")
    val LIGHTINIUM_Z = registerZCrystalItem("lightinium_z", LIGHT_GEM, "light")
    val MYSTERIUM_Z = registerZCrystalItem("mysterium_z", MYSTERY_GEM, "mystery")
    val NUCLIUM_Z = registerZCrystalItem("nuclium_z", NUCLEAR_GEM, "nuclear")
    val PLASTINIUM_Z = registerZCrystalItem("plastinium_z", PLASTIC_GEM, "plastic")
    val SHADIUM_Z = registerZCrystalItem("shadium_z", SHADOW_GEM, "shadow")
    val SLIMIUM_Z = registerZCrystalItem("slimium_z", SLIME_GEM, "slime")
    val SOUNDIUM_Z = registerZCrystalItem("soundium_z", SOUND_GEM, "sound")
    val WINDIUM_Z = registerZCrystalItem("windium_z", WIND_GEM, "wind")
    
    val memories = mutableSetOf<Item>()
    val BLOOD_MEMORY = registerMemoryItem("blood_memory")
    val COSMIC_MEMORY = registerMemoryItem("cosmic_memory")
    val CRYSTAL_MEMORY = registerMemoryItem("crystal_memory")
    val DIGITAL_MEMORY = registerMemoryItem("digital_memory")
    val ELDRITCH_MEMORY = registerMemoryItem("eldritch_memory")
    val LIGHT_MEMORY = registerMemoryItem("light_memory")
    val MYSTERY_MEMORY = registerMemoryItem("mystery_memory")
    val NUCLEAR_MEMORY = registerMemoryItem("nuclear_memory")
    val PLASTIC_MEMORY = registerMemoryItem("plastic_memory")
    val SHADOW_MEMORY = registerMemoryItem("shadow_memory")
    val SLIM_MEMORY = registerMemoryItem("slime_memory")
    val SOUND_MEMORY = registerMemoryItem("sound_memory")
    val WIND_MEMORY = registerMemoryItem("wind_memory")

    val teraShards = mutableSetOf<Item>()
    val BLOOD_TERA_SHARD = registerTeraShardItem("blood_tera_shard", GravelmonElementalTypes.BLOOD);
    val COSMIC_TERA_SHARD = registerTeraShardItem("cosmic_tera_shard", GravelmonElementalTypes.COSMIC);
    val CRYSTAL_TERA_SHARD = registerTeraShardItem("crystal_tera_shard", GravelmonElementalTypes.CRYSTAL);
    val DIGITAL_TERA_SHARD = registerTeraShardItem("digital_tera_shard", GravelmonElementalTypes.DIGITAL);
    val ELDRITCH_TERA_SHARD = registerTeraShardItem("eldritch_tera_shard", GravelmonElementalTypes.ELDRITCH);
    val LIGHT_TERA_SHARD = registerTeraShardItem("light_tera_shard", GravelmonElementalTypes.LIGHT);
    val MYSTERY_TERA_SHARD = registerTeraShardItem("mystery_tera_shard", GravelmonElementalTypes.MYSTERY);
    val NUCLEAR_TERA_SHARD = registerTeraShardItem("nuclear_tera_shard", GravelmonElementalTypes.NUCLEAR);
    val PLASTIC_TERA_SHARD = registerTeraShardItem("plastic_tera_shard", GravelmonElementalTypes.PLASTIC);
    val SHADOW_TERA_SHARD = registerTeraShardItem("shadow_tera_shard", GravelmonElementalTypes.SHADOW);
    val SLIME_TERA_SHARD = registerTeraShardItem("slime_tera_shard", GravelmonElementalTypes.SLIME);
    val SOUND_TERA_SHARD = registerTeraShardItem("sound_tera_shard", GravelmonElementalTypes.SOUND);
    val WIND_TERA_SHARD = registerTeraShardItem("wind_tera_shard", GravelmonElementalTypes.WIND);
    
    val heldItems = mutableSetOf<Item>()
    val FROST_HEAL = create(gravelmonResource("frost_heal"), StatusCureItem("frost_heal", GravelmonStatus.FROSTBITE, block = GEBBlocks.FROST_HEAL));
    val POLARIZED_GLASS = heldItem("polarized_glass", Item(Item.Properties()))
    val TRAINING_WHEELS = heldItem("training_wheels", Item(Item.Properties()))
    val OLD_SHIELD = heldItem("old_shield", Item(Item.Properties()));
    val SHOCKING_ORB = heldItem("shocking_orb", Item(Item.Properties()));
    val EARMUFFS = heldItem("earmuffs", Item(Item.Properties()));
    val BOOK_OF_SIN = heldItem("book_of_sin", Item(Item.Properties()));
    val MIDNIGHT_SEED = heldItem("midnight_seed", Item(Item.Properties()));
    val SNOWY_SEED = heldItem("snowy_seed", Item(Item.Properties()));
    val SHINING_SEED = heldItem("shining_seed", Item(Item.Properties()));

//    val AVOCA_BERRY = berryItem("avoca", GEBBlocks.AVOCA_BERRY)
//    val BENASI_BERRY = berryItem("benasi", GEBBlocks.BENASI_BERRY)
//    val CARABA_BERRY = berryItem("caraba", GEBBlocks.CARABA_BERRY)
//    val CHUVA_BERRY = berryItem("chuva", GEBBlocks.CHUVA_BERRY)
//    val DRASH_BERRY = berryItem("drash", GEBBlocks.DRASH_BERRY)
//    val JIMACA_BERRY = berryItem("jimaca", GEBBlocks.JIMACA_BERRY)
//    val MELIRUN_BERRY = berryItem("melirun", GEBBlocks.MELIRUN_BERRY)
//    val NINIKU_BERRY = berryItem("niniku", GEBBlocks.NINIKU_BERRY)
//    val OKAB_BERRY = berryItem("okab", GEBBlocks.OKAB_BERRY)
//    val TABAKO_BERRY = berryItem("tabako", GEBBlocks.TABAKO_BERRY)
//    val TUNAB_BERRY = berryItem("tunab", GEBBlocks.TUNAB_BERRY)
//    val VALUM_BERRY = berryItem("valum", GEBBlocks.VALUM_BERRY)
//    val HAFLI_BERRY = berryItem("hafli", GEBBlocks.HAFLI_BERRY)

    //TODO aprijuice items and pokedexes


    fun registerGemItem(name: String, block: Block, vararg lootPoolResourceLocation: String): Item {
        val item = heldItem(name, GemItem(Item.Properties(), block))
        if (!GravelsExtendedBattles.CONFIG.implementedTypes.contains(name.replace("_gem".toRegex(), ""))) return item
        gems.add(item)
        lootPoolResourceLocation.forEach { lootPool-> GEBLootPoolManager.addUncommonItemToLootPool(cobblemonResource("ruins/common/$lootPool"), item) }
        return item
    }

    fun registerZCrystalItem(name: String, gem: Item?, type: String): Item {
        val item : Item = if(megaShowdownIsLoaded()) {
            val elementalType = ElementalTypes.get(type) ?: throw IllegalArgumentException("Elemental type not found for $name")
            create(gravelmonResource(name), MegaShowdownCompat.registerZCrystal(name, elementalType))
        } else heldItem(name, GEBZCrystal(type))
        if (!GravelsExtendedBattles.CONFIG.implementedTypes.contains(type)) return item
        zCrystals.add(item)
        return item
    }

    fun registerPlateItem(name: String, type: String): Item {
        plateTypes += type
        val item : Item = if(megaShowdownIsLoaded()) {
            create(gravelmonResource(name), MegaShowdownCompat.registerPlateItem(type))
        } else heldItem(name, GEBArceusPlateItem(type))
        if (!GravelsExtendedBattles.CONFIG.implementedTypes.contains(type)) return item
        plates.add(item)
        return item
    }

    fun registerMemoryItem(name: String): Item {
        val type = name.replace("_memory".toRegex(), "")
        val item : Item = if(megaShowdownIsLoaded()) {
            create(gravelmonResource(name), MegaShowdownCompat.registerMemoryItem(type))
        } else heldItem(name, GEBMemoryItem(type))
        if (!GravelsExtendedBattles.CONFIG.implementedTypes.contains(type)) return item
        memories.add(item)
        return item
    }

    fun registerTeraShardItem(name: String, type: ElementalType): Item {
        val item : Item = if(megaShowdownIsLoaded()) {
            create(gravelmonResource(name), MegaShowdownCompat.registerTeraShardItem(type))
        } else heldItem(name, GEBTeraShardItem(type.name))
        if (!GravelsExtendedBattles.CONFIG.implementedTypes.contains(type.name)) return item
        teraShards.add(item)
        teraShardsByType[type] = item
        return item
    }

    private fun heldItem(name: String): Item = heldItem(name, Item(Item.Properties()))

    private fun heldItem(name: String, item: Item): Item = create(gravelmonResource(name), item).also {
        CobblemonHeldItemManager.registerRemap(it, name.lowercase().replace("_",""))
    }

    private fun blockItem(name: String, block: Block, rarity: Rarity = Rarity.COMMON): BlockItem = this.create(gravelmonResource(name), BlockItem(block, Item.Properties().rarity(rarity)))

//    @JvmStatic
//    fun registerBerryIntegrations() {
//        if (berriesRegistered) return
//        berriesRegistered = true
//
//        listOf(
//            "avoca" to AVOCA_BERRY,
//            "benasi" to BENASI_BERRY,
//            "caraba" to CARABA_BERRY,
//            "chuva" to CHUVA_BERRY,
//            "drash" to DRASH_BERRY,
//            "jimaca" to JIMACA_BERRY,
//            "melirun" to MELIRUN_BERRY,
//            "niniku" to NINIKU_BERRY,
//            "okab" to OKAB_BERRY,
//            "tabako" to TABAKO_BERRY,
//            "tunab" to TUNAB_BERRY,
//            "valum" to VALUM_BERRY,
//            "hafli" to HAFLI_BERRY,
//        ).forEach { item ->
//            CobblemonItemsAccessor.getBerries()[cobblemonResource("${item.first}_berry")] = item.second
//            Cobblemon.implementation.registerCompostable(item.second, .65f)
//        }
//    }
//
//    private fun berryItem(name: String, berryBlock: BerryBlock): BerryItem {
//        val finalName = "${name}_berry"
//        val item = this.create(finalName, BerryItem(berryBlock))
//        return item
//    }
//
//    @JvmStatic
//    fun berryItem(name: String, berryItem: BerryItem): BerryItem {
//        val finalName = "${name}_berry"
//        val item = this.create(finalName, berryItem)
//        return item
//    }
}