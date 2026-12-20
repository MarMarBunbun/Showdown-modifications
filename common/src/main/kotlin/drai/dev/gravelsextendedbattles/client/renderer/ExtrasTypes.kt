package drai.dev.gravelsextendedbattles.client.renderer

import com.cobblemon.mod.common.api.types.ElementalType
import com.cobblemon.mod.common.api.types.ElementalTypes
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles
import drai.dev.gravelsextendedbattles.additions.types.GravelmonElementalTypes
import drai.dev.gravelsextendedbattles.showdown.ShowdownTypeChart

/**
 * GEB's types for Cobblemon Battle Extras and Cobblemon Party Extras, which each keep their own list and chart of the 18 vanilla types:
 * the types to check, their matchups from the Showdown chart GEB battles with, and the column of their icon on GEB's type sheet.
 */
object ExtrasTypes {
    private var implementedFor: List<String>? = null
    private var implemented: List<ElementalType> = emptyList()
    private var names: Array<String> = emptyArray()

    /** The implemented types in the order of the type sheet. */
    @JvmStatic
    fun types(): List<ElementalType> {
        val configured = GravelsExtendedBattles.CONFIG.implementedTypes
        synchronized(this) {
            if (implementedFor != configured) {
                implemented = GravelmonElementalTypes.getImplementedTypes().sortedBy { it.textureXMultiplier }
                names = implemented.map { it.name.lowercase() }.toTypedArray()
                implementedFor = configured.toList()
            }
            return implemented
        }
    }

    /** The implemented types' names, lowercase, in the order of the type sheet. */
    @JvmStatic
    fun typeNames(): Array<String> {
        types()
        synchronized(this) { return names }
    }

    /** The column of a type on the type sheet (GEB's, which these mods draw from through [TypeSheetRedirect]); -1 for no type. */
    @JvmStatic
    fun sheetColumn(name: String?): Int = type(name)?.textureXMultiplier ?: -1

    @JvmStatic
    fun type(name: String?): ElementalType? = if (name.isNullOrBlank()) null else ElementalTypes.get(name.trim().lowercase())

    /** An [attacker] move's multiplier on one [defender] type: from GEB's chart, neutral for a type it does not know. */
    @JvmStatic
    fun multiplier(attacker: String, defender: String?): Float {
        if (defender.isNullOrBlank()) return 1f
        return ShowdownTypeChart.multiplier(attacker, defender) ?: 1f
    }

    /** An [attacker] move's multiplier on a Pokemon of [primary] and [secondary] type. */
    @JvmStatic
    fun multiplier(attacker: String, primary: String?, secondary: String?): Float =
        multiplier(attacker, primary) * if (secondary == null || secondary.equals(primary, ignoreCase = true)) 1f else multiplier(attacker, secondary)

    /** The implemented types whose moves hit a Pokemon of [primary] and [secondary] type for a multiplier from [min] to [max]. */
    @JvmStatic
    fun attackers(primary: ElementalType, secondary: ElementalType?, min: Float, max: Float): MutableList<ElementalType> =
        types().filter { multiplier(it.name, primary.name, secondary?.name) in min..max }.toMutableList()
}
