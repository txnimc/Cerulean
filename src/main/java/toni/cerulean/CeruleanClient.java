package toni.cerulean;

import toni.cerulean.platform.Platform;
import toni.cerulean.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link Cerulean#init}. Never runs on a dedicated server. */
public final class CeruleanClient {
    private CeruleanClient() {
    }

    public static void init() {
        // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). Registering is free; they only
        // run during a playtest. Add one for each feature you want checked from inside the game.
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        // thresholds: the item counts collected from the integrated server's advancements
        PlaytestChecks.register("thresholds", () -> {
            var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
            int[] thresholds = server.submit(() -> {
                toni.cerulean.impl.StackSizeThresholdManager.invalidate();
                toni.cerulean.impl.TriggerSkips.reset();
                return toni.cerulean.impl.StackSizeThresholdManager.thresholds(server);
            }).join();
            return PlaytestChecks.result(thresholds.length >= 1 && thresholds[0] == 1,
                java.util.Arrays.toString(thresholds) + " from " + server.getAdvancements().getAllAdvancements().size() + " advancements");
        });
        Cerulean.LOG.info("{} client ready", Cerulean.NAME);
    }
}
