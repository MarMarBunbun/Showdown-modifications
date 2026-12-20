package drai.dev.gravelsextendedbattles.additions

import com.cobblemon.mod.common.api.data.JsonDataRegistry
import drai.dev.gravelsextendedbattles.GravelsExtendedBattles
import drai.dev.gravelsextendedbattles.gravelmonResource
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import java.io.File

/**
 * The changes GEB makes to Cobblemon's species (the JSON files of `data/<namespace>/<name>/`). A reload only reads the files as text; they are parsed and
 * applied by [reload] once Cobblemon's species are loaded ([onSpeciesFinished]) and [readyToApply] says so. Parsed earlier (GEB's registries
 * load before Cobblemon's species), a species name such as a recipient would not be known to be one, and an evolution's `result` or a
 * `preEvolution` would name no species.
 *
 * A file that cannot be read or parsed is left out, with an error in the log, instead of failing the whole reload: one bad change from a
 * data pack should not keep a world from loading.
 */
abstract class SpeciesChangeRegistry<T>(name: String) : JsonDataRegistry<T> {
    final override val resourcePath: String = name
    final override val id: ResourceLocation = gravelmonResource(name)
    final override val type: PackType = PackType.SERVER_DATA

    private var texts: Map<ResourceLocation, String> = emptyMap()

    // Set from the reload and from the species observable, which Cobblemon emits on the Showdown thread.
    @Volatile
    private var textsRead = false

    @Volatile
    private var speciesFinished = false

    final override fun reload(manager: ResourceManager) {
        val read = linkedMapOf<ResourceLocation, String>()
        manager.listResources(resourcePath) { location -> location.path.endsWith(JsonDataRegistry.JSON_EXTENSION) }.forEach { (identifier, resource) ->
            val resolvedIdentifier = ResourceLocation.fromNamespaceAndPath(identifier.namespace, File(identifier.path).nameWithoutExtension)
            try {
                read[resolvedIdentifier] = resource.open().use { stream -> stream.bufferedReader().readText() }
            } catch (exception: Exception) {
                GravelsExtendedBattles.LOGGER.error("Skipping $identifier ($resourcePath), which cannot be read", exception)
            }
        }
        synchronized(this) {
            texts = read
            textsRead = true
        }
        applyChanges()
    }

    /** Called when Cobblemon's species are loaded. */
    fun onSpeciesFinished() {
        speciesFinished = true
        applyChanges()
    }

    /** Anything else the changes wait for besides the species. */
    protected open fun readyToApply(): Boolean = true

    /** Forgets what [readyToApply] waited for, once the changes are applied. */
    protected open fun applied() {}

    @Synchronized
    fun applyChanges() {
        if (!textsRead || !speciesFinished || !readyToApply()) return
        textsRead = false
        speciesFinished = false
        applied()
        val data = linkedMapOf<ResourceLocation, T>()
        for ((identifier, text) in texts) {
            try {
                data[identifier] = parse(text.reader().buffered(), identifier)
            } catch (exception: Exception) {
                GravelsExtendedBattles.LOGGER.error("Skipping $identifier ($resourcePath), which cannot be parsed", exception)
            }
        }
        reload(data)
        GravelsExtendedBattles.LOGGER.info("Applied {} {} files", data.size, resourcePath)
    }

    override fun sync(player: ServerPlayer) {
        // Nothing to send: the client is never told about these changes.
    }
}
