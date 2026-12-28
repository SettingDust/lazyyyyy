import org.junit.Test;
import renderer.policy.RendererTablePolicyTest;
import renderer.traversal.RendererTraversalTest;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersionTest;
import settingdust.lazyyyyy.minecraft.config.FeatureConfigEditsTestKt;

/** Run standalone checks in one JVM with individual results in Gradle reports. */
public class RegressionTest {
    private static final String[] NO_ARGS = {};

    @Test public void resources() throws Exception { VerifyLazyResourceMap.main(NO_ARGS); }
    @Test public void versions() { MinecraftVersionTest.main(NO_ARGS); }
    @Test public void config() { FeatureConfigEditsTestKt.main(); }
    @Test public void async() { RendererAsyncTestKt.main(); }
    @Test public void cycles() { RendererCycleTest.main(NO_ARGS); }
    @Test public void players() { BatchRendererMapTest.main(NO_ARGS); }
    @Test public void events() { RendererEventsTestKt.main(); }
    @Test public void traversal() { RendererTraversalTest.main(NO_ARGS); }
    @Test public void policy() { RendererTablePolicyTest.main(NO_ARGS); }
}
