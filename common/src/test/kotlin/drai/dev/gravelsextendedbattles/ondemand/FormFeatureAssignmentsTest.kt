package drai.dev.gravelsextendedbattles.ondemand

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FormFeatureAssignmentsTest {
    private fun json(text: String): JsonElement = JsonParser.parseString(text)

    private fun species(path: String, assignments: Map<String, JsonElement>) =
        assignments[path]?.asJsonObject?.getAsJsonArray("pokemon")?.map { it.asString }

    @Test
    fun `every species with a form of an aspect gets that feature, the ones its features list misses too`() {
        val files = mapOf(
            // An addition whose features list (from the site) misses raianian.
            "data/gravelmon/species_additions/gallade.json" to json(
                """{"target":"cobblemon:gallade","features":["epoch"],"forms":[{"name":"Epoch","aspects":["epoch"]},{"name":"Raianian","aspects":["raianian"]},{"name":"mega_epoch","aspects":["mega","epoch"]}]}""",
            ),
            "data/gravelmon/species_additions/kirlia.json" to json("""{"target":"cobblemon:kirlia","forms":[{"name":"Epoch","aspects":["epoch"]}]}"""),
            // One of Gravelmon's own species: named by its file.
            "data/cobblemon/species/raianian/smolfin.json" to json("""{"name":"Smolfin","forms":[{"name":"Raianian","aspects":["Raianian"]}]}"""),
            "data/gravelmon/dexes/x.json" to json("""{"forms":[{"aspects":["ignored"]}]}"""),
        )
        val assignments = FormFeatureAssignments.build(files)

        assertEquals(
            setOf("aspect_epoch.json", "aspect_raianian.json"),
            assignments.keys.map { it.substringAfterLast('/') }.toSet(),
            "one file per aspect; mega aspects and files that are not species are left out",
        )
        assertEquals(listOf("gallade", "kirlia"), species("data/gravelmon/species_feature_assignments/aspect_epoch.json", assignments))
        assertEquals(listOf("gallade", "smolfin"), species("data/gravelmon/species_feature_assignments/aspect_raianian.json", assignments))
        assertEquals(
            listOf("raianian"),
            assignments.getValue("data/gravelmon/species_feature_assignments/aspect_raianian.json").asJsonObject.getAsJsonArray("features").map { it.asString },
        )
    }
}
