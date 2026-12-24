package drai.dev.gravelsextendedbattles.registries

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ArceusPlateChoicesTest {
    @Test
    fun withPlateTypes_AddsTheMissingTypesAfterTheVanillaOnes() {
        assertEquals(listOf("fire", "water", "sound", "cosmic"), ArceusPlateChoices.withPlateTypes(listOf("fire", "water"), listOf("sound", "cosmic")))
    }

    @Test
    fun withPlateTypes_WhenAppliedAgain_DoesNotRepeatThem() {
        // The species features are loaded once, but a type already in the list must not be added twice.
        assertEquals(listOf("fire", "sound"), ArceusPlateChoices.withPlateTypes(listOf("fire", "sound"), listOf("Sound")))
    }
}
