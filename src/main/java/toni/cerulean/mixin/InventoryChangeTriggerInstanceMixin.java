package toni.cerulean.mixin;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.cerulean.iface.IItemPredicateMixin;
import toni.cerulean.util.Config;
import toni.cerulean.util.LogHelper;

import java.util.List;

@Mixin(InventoryChangeTrigger.TriggerInstance.class)
abstract class InventoryChangeTriggerInstanceMixin {
    //? if >=1.21 {
    @Shadow @Final private List<ItemPredicate> items;
    //?} else {
    /*@Shadow @Final private ItemPredicate[] predicates;
    *///?}

    /**
     * A trigger with several predicates makes the game check every item in the player's inventory against them,
     * even when the stack that changed matches none of them: then the trigger cannot be newly fulfilled, and the
     * scan is skipped.
     * <br>
     * A trigger with one predicate is only checked against the changed stack: there the count is compared first,
     * before the heavier item and tag matching (see {@link IItemPredicateMixin#cerulean$fasterMatches}).
     */
    @Inject(method = "matches(Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;III)Z",
            at = @At("HEAD"), cancellable = true)
    private void cerulean$quickReject(Inventory inventory, ItemStack itemStack, int full, int empty, int occupied, CallbackInfoReturnable<Boolean> cir) {
        //? if >=1.21 {
        List<ItemPredicate> list = this.items;
        //?} else {
        /*List<ItemPredicate> list = java.util.Arrays.asList(this.predicates);
        *///?}
        Config config = Config.get();

        if (list.size() == 1) {
            if (config.CHECK_COUNT_BEFORE_ITEM_PREDICATE_MATCH && !itemStack.isEmpty()
                && !((IItemPredicateMixin) (Object) list.get(0)).cerulean$fasterMatches(itemStack)) {
                cir.setReturnValue(false);
            }
        } else if (list.size() > 1 && config.OPTIMIZE_MULTIPLE_PREDICATE_TRIGGER) {
            for (ItemPredicate predicate : list) {
                //? if >=1.21 {
                if (predicate.test(itemStack))
                    return;
                //?} else {
                /*if (predicate.matches(itemStack))
                    return;
                *///?}
            }

            LogHelper.debug("Trigger has multiple predicates, and none of them matches changed item. Skipping full inventory check");
            cir.setReturnValue(false);
        }
    }
}
