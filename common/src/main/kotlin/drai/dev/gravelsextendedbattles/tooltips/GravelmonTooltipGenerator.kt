package drai.dev.gravelsextendedbattles.tooltips

import com.cobblemon.mod.common.api.text.gray
import com.cobblemon.mod.common.item.PokeBallItem
import com.cobblemon.mod.common.client.tooltips.TooltipGenerator
import com.cobblemon.mod.common.util.asTranslated
import net.minecraft.ChatFormatting
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

/**
 * The description lines of Gravelmon's items (`item.gravelmon.<name>.tooltip` in the lang files), on both loaders. Cobblemon's own generator
 * only covers its own namespace.
 *
 * Gravelmon registers its Poke Balls as `cobblemon:<name>` balls on `gravelmon:<name>` items, so a ball is looked up by its item first: looking
 * it up by the ball's name only (`item.cobblemon.<name>.tooltip`) found nothing, and no ball showed what it does (Gravelmon-Mod#240).
 */
object GravelmonTooltipGenerator : TooltipGenerator() {
    private const val NAMESPACE = "gravelmon"

    @Suppress("DEPRECATION")
    override fun generateTooltip(stack: ItemStack, lines: MutableList<Component>): MutableList<Component>? {
        val key = stack.item.builtInRegistryHolder().unwrapKey().orElse(null)?.location() ?: return null
        if (key.namespace != NAMESPACE) return null
        val ball = (stack.item as? PokeBallItem)?.pokeBall?.name
        val bases = listOfNotNull("${stack.descriptionId}.tooltip", ball?.let { "item.${it.namespace}.${it.path}.tooltip" })
        val language = Language.getInstance()
        return tooltipLines(bases, language::has) { language.getOrDefault(it) }.mapTo(mutableListOf()) { line ->
            val text = line.key.asTranslated()
            if (line.warning) text.withStyle(ChatFormatting.DARK_RED) else text.gray()
        }
    }

    /** One line of a tooltip: its lang key, and whether it is a warning (shown in red). */
    data class Line(val key: String, val warning: Boolean = false)

    /**
     * The lines of the first of [bases] that has any: `<base>` itself, then the numbered ones, `<base>_1`, `<base>_2`, ... or `<base>1`,
     * `<base>2`, ... (both spellings are in Gravelmon's lang files). A numbered line written in capitals is a warning, such as the Nuzlocke
     * Ball's "RELEASES YOUR POKEMON WHEN THEY FAINT".
     */
    fun tooltipLines(bases: List<String>, has: (String) -> Boolean, text: (String) -> String? = { null }): List<Line> {
        for (base in bases) {
            val found = mutableListOf<Line>()
            if (has(base)) found += Line(base)
            for (separator in listOf("_", "")) {
                var i = 1
                while (has("$base$separator$i")) {
                    val key = "$base$separator$i"
                    found += Line(key, warning = text(key)?.let(::isShouted) ?: false)
                    i++
                }
            }
            if (found.isNotEmpty()) return found
        }
        return emptyList()
    }

    private fun isShouted(text: String): Boolean = text.any { it.isLetter() } && text == text.uppercase()
}
