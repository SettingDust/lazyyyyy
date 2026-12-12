import settingdust.lazyyyyy.minecraft.entity_model_features.EntityModelFeatures;
import java.util.*;
import java.util.regex.Pattern;

class EntityModelFeaturesCheck {
    // Reference control flow from MathMethod.getArgsList in 3.3.16.
    static List<String> reference(String input) {
        var result = new ArrayList<String>();
        var buffer = new StringBuilder();
        int depth = 0;
        boolean escaped = false;
        for (char c : input.toCharArray()) {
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

    public static void main(String[] args) {
        var spaces = Pattern.compile("\\s");
        var self = Pattern.compile("(?<=\\W|^)this(?=\\W)");
        var part = Pattern.compile("(?<=\\W|^)part(?=\\W)");
        var random = new Random(3316);
        String[] tokens = {"", "this", "part", "_", ".", "tx", "var", "varb", "visible_boxes", "THIS", " ", "\n", "\u00e9", "(", ")", ",", "\\", "\t", "\u2003"};
        for (int i = 0; i < 100000; i++) {
            var b = new StringBuilder();
            if (i < 65536) b.append("a").append((char)i).append("b");
            else for (int j = random.nextInt(40); j > 0; j--) b.append(tokens[random.nextInt(tokens.length)]);
            String text = b.toString();
            if (!reference(text).equals(EntityModelFeatures.arguments(text))) throw new AssertionError(text);
            String clean = EntityModelFeatures.removeWhitespace(text.trim());
            if (!clean.equals(spaces.matcher(text.trim()).replaceAll(""))) throw new AssertionError(text);
            for (String regex : new String[]{"(var|varb)\\.\\w+", "[a-zA-Z0-9_]+\\.([trs][xyz]$|visible$|visible_boxes$)"}) {
                var pattern = regex.startsWith("(var") ? EntityModelFeatures.MODEL : EntityModelFeatures.PART;
                if (text.matches(regex) != pattern.matcher(text).matches()) throw new AssertionError(text);
            }
            String expected = part.matcher(self.matcher(text).replaceAll("part")).replaceAll("head");
            String first = text.contains("this") ? self.matcher(text).replaceAll("part") : text;
            String actual = first.contains("part") ? part.matcher(first).replaceAll("head") : first;
            if (!actual.equals(expected)) throw new AssertionError(text);
        }
        System.out.println("100000 cases passed");
    }
}
