import settingdust.lazyyyyy.bootstrap.util.MinecraftVersionNameProvider;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.RendererEventSet;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.EntityRendererMapFactory;
import settingdust.lazyyyyy.minecraft.lazy_entity_renderers.BlockEntityRendererMapFactory;
import settingdust.lazyyyyy.bootstrap.util.ServiceLoaderUtil;

public class RendererSpiTest implements MinecraftVersionNameProvider {
    public String currentVersionName() { return System.getProperty("test.version"); }

    public static void main(String[] args) throws Exception {
        var events = RendererEventSet.Companion.getEvents();
        for (var type : java.util.List.of(EntityRendererMapFactory.class, BlockEntityRendererMapFactory.class)) {
            var factory = ServiceLoaderUtil.findService(type);
            if (!factory.getClass().getSimpleName().equals(type.getSimpleName() + args[0])) {
                throw new AssertionError(factory.getClass());
            }
        }
        var provider = Class.forName("settingdust.lazyyyyy.minecraft.v" + args[0] + "_1.lazy_entity_renderers.RendererEvents");
        var companion = provider.getField("Companion").get(null);
        for (String category : new String[]{"ENTITY", "BLOCK_ENTITY", "PLAYER"}) {
            var getter = "get" + category + "_RENDERER_CREATED";
            var actual = companion.getClass().getMethod(getter).invoke(companion);
            if (actual != events.getClass().getMethod(getter).invoke(events)) throw new AssertionError(category);
        }
        System.out.println("PASS " + args[0]);
    }
}
