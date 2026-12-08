package toni.cerulean.mixin;

import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.cerulean.iface.IItemStackMixin;
import toni.cerulean.impl.StackSizeThresholdManager;
import toni.cerulean.impl.TriggerSkips;
import toni.cerulean.util.Config;
import toni.cerulean.util.LogHelper;


@Mixin(InventoryChangeTrigger.class)
abstract class InventoryChangeTriggerMixin {

    /**
     * This injection cancels triggering advancement scan for changed slot
     * if this trigger was caused by emptying or decreasing the stack size,
     * or if stack size increased but hasn't crossed any threshold
     * (see {@link StackSizeThresholdManager})
     */
    @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "HEAD"), cancellable = true)
    private void cerulean$trigger(ServerPlayer serverPlayer, Inventory inventory, ItemStack itemStack, CallbackInfo ci) {
        Config config = Config.get();
        if (config.ENABLE_SKIP_TICKS) {
            var skipTickMap = TriggerSkips.of(serverPlayer.getUUID());
            var itemName = itemStack.getItem().toString();
            var skipTicks = skipTickMap.getOrDefault(itemName, 5);
            if (skipTicks < 4) {
                skipTicks++;
                skipTickMap.put(itemName, skipTicks);
                ci.cancel();
                return;
            }

            skipTickMap.put(itemName, 0);
        }

        if ((itemStack.isEmpty() && config.IGNORE_TRIGGERS_FOR_EMPTIED_STACKS)
            || (config.IGNORE_TRIGGERS_FOR_DECREASED_STACKS
                && itemStack.getCount() < ((IItemStackMixin) (Object) itemStack).cerulean$getPreviousStackSize())
            || (config.OPTIMIZE_TRIGGERS_FOR_INCREASED_STACKS
                && !StackSizeThresholdManager.doesStackPassThreshold(serverPlayer.level().getServer(), itemStack))) {
            ci.cancel();
            LogHelper.debug(() -> "InventoryChangeTrigger cancelled for %s".formatted(itemStack));
        } else {
            LogHelper.debug(() -> "InventoryChangeTrigger passed for %s".formatted(itemStack));
        }
    }
}
