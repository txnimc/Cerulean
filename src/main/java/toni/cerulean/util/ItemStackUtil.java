package toni.cerulean.util;

import net.minecraft.world.item.ItemStack;
import toni.cerulean.iface.IItemStackMixin;

public class ItemStackUtil {
    /**
     * When a slot's content changes: if the old and the new stack hold the same item, the new stack remembers the
     * old stack's size, so that the trigger can tell a stack that shrank or grew from a new one.
     *
     * @param oldStack previous ItemStack
     * @param newStack new ItemStack
     */
    public static void processItemStackInTriggerSlotListeners(ItemStack oldStack, ItemStack newStack) {
        LogHelper.debug(() -> "Stack changed from %s to %s".formatted(oldStack, newStack));
        if (ItemStack.isSameItem(newStack, oldStack)) {
            ((IItemStackMixin) (Object) newStack).cerulean$setPreviousStackSize(oldStack.getCount());
        }
    }
}
