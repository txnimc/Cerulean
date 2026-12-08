package toni.cerulean.playtest;

import toni.cerulean.*;
import toni.cerulean.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Cerulean's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // thresholds: the item counts collected from the integrated server's advancements
        ol1v3.comparator.api.Checks.register("thresholds", () -> {
            var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
            int[] thresholds = server.submit(() -> {
                toni.cerulean.impl.StackSizeThresholdManager.invalidate();
                toni.cerulean.impl.TriggerSkips.reset();
                return toni.cerulean.impl.StackSizeThresholdManager.thresholds(server);
            }).join();
            return ol1v3.comparator.api.Checks.result(thresholds.length >= 1 && thresholds[0] == 1,
                java.util.Arrays.toString(thresholds) + " from " + server.getAdvancements().getAllAdvancements().size() + " advancements");
        });
    }
}
