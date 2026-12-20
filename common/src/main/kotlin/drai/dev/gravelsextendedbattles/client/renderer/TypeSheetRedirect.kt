package drai.dev.gravelsextendedbattles.client.renderer

import drai.dev.gravelsextendedbattles.additions.types.GravelmonElementalTypes
import drai.dev.gravelsextendedbattles.gravelmonResource
import net.minecraft.resources.ResourceLocation

/**
 * Other mods (Cobblemon Battle Extras, Cobblemon Party Extras, ...) draw type icons from
 * Cobblemon's type sheets and assume its 18 columns, so the UVs of every type past the
 * vanilla ones come out wrong. These helpers point such draws at Gravelmon's sheets, whose
 * columns match each type's textureXMultiplier, with the real column count.
 */
object TypeSheetRedirect {
    private const val VANILLA_TYPE_COUNT = 18

    private val sheets = mapOf(
        ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/types.png") to gravelmonResource("textures/gui/types.png"),
        ResourceLocation.fromNamespaceAndPath("cobblemon", "textures/gui/types_small.png") to gravelmonResource("textures/gui/types_small.png"),
    )

    /** Gravelmon's sheet for a Cobblemon type sheet, else the texture unchanged. */
    @JvmStatic
    fun sheetFor(texture: ResourceLocation): ResourceLocation = sheets[texture] ?: texture

    /**
     * The Gravelmon sheet to draw instead, or null to leave the draw alone: only for a Cobblemon type
     * sheet drawn as a row of square icons, whether the caller counted 18 types or all of them.
     */
    @JvmStatic
    fun redirect(texture: ResourceLocation, textureWidth: Int, textureHeight: Int): ResourceLocation? {
        val sheet = sheets[texture] ?: return null
        if (textureWidth != VANILLA_TYPE_COUNT * textureHeight && textureWidth != sheetWidth(textureHeight)) return null
        return sheet
    }

    /** The width of a Gravelmon sheet whose square icons are [iconSize] pixels. */
    @JvmStatic
    fun sheetWidth(iconSize: Int): Int = GravelmonElementalTypes.TYPE_COUNT * iconSize

    /** A sheet width a caller computed for Cobblemon's 18 types, for all of them. */
    @JvmStatic
    fun sheetWidth(vanillaWidth: Float): Float = vanillaWidth / VANILLA_TYPE_COUNT * GravelmonElementalTypes.TYPE_COUNT
}
