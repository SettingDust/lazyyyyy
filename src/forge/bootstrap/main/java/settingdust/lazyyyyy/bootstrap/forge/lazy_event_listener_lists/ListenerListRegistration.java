package settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists;

import settingdust.lazyyyyy.bootstrap.config.LazyyyyyEarlyConfig;
import settingdust.preloading_tricks.util.class_transform.ClassTransformBootstrap;

public final class ListenerListRegistration {
    private ListenerListRegistration() {}

    public static void register(LazyyyyyEarlyConfig config) {
        if (config.isFeatureEnabled(LazyyyyyEarlyConfig.LAZY_EVENT_LISTENER_LISTS)) {
            ClassTransformBootstrap.INSTANCE.addConfig(
                    "lazyyyyy.listener_lists.classtransform.json", ListenerListRegistration.class.getClassLoader());
        }
    }
}
