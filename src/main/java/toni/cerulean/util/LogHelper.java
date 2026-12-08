package toni.cerulean.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public class LogHelper {
    private static final Logger LOG = LoggerFactory.getLogger("Cerulean");

    public static void debug(String msg) {
        if (Config.get().DEBUG_MODE)
            LOG.info(msg);
    }

    public static void debug(Supplier<String> msg) {
        if (Config.get().DEBUG_MODE)
            LOG.info(msg.get());
    }
}
