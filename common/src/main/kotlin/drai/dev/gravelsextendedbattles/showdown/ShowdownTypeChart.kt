package drai.dev.gravelsextendedbattles.showdown

import drai.dev.gravelsextendedbattles.GravelsExtendedBattles

/**
 * The type matchups of the Showdown type chart GEB battles with (`typechart.js`, or `typechart2.js` with `enableFangameTypechart`),
 * read from GEB's own copy, for showing effectiveness outside a battle's own messages: what other mods' battle screens show must be
 * what the battle does.
 */
object ShowdownTypeChart {
    private const val FOLDER = "/drai/dev/gravelsextendedbattles/"

    // Read once per chart file: the config can change between worlds, the file cannot.
    private val charts = mutableMapOf<String, Map<String, Map<String, Float>>>()

    /**
     * The multiplier of an [attacker] move on a [defender] Pokemon type; null when the chart lacks either type. A matchup the chart
     * leaves out is neutral, as in Showdown. Names ignore case.
     */
    @JvmStatic
    fun multiplier(attacker: String, defender: String): Float? = multiplier(current(), attacker, defender)

    fun multiplier(chart: Map<String, Map<String, Float>>, attacker: String, defender: String): Float? {
        val attacking = attacker.lowercase()
        if (attacking !in chart) return null
        return chart[defender.lowercase()]?.let { it[attacking] ?: 1f }
    }

    private fun current(): Map<String, Map<String, Float>> {
        val file = if (GravelsExtendedBattles.CONFIG.enableFangameTypechart) "typechart2.js" else "typechart.js"
        return synchronized(charts) {
            charts.getOrPut(file) {
                val text = ShowdownTypeChart::class.java.getResourceAsStream(FOLDER + file)?.use { it.readBytes().decodeToString() }
                if (text == null) emptyMap() else parse(text)
            }
        }
    }

    private val ENTRY = Regex("""(?m)^\s*([a-z]+)\s*:\s*\{\s*damageTaken\s*:\s*\{([^}]*)\}""")
    // Attacking types are capitalised (`Fire: 1`); lowercase keys are weather and status immunities (`sandstorm`, `brn`, `fallout`).
    private val MATCHUP = Regex("""\b([A-Z][A-Za-z]*)\s*:\s*(\d)""")

    /**
     * The `damageTaken` tables of a Showdown type chart: defending type -> attacking type -> multiplier, all lowercase. Showdown's codes:
     * 0 normal, 1 weak (x2), 2 resists (x0.5), 3 immune.
     */
    fun parse(text: String): Map<String, Map<String, Float>> =
        ENTRY.findAll(text).associate { entry ->
            entry.groupValues[1] to MATCHUP.findAll(entry.groupValues[2]).mapNotNull { matchup ->
                val multiplier = when (matchup.groupValues[2]) {
                    "0" -> 1f
                    "1" -> 2f
                    "2" -> 0.5f
                    "3" -> 0f
                    else -> null
                }
                multiplier?.let { matchup.groupValues[1].lowercase() to it }
            }.toMap()
        }
}
