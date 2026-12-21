package drai.dev.gravelsextendedbattles.ondemand

import com.google.gson.JsonElement
import com.google.gson.JsonObject

/**
 * Gives every species the flag features its forms' aspects need: one
 * `data/gravelmon/species_feature_assignments/aspect_<aspect>.json` per aspect, naming each species with a form that carries it.
 *
 * Cobblemon only applies a flag feature (`epoch`, `seviian`) to a Pokemon whose species has that feature. Without it the aspect is
 * dropped, so `gallade epoch`, as an evolution result, a spawn or a `/pokegive`, gives the base form. The species files and additions
 * list their features in `features`, but that list comes from the site and misses some forms' aspects. In an addition the list also
 * *replaces* the species' features, so the last addition applied wins. An assignment only adds, whatever else sets the features.
 *
 * Mega aspects are left out: `mega_evolution.json` ([ExtrasBuilder]) and Mega Showdown give those.
 */
object FormFeatureAssignments {
    const val FOLDER = "data/gravelmon/species_feature_assignments"

    fun build(files: Map<String, JsonElement>): Map<String, JsonElement> {
        val speciesByAspect = java.util.TreeMap<String, java.util.TreeSet<String>>()
        for ((path, element) in files) {
            val file = element.takeIf { it.isJsonObject }?.asJsonObject ?: continue
            val species = when {
                path.startsWith(SpeciesFileBuilder.SPECIES_FOLDER + "/") -> path.substringAfterLast('/').removeSuffix(".json")
                path.startsWith(SpeciesFileBuilder.ADDITIONS_FOLDER + "/") -> JsonTrees.string(file, "target")?.substringAfter(':') ?: continue
                else -> continue
            }.lowercase()
            for (form in JsonTrees.objects(file, "forms")) {
                for (aspect in aspectsOf(form)) speciesByAspect.getOrPut(aspect) { java.util.TreeSet() } += species
            }
        }
        return speciesByAspect.entries.associate { (aspect, species) ->
            "$FOLDER/aspect_$aspect.json" to JsonTrees.obj(
                "pokemon" to JsonTrees.strings(species),
                "features" to JsonTrees.strings(listOf(aspect)),
            )
        }
    }

    private fun aspectsOf(form: JsonObject): List<String> =
        JsonTrees.list(form, "aspects")?.mapNotNull { it.takeIf { e -> e.isJsonPrimitive }?.asString?.trim()?.lowercase() }
            ?.filter { it.isNotEmpty() && !it.startsWith("mega") && it.all { c -> c.isLetterOrDigit() || c == '_' } }
            ?: emptyList()
}
