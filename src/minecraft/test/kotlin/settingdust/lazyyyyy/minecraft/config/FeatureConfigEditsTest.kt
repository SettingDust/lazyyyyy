package settingdust.lazyyyyy.minecraft.config

import settingdust.lazyyyyy.bootstrap.api.config.FeatureConfig
import settingdust.lazyyyyy.bootstrap.api.config.FeatureDefinition
import settingdust.lazyyyyy.bootstrap.util.TriState
import settingdust.lazyyyyy.bootstrap.util.config.ConfigIO
import settingdust.lazyyyyy.bootstrap.util.config.FeatureEvaluator
import java.io.IOException
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.io.path.writeText

/** Standalone regression test; no game, loader, or test framework required. */
fun main() {
    val changes = mapOf("feature" to TriState.FALSE)
    for (nl in listOf("\r\n", "\n", "\r")) {
        val prefix = listOf("\u000c# comment\\", " ! comment\\", "", "feature:true", "other=keep\\",
            " feature=not-a-key", "path=even\\\\").joinToString(nl, postfix = nl)
        val escapedKey = "fea\\u0074ure=tr\\" + nl + " ue"
        for (ending in listOf("", nl)) {
            check(FeatureConfigEdits.merge(prefix + escapedKey + ending, changes) == prefix + "feature=false" + ending)
        }
        for (tail in listOf("other=tail\\", "other=tail\\" + nl, "other=tail\\" + nl + nl)) {
            val merged = FeatureConfigEdits.merge(prefix + tail, changes + ("extra key:" to TriState.DEFAULT))
            val expectedPrefix = prefix.replace("feature:true", "feature=false")
            check(merged == expectedPrefix + "other=tail\\" + nl + nl + "extra\\ key\\:=default" + nl)
            val parsed = Properties().apply { load(merged.reader()) }
            check(parsed.getProperty("other") == "tail" && parsed.getProperty("extra key:") == "default")
        }
    }
    check(FeatureConfigEdits.merge("untouched=1\r\nfeature=true\rother=2\n", changes) ==
        "untouched=1\r\nfeature=false\rother=2\n")

    val directory = createTempDirectory("feature-config-test-")
    val file = directory.resolve("nested/features.properties")
    try {
        FeatureConfigEdits.save(file, emptyMap())
        check(!file.exists())
        FeatureConfigEdits.save(file, changes)
        check(file.readText() == "feature=false" + System.lineSeparator())
        val config = object : FeatureConfig {
            override fun getFilePath() = file
            override fun getFileHeader() = arrayOf("Test")
            override fun getDefinitions() = listOf(FeatureDefinition.enabled("feature"))
            override fun getStates() = emptyMap<String, TriState>()
            override fun getDefaults() = mapOf("feature" to true)
            override fun getConditions() = emptyMap<String, FeatureEvaluator.DisableCondition>()
            override fun getStringListOptions() = options
            val options = mutableMapOf("names" to setOf("before"))
        }
        file.deleteIfExists()
        check(ConfigIO.load(config)["feature"] == TriState.DEFAULT)
        check(config.options["names"].orEmpty().isEmpty())
        config.options["names"] = setOf("one", "two")
        ConfigIO.save(config, changes)
        check(ConfigIO.load(config) == changes)
        FeatureConfigEdits.save(file, mapOf("feature" to TriState.TRUE))
        check(ConfigIO.load(config)["feature"] == TriState.TRUE)
        check(config.options["names"] == setOf("one", "two"))

        val before = file.readBytes()
        val failure = IOException("Simulated write failure")
        check(runCatching {
            ConfigIO.replaceFile(file) { writer ->
                writer.write("partial")
                writer.flush()
                check(file.parent.listDirectoryEntries().size == 2)
                throw failure
            }
        }.exceptionOrNull() === failure)
        check(file.readBytes().contentEquals(before))
        check(file.parent.listDirectoryEntries() == listOf(file))

        val invalid = "feature=true\nnames=partial\ninvalid=\\u12ZZ\n"
        file.writeText(invalid)
        val error = runCatching { ConfigIO.load(config) }.exceptionOrNull()
        check(error is IOException && error.cause is IllegalArgumentException)
        check(config.options["names"] == setOf("one", "two"))
        check(runCatching { FeatureConfigEdits.save(file, changes) }.exceptionOrNull() is IOException)
        check(file.readText() == invalid)
    } finally {
        file.deleteIfExists()
        file.parent.deleteIfExists()
        directory.deleteIfExists()
    }
    println("FeatureConfigEdits standalone regression passed")
}
