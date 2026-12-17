package cloche.standard

import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.google.gson.JsonObject
import earth.terrarium.cloche.api.target.FabricTarget
import net.msrandom.minecraftcodev.core.utils.isUnobfuscatedVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.*
import java.util.zip.ZipFile

/** Keep the native Fabric metadata, merging only the version predicates and gated mixins. */
@CacheableTask
abstract class MergeFabricMetadata : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val members: ConfigurableFileCollection

    @get:OutputFile
    abstract val output: RegularFileProperty

    @TaskAction
    fun merge() {
        val inputs = members.files.associate { file ->
            file.name to ZipFile(file).use { jar ->
                val entry = requireNotNull(jar.getEntry("fabric.mod.json")) { "$file: missing fabric.mod.json" }
                jar.getInputStream(entry).reader().use { JsonParser.parseReader(it).asJsonObject }
            }
        }
        require(inputs.size == members.files.size) { "Duplicate Fabric member filenames" }
        output.get().asFile.writeText(mergeFabricMetadata(inputs).toString())
    }
}

internal fun Project.fabricMergeContents(part: ContainerScope, targets: List<FabricTarget>) {
    require(targets.size >= 2 && targets.distinct().size == targets.size) {
        "${part.name}: select at least two distinct Fabric targets"
    }
    val metadata = tasks.register<MergeFabricMetadata>("${part.name}MergeFabricMetadata") {
        output.set(layout.buildDirectory.file("generated/metadata/${part.name}/fabric.mod.json"))
    }
    for (target in targets) {
        require(isUnobfuscatedVersion(target.minecraftVersion.get())) {
            "${part.name}: use separate Fabric container members for mapped target ${target.name}"
        }
        val release = namedProducers.release(target)
        metadata.configure { members.from(release) }
        part.embedTarget(target) { exclude("fabric.mod.json") }
    }
    part.contents { from(metadata.flatMap { it.output }) }
}

/** A predicate array is an OR. Never fill gaps between supported versions. */
internal fun mergeFabricMetadata(inputs: Map<String, JsonObject>): JsonObject {
    val versions = JsonArray()
    val mixins = JsonArray()
    var common: JsonObject? = null
    for ((name, input) in inputs.toSortedMap()) {
        val json = input.deepCopy()
        val version = json.getAsJsonObject("depends")?.remove("minecraft")
            ?: error("$name: missing depends.minecraft")
        val predicates = if (version.isJsonArray) version.asJsonArray else JsonArray().apply { add(version) }
        require(predicates.size() > 0) { "$name: empty depends.minecraft" }
        for (predicate in predicates) {
            require(predicate.isJsonPrimitive && predicate.asJsonPrimitive.isString) { "$name: invalid Minecraft predicate $predicate" }
            if (!versions.contains(predicate)) versions.add(predicate)
        }
        json.remove("mixins")?.asJsonArray?.forEach { if (!mixins.contains(it)) mixins.add(it) }
        if (common == null) common = json
        val previous = common
        val conflicts = (previous.keySet() + json.keySet()).filter { previous[it] != json[it] }
        require(conflicts.isEmpty()) { "$name: conflicting fabric.mod.json fields $conflicts" }
    }
    return requireNotNull(common) { "No Fabric metadata inputs" }.apply {
        getAsJsonObject("depends").add("minecraft", versions)
        if (mixins.size() > 0) add("mixins", mixins)
    }
}
