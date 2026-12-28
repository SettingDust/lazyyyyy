package settingdust.lazyyyyy.minecraft

import org.apache.logging.log4j.LogManager
import settingdust.lazyyyyy.bootstrap.api.config.FeatureConfig
import settingdust.lazyyyyy.bootstrap.api.config.FeatureDefinition
import settingdust.lazyyyyy.bootstrap.util.TriState
import settingdust.lazyyyyy.bootstrap.util.config.ConfigIO
import settingdust.lazyyyyy.bootstrap.util.config.FeatureEvaluator
import java.io.IOException
import java.nio.file.Path
import kotlin.io.path.Path

/**
 * Configuration manager for Lazyyyyy mixin features.
 * Implements FeatureConfig interface with properties-based persistence.
 */
object LazyyyyyMixinConfig : FeatureConfig {
    const val FEATURE_LAZY_ENTITY_RENDERERS = "lazy_entity_renderers"
    const val FEATURE_LAZY_ENTITY_RENDERERS_ENTITIES = "lazy_entity_renderers.entities"
    const val FEATURE_LAZY_ENTITY_RENDERERS_BLOCK_ENTITIES = "lazy_entity_renderers.block_entities"
    const val FEATURE_LAZY_ENTITY_RENDERERS_PLAYERS = "lazy_entity_renderers.players"

    private val logger = LogManager.getLogger()

    private val configPath = Path("./config/lazyyyyy.mixins.properties")

    private val features = mutableListOf<FeatureDefinition>()
    private val states = mutableMapOf<String, TriState>()
    private val defaults = mutableMapOf<String, Boolean>()
    private val conditions = mutableMapOf<String, FeatureEvaluator.DisableCondition>()

    private val header = arrayOf(
        "Lazyyyyy Mixin Configuration",
        "============================",
        "",
        "This file controls mixin features that enhance Minecraft performance and compatibility."
    )

    init {
        registerFeature("render.warium", true, "Filter Warium tracer candidates on Forge 1.20.1.")
        registerFeature("render.wariumce", true, "Optimize Warium CE tracer rendering on NeoForge 1.21.1.")
        registerFeature("render.kubejs", true, "Optimize KubeJS highlight rendering on NeoForge 1.21.1.")
        registerFeature("render.stellarview", true, "Cull off-screen Stellar View texture layers synchronously on NeoForge 1.21.1.")
        registerFeature("geckolib.animations", true, "Bake GeckoLib animations on demand (Forge 1.20.1).")
        registerFeature("entity_model_features.variables", true, "Reuse variable patterns in Entity Model Features.")
        registerFeature("entity_model_features.animation", true, "Skip absent animation tokens in Entity Model Features.")
        registerFeature("entity_model_features.arguments", true, "Scan nested function arguments directly in Entity Model Features.")
        registerFeature("entity_model_features.whitespace", true, "Remove ASCII animation whitespace without regex in Entity Model Features.")
        registerFeature("entity_model_features.root_binding", true, "Keep EMF model roots on the constructing thread before 26.1.")
        registerFeature(
            FEATURE_LAZY_ENTITY_RENDERERS,
            true,
            "Enable lazy entity renderer infrastructure."
        )
        registerFeature(
            FEATURE_LAZY_ENTITY_RENDERERS_ENTITIES,
            true,
            "Enable lazy on-demand loading for normal entity renderers."
        )
        registerFeature(
            "lazy_entity_renderers.async", true,
            "Experimental: construct lazy entity renderers asynchronously during world draws.",
            "Requires lazy entities. A renderer waiting for the client thread can block reload. Restart required."
        )
        registerFeature(
            FEATURE_LAZY_ENTITY_RENDERERS_BLOCK_ENTITIES,
            true,
            "Enable lazy on-demand loading for block entity renderers."
        )
        registerFeature(
            FEATURE_LAZY_ENTITY_RENDERERS_PLAYERS,
            true,
            "Enable lazy on-demand loading for player renderers where supported."
        )
    }

    /**
     * Register a feature definition.
     */
    fun registerFeature(definition: FeatureDefinition) {
        features.add(definition)
        defaults[definition.name()] = definition.defaultEnabled()
        states[definition.name()] = TriState.DEFAULT
    }

    /**
     * Register multiple feature definitions.
     */
    fun registerFeatures(vararg definitions: FeatureDefinition) {
        definitions.forEach { registerFeature(it) }
    }

    /**
     * Register a feature with name, default state, and description.
     */
    fun registerFeature(name: String, defaultEnabled: Boolean, vararg descriptions: String) {
        val definition = FeatureDefinition(name, defaultEnabled, descriptions)
        registerFeature(definition)
    }

    /**
     * Register feature default directly.
     */
    fun registerDefault(name: String, defaultEnabled: Boolean) {
        defaults[name] = defaultEnabled
    }

    /**
     * Load configuration from file and apply conflict detection.
     */
    fun load(): Map<String, Boolean> {
        try {
            val loadedStates = ConfigIO.load(this)
            states.clear()
            states.putAll(loadedStates)
            FeatureEvaluator.logDisabledFeatures(states, defaults, conditions)
        } catch (e: IOException) {
            logger.error("Failed to load config from {}", configPath, e)
        }

        // Build and cache config map
        config = states.mapValues { (name, state) ->
            FeatureEvaluator.isEnabled(name, states, defaults, conditions)
        }

        return config
    }

    /**
     * Check if a feature should be applied based on its name prefix.
     * Returns true if the feature is enabled, false otherwise.
     * Logs the disable reason if feature is disabled.
     */
    fun shouldApplyFeature(featureName: String): Boolean {
        if (config.isEmpty()) load()

        // Check the most specific feature first, then each enclosing package.
        var configKey = featureName
        while (configKey !in config) {
            val separator = configKey.lastIndexOf('.')
            if (separator < 0) return true
            configKey = configKey.substring(0, separator)
        }
        val enabled = config.getValue(configKey)
        if (!enabled) {
            // Check if there's a disable condition with reason
            val condition = conditions[configKey]
            if (condition != null && condition.condition.asBoolean) {
                logger.info("Disabled '$featureName': ${condition.reason}")
            } else {
                logger.info("Disabled '$featureName' due to config")
            }
            return false
        }

        return true
    }

    private var config: Map<String, Boolean> = emptyMap()

    override fun getDefinitions(): List<FeatureDefinition> = features

    override fun getStates(): Map<String, TriState> = states

    override fun getDefaults(): Map<String, Boolean> = defaults

    override fun getConditions(): Map<String, FeatureEvaluator.DisableCondition> = conditions

    override fun getFilePath(): Path = configPath

    override fun getFileHeader(): Array<String> = header
}
