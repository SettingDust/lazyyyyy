import com.google.gson.*;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import settingdust.lazyyyyy.minecraft.entity_model_features.EntityModelFeatures;

class EntityModelFeaturesCpu {
    static final Pattern SPACE = Pattern.compile("\\s");
    static final com.sun.management.ThreadMXBean CPU =
            (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    static volatile Object sink;

    static void collect(JsonElement node, List<String> texts, List<String> args) {
        if (node.isJsonArray()) {
            for (var value : node.getAsJsonArray()) collect(value, texts, args);
        } else if (node.isJsonObject()) {
            for (var entry : node.getAsJsonObject().entrySet()) {
                var value = entry.getValue();
                if (!entry.getKey().equals("animations") || !value.isJsonArray()) {
                    collect(value, texts, args);
                    continue;
                }
                for (var animation : value.getAsJsonArray()) {
                    for (var pair : animation.getAsJsonObject().entrySet()) {
                        if (!pair.getValue().isJsonPrimitive()) continue;
                        texts.add(pair.getKey());
                        String raw = pair.getValue().getAsString();
                        texts.add(raw);
                        String expression = SPACE.matcher(raw.trim()).replaceAll("");
                        var starts = new ArrayDeque<Integer>();
                        for (int i = 0; i < expression.length(); i++) {
                            char c = expression.charAt(i);
                            if (c == '\\') i++;
                            else if (c == '(') starts.push(i);
                            else if (c == ')' && !starts.isEmpty()) {
                                int start = starts.pop();
                                if (start > 0 && Character.isJavaIdentifierPart(expression.charAt(start - 1)))
                                    args.add(expression.substring(start + 1, i));
                            }
                        }
                    }
                }
            }
        }
    }

    // 3.3.16 uses a boxed stream iterator, unlike the correctness oracle.
    static List<String> original(String input) {
        var result = new ArrayList<String>();
        var buffer = new StringBuilder();
        int depth = 0;
        boolean escaped = false;
        var chars = input.chars().mapToObj(n -> (char)n).iterator();
        while (chars.hasNext()) {
            char c = chars.next();
            if (escaped) {
                buffer.append(c);
                escaped = false;
                continue;
            }
            if (c == '(') depth++;
            if (c == ')') depth--;
            if (c == ',' && depth == 0) {
                result.add(buffer.toString().trim());
                buffer.setLength(0);
            } else {
                buffer.append(c);
                escaped = c == '\\';
            }
        }
        if (!buffer.isEmpty()) result.add(buffer.toString().trim());
        return result;
    }

    static Object apply(int mode, String s) {
        return switch (mode) {
            case 0 -> original(s);
            case 1 -> EntityModelFeatures.arguments(s);
            case 2 -> SPACE.matcher(s.trim()).replaceAll("");
            // Production wraps replaceAll after matcher creation.
            case 3 -> scan(SPACE.matcher(s.trim()), s);
            default -> throw new AssertionError();
        };
    }

    static String scan(java.util.regex.Matcher ignored, String s) {
        return EntityModelFeatures.removeWhitespace(s.trim());
    }

    static void measure(int mode, String[] inputs, int millis, int round) {
        Object[] results = new Object[inputs.length];
        long before = CPU.getCurrentThreadAllocatedBytes();
        long start = CPU.getCurrentThreadCpuTime();
        long end = System.nanoTime() + millis * 1_000_000L;
        long count = 0;
        do {
            for (int i = 0; i < inputs.length; i++) results[i] = apply(mode, inputs[i]);
            sink = results;
            count += inputs.length;
        } while (System.nanoTime() < end);
        long nanos = CPU.getCurrentThreadCpuTime() - start;
        long bytes = CPU.getCurrentThreadAllocatedBytes() - before;
        if (nanos <= 0 || bytes <= 0) throw new IllegalStateException("Missing thread counters");
        if (round >= 0) System.out.printf(Locale.ROOT, "%d,%d,%.3f,%.2f%n", round, mode, (double)nanos/count, (double)bytes/count);
    }

    public static void main(String[] argv) throws Exception {
        var text = new ArrayList<String>();
        var args = new ArrayList<String>();
        try (var zip = new ZipFile(argv[0])) {
            for (var file : Collections.list(zip.entries())) {
                if (!file.getName().endsWith(".jem") && !file.getName().endsWith(".jpm")) continue;
                try (var reader = new InputStreamReader(zip.getInputStream(file), StandardCharsets.UTF_8)) {
                    collect(JsonParser.parseReader(reader), text, args);
                }
            }
        }
        System.out.printf("arguments=%d whitespace=%d%n", args.size(), text.size());
        int offset = Integer.parseInt(argv[1]);
        for (int k = 0; k < 2; k++) {
            int base = 2 * ((offset + k) % 2);
            String[] data = (base == 0 ? args : text).toArray(String[]::new);
            if (data.length == 0) throw new AssertionError();
            for (String s : data) if (!apply(base, s).equals(apply(base+1, s))) throw new AssertionError(s);
            for (int round = -4; round < 6; round++) {
                int first = (offset + round) & 1;
                measure(base + first, data, 300, round);
                measure(base + 1 - first, data, 300, round);
            }
        }
    }
}
