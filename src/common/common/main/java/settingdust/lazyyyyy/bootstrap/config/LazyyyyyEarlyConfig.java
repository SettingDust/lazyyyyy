package settingdust.lazyyyyy.bootstrap.config;

import com.google.common.base.Suppliers;
import settingdust.lazyyyyy.bootstrap.Lazyyyyy;
import settingdust.lazyyyyy.bootstrap.api.config.FeatureConfig;
import settingdust.lazyyyyy.bootstrap.api.config.FeatureDefinition;
import settingdust.lazyyyyy.bootstrap.util.LoaderAdapter;
import settingdust.lazyyyyy.bootstrap.util.TriState;
import settingdust.lazyyyyy.bootstrap.util.config.ConfigIO;
import settingdust.lazyyyyy.bootstrap.util.config.FeatureEvaluator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Early configuration for lazyyyyy features.
 * Singleton pattern with static feature definitions and instance state.
 */
public class LazyyyyyEarlyConfig implements FeatureConfig {
    private static final Path CONFIG_PATH = LoaderAdapter.getInstance()
            .getConfigDirectory()
            .resolve("lazyyyyy/early.properties");

    // Feature names
    public static final String FASTER_MIXIN = "faster_mixin";
    public static final String FASTER_MIXIN_REFMAP_GLOBAL_SEARCH = "faster_mixin.refmap_global_search";
    public static final String FASTER_MIXIN_REFMAP_GLOBAL_SEARCH_ALLOWLIST = "faster_mixin.refmap_global_search_allowlist";
    public static final String FASTER_MODULE_RESOLVER = "faster_module_resolver";
    public static final String LAZY_EVENT_LISTENER_LISTS = "lazy_event_listener_lists";

    // Static feature definitions
    private static final List<FeatureDefinition> FEATURES = List.of(
            FeatureDefinition.enabled(
                    LAZY_EVENT_LISTENER_LISTS,
                    "Allocate Forge event listener lists lazily and grow their arrays on demand"),
            FeatureDefinition.enabled(
                    FASTER_MIXIN,
                    "Optimizes mixin configuration loading for faster startup"),
            FeatureDefinition.disabled(
                    FASTER_MIXIN_REFMAP_GLOBAL_SEARCH,
                    "Search other JARs if the declaring mod does not contain its refmap. Leave disabled unless a mod uses a refmap shipped in another JAR (uncommon): every local miss then triggers a slower global lookup."),
            FeatureDefinition.enabled(
                    FASTER_MODULE_RESOLVER,
                    "Accelerates Java module resolution on Java 17 and 21")
    );

    private static final String[] HEADER = new String[]{
            "Lazyyyyy Early Configuration",
            "============================",
            "",
            "This file controls early-stage features that load before Minecraft.",
            "faster_mixin.refmap_global_search_allowlist: comma-separated exact Mixin configuration names; empty by default.",
            "The allowlist only applies when faster_mixin.refmap_global_search is false. When true, all configurations may search globally."
    };

    private static final Supplier<LazyyyyyEarlyConfig> INSTANCE = Suppliers.memoize(LazyyyyyEarlyConfig::new);

    // Instance state
    private final Map<String, TriState> states = new HashMap<>();
    private final Map<String, Set<String>> stringListOptions = new HashMap<>();
    private final Map<String, Boolean> defaults;
    private final Map<String, FeatureEvaluator.DisableCondition> conditions = new HashMap<>();

    private LazyyyyyEarlyConfig() {
        stringListOptions.put(FASTER_MIXIN_REFMAP_GLOBAL_SEARCH_ALLOWLIST, Set.of());
        this.defaults = FeatureEvaluator.buildDefaults(FEATURES);
        // Initialize with default states
        for (FeatureDefinition def : FEATURES) {
            states.put(def.name(), TriState.DEFAULT);
        }
    }

    public static LazyyyyyEarlyConfig instance() {
        return INSTANCE.get();
    }

    /**
     * Load configuration states from file.
     * Must be called explicitly to load user configuration.
     */
    public void load() {
        try {
            Map<String, TriState> loadedStates = ConfigIO.load(this);
            states.clear();
            states.putAll(loadedStates);
            FeatureEvaluator.logDisabledFeatures(states, defaults, conditions);
        } catch (IOException e) {
            Lazyyyyy.LOGGER.error("Failed to load config from {}", CONFIG_PATH, e);
        }
    }

    public Set<String> getRefmapGlobalSearchAllowlist() {
        return stringListOptions.get(FASTER_MIXIN_REFMAP_GLOBAL_SEARCH_ALLOWLIST);
    }

    @Override
    public Map<String, Set<String>> getStringListOptions() {
        return stringListOptions;
    }


    @Override
    public List<FeatureDefinition> getDefinitions() {
        return FEATURES;
    }

    @Override
    public Map<String, TriState> getStates() {
        return states;
    }

    @Override
    public Map<String, Boolean> getDefaults() {
        return defaults;
    }

    @Override
    public Map<String, FeatureEvaluator.DisableCondition> getConditions() {
        return conditions;
    }

    @Override
    public Path getFilePath() {
        return CONFIG_PATH;
    }

    @Override
    public String[] getFileHeader() {
        return HEADER;
    }
}
