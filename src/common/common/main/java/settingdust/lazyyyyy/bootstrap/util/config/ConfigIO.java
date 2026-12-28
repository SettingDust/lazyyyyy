package settingdust.lazyyyyy.bootstrap.util.config;

import settingdust.lazyyyyy.bootstrap.api.config.FeatureConfig;
import settingdust.lazyyyyy.bootstrap.api.config.FeatureDefinition;
import settingdust.lazyyyyy.bootstrap.util.TriState;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Utility functions for loading and saving feature configurations.
 * Pure functions without state or dependencies.
 */
public final class ConfigIO {
    private ConfigIO() {
    }

    /**
     * Load feature states from properties file.
     * Returns default states if file doesn't exist.
     */
    public static Map<String, TriState> load(FeatureConfig config) throws IOException {
        Path path = config.getFilePath();

        if (!Files.exists(path)) {
            Map<String, TriState> defaults = createDefaultStates(config);
            for (var option : config.getStringListOptions().entrySet()) option.setValue(Set.of());
            save(config, defaults);
            return defaults;
        }

        return loadFromFile(path, config);
    }

    public static Properties readProperties(Path path) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            properties.load(reader);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid properties syntax in " + path, e);
        }
        return properties;
    }

    private static Map<String, TriState> loadFromFile(Path path, FeatureConfig config) throws IOException {
        Properties properties = readProperties(path);

        Map<String, TriState> states = new HashMap<>();
        for (var option : config.getStringListOptions().entrySet()) {
            String key = option.getKey();
            Set<String> names = new LinkedHashSet<>();
            for (String token : properties.getProperty(key, "").split(",")) {
                String name = token.strip();
                if (!name.isEmpty()) names.add(name);
            }
            option.setValue(Collections.unmodifiableSet(names));
            properties.remove(key);
        }
        for (String key : properties.stringPropertyNames()) {
            states.put(key, parseTriState(properties.getProperty(key)));
        }

        // Ensure all features exist
        for (FeatureDefinition def : config.getDefinitions()) {
            states.putIfAbsent(def.name(), TriState.DEFAULT);
        }

        return states;
    }

    /**
     * Save feature states to properties file with comments.
     */
    public static void save(FeatureConfig config, Map<String, TriState> states) throws IOException {
        replaceFile(config.getFilePath(), writer -> {
            writeHeader(writer, config);
            writeFeatures(writer, config, states);
            for (var option : config.getStringListOptions().entrySet()) {
                String value = String.join(",", option.getValue())
                        .replace("\\", "\\\\").replace("\r", "\\r").replace("\n", "\\n");
                writer.write("\n" + option.getKey() + "=" + value + "\n");
            }
        });
    }

    @FunctionalInterface
    public interface WriteAction {
        void write(BufferedWriter writer) throws IOException;
    }

    /** Close the completed file before replacing the original, including on Windows. */
    public static void replaceFile(Path path, WriteAction action) throws IOException {
        Path target = path.toAbsolutePath();
        Path directory = Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(directory, ".config-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
                action.write(writer);
            }
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void writeHeader(BufferedWriter writer, FeatureConfig config) throws IOException {
        for (String line : config.getFileHeader()) {
            writer.write("# " + line + "\n");
        }
        writer.write("#\n");
        writer.write("# Each feature can be set to: true, false, or default\n");
        writer.write("# - true: Force enable the feature\n");
        writer.write("# - false: Force disable the feature\n");
        writer.write("# - default: Use the default value (may be affected by conditions)\n");
        writer.write("#\n\n");
    }

    private static void writeFeatures(BufferedWriter writer, FeatureConfig config, Map<String, TriState> states) throws
            IOException {
        boolean first = true;
        for (FeatureDefinition def : config.getDefinitions()) {
            if (!first) writer.write("\n");
            first = false;

            // Write descriptions
            for (String desc : def.descriptions()) {
                writer.write("# " + desc + "\n");
            }

            // Always show what DEFAULT means for this feature
            String defaultInfo = getDefaultStateInfo(def.name(), config);
            writer.write("# " + defaultInfo + "\n");

            String value = triStateToString(states.getOrDefault(def.name(), TriState.DEFAULT));
            writer.write(def.name() + "=" + value + "\n");
        }
    }

    private static String getDefaultStateInfo(String featureName, FeatureConfig config) {
        boolean defaultEnabled = config.getDefaults().getOrDefault(featureName, false);
        var condition = config.getConditions().get(featureName);

        if (!defaultEnabled) {
            return "DEFAULT - disabled by default";
        }

        if (condition != null && condition.condition().getAsBoolean()) {
            return "DEFAULT - disabled by " + condition.reason();
        }

        return "DEFAULT - enabled";
    }

    private static Map<String, TriState> createDefaultStates(FeatureConfig config) {
        Map<String, TriState> states = new HashMap<>();
        for (FeatureDefinition def : config.getDefinitions()) {
            states.put(def.name(), TriState.DEFAULT);
        }
        return states;
    }

    private static TriState parseTriState(String value) {
        if (value == null) return TriState.DEFAULT;
        return switch (value.toLowerCase()) {
            case "true" -> TriState.TRUE;
            case "false" -> TriState.FALSE;
            default -> TriState.DEFAULT;
        };
    }

    private static String triStateToString(TriState state) {
        return switch (state) {
            case TRUE -> "true";
            case FALSE -> "false";
            case DEFAULT -> "default";
        };
    }
}
