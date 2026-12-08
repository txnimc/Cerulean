package toni.cerulean.impl;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import toni.cerulean.iface.IItemPredicateMixin;
import toni.cerulean.iface.IItemStackMixin;
import toni.cerulean.util.LogHelper;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * The item counts that the loaded advancements ask for. For example, with advancements for obtaining any amount of
 * stone, 5 emeralds and 64 sticks, the thresholds are [1, 5, 64]: there is no need to check advancements when a
 * stack of dirt grows from 52 to 53, as no advancement asks for 53 of anything.
 *
 * Collected from the server's advancements the first time they are needed, and again after a data pack reload.
 */
public class StackSizeThresholdManager {
    private static MinecraftServer collectedFor;
    private static int[] stackSizeThresholds = {1};

    /** The advancements were (re)loaded: collect again at the next use. */
    public static void invalidate() {
        collectedFor = null;
    }

    public static int[] thresholds(MinecraftServer server) {
        if (server != null && server != collectedFor) {
            stackSizeThresholds = collect(server);
            collectedFor = server;
            LogHelper.debug(() -> "InventoryChangeTrigger stack size thresholds: %s".formatted(Arrays.toString(stackSizeThresholds)));
        }
        return stackSizeThresholds;
    }

    private static int[] collect(MinecraftServer server) {
        SortedSet<Integer> thresholds = new TreeSet<>();
        thresholds.add(1);

        for (var holder : server.getAdvancements().getAllAdvancements()) {
            //? if >=1.21 {
            for (var criterion : holder.value().criteria().values()) {
                if (criterion.triggerInstance() instanceof InventoryChangeTrigger.TriggerInstance instance) {
                    for (ItemPredicate predicate : instance.items())
                        add(thresholds, predicate);
                }
            }
            //?} else {
            /*for (var criterion : holder.getCriteria().values()) {
                if (criterion.getTrigger() instanceof InventoryChangeTrigger.TriggerInstance instance) {
                    for (ItemPredicate predicate : ((toni.cerulean.mixin.TriggerInstanceAccessor) instance).cerulean$predicates())
                        add(thresholds, predicate);
                }
            }
            *///?}
        }

        return thresholds.stream().mapToInt(Integer::intValue).toArray();
    }

    private static void add(SortedSet<Integer> thresholds, ItemPredicate predicate) {
        Integer min = ((IItemPredicateMixin) (Object) predicate).cerulean$minCount();
        if (min != null && min > 1)
            thresholds.add(min);
    }

    public static boolean doesStackPassThreshold(MinecraftServer server, ItemStack stack) {
        int prevValue = ((IItemStackMixin) (Object) stack).cerulean$getPreviousStackSize();
        int newValue = stack.getCount();

        // a shrinking stack is already handled in InventoryChangeTriggerMixin
        for (int thr : thresholds(server)) {
            if (prevValue < thr && newValue >= thr) {
                return true;
            }
        }

        return false;
    }
}
