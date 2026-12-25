import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

public class JointProbe extends ClassLoader {
    public static void main(String[] args) throws Exception {
        MixinBootstrap.init();
        var phase = MixinEnvironment.class.getDeclaredMethod("gotoPhase", MixinEnvironment.Phase.class);
        phase.setAccessible(true);
        phase.invoke(null, MixinEnvironment.Phase.DEFAULT);
        var ctor = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer").getDeclaredConstructor();
        ctor.setAccessible(true);
        var transformer = (IMixinTransformer) ctor.newInstance();
        if (args[0].equals("missing")) Mixins.addConfiguration("optional.json");
        Mixins.addConfiguration("joint.json");

        try (var stream = JointProbe.class.getResourceAsStream("/fixture/Target.class")) {
            var bytes = transformer.transformClassBytes("fixture.Target", "fixture.Target", stream.readAllBytes());
            new JointProbe().verify(bytes);
        }
    }

    private void verify(byte[] bytes) throws Exception {
        var target = defineClass("fixture.Target", bytes, 0, bytes.length);
        var instance = target.getConstructor().newInstance();
        int count = target.getField("count").getInt(instance);
        if (count != 2) throw new AssertionError("Expected one callback, count=" + count);
        System.out.println("callback executed once");
    }
}
