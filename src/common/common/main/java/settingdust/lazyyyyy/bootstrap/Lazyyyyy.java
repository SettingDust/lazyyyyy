package settingdust.lazyyyyy.bootstrap;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import settingdust.lazyyyyy.bootstrap.util.CommonIdentifier;

public final class Lazyyyyy {
    public static final String ID = "lazyyyyy";
    public static final Logger LOGGER = LogManager.getLogger();

    private Lazyyyyy() {
    }

    @NotNull
    public static CommonIdentifier id(String path) {
        return CommonIdentifier.of(ID, path);
    }
}
