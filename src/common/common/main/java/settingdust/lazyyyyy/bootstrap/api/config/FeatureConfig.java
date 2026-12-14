package settingdust.lazyyyyy.bootstrap.api.config;

import settingdust.lazyyyyy.bootstrap.util.TriState;
import settingdust.lazyyyyy.bootstrap.util.config.FeatureEvaluator;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Interface for feature configuration.
 * Provides access to feature definitions, states, and file information.
 */
public interface FeatureConfig {
    /**
     * Get all feature definitions.
     */
    List<FeatureDefinition> getDefinitions();

    /**
     * Get current feature states.
     */
    Map<String, TriState> getStates();

    /** Named comma-separated options, all empty by default. ConfigIO replaces their sets on load. */
    default Map<String, Set<String>> getStringListOptions() {
        return Map.of();
    }

    /**
     * Get default enabled states.
     */
    Map<String, Boolean> getDefaults();

    /**
     * Get disable conditions.
     */
    Map<String, FeatureEvaluator.DisableCondition> getConditions();

    /**
     * Get configuration file path.
     */
    Path getFilePath();

    /**
     * Get file header description lines.
     */
    String[] getFileHeader();

    /**
     * Register a disable condition for a feature.
     *
     * @param featureName the feature name
     * @param condition   condition that disables the feature (returns true when should be disabled)
     * @param reason      reason identifier for logging
     */
    default void registerDisableCondition(String featureName, BooleanSupplier condition, String reason) {
        getConditions().put(featureName, new FeatureEvaluator.DisableCondition(condition, reason));
    }

    /**
     * Check if a feature is enabled.
     *
     * @param featureName the feature name
     * @return true if enabled, false otherwise
     */
    default boolean isFeatureEnabled(String featureName) {
        return FeatureEvaluator.isEnabled(featureName, getStates(), getDefaults(), getConditions());
    }
}
