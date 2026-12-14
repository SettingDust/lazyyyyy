package settingdust.lazyyyyy.minecraft.config

import settingdust.lazyyyyy.bootstrap.util.TriState
import java.io.IOException
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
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
        val invalid = "invalid=\\u12ZZ\n"
        file.writeText(invalid)
        check(runCatching { FeatureConfigEdits.save(file, changes) }.exceptionOrNull() is IOException)
        check(file.readText() == invalid)
    } finally {
        file.deleteIfExists()
        file.parent.deleteIfExists()
        directory.deleteIfExists()
    }
    println("FeatureConfigEdits standalone regression passed")
}
