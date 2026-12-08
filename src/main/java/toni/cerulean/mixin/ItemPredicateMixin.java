package toni.cerulean.mixin;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import toni.cerulean.iface.IItemPredicateMixin;
import toni.cerulean.iface.IItemStackMixin;
import toni.cerulean.util.LogHelper;

@Mixin(ItemPredicate.class)
public abstract class ItemPredicateMixin implements IItemPredicateMixin {
    @Final
    @Shadow
    private MinMaxBounds.Ints count;

    @Override
    public Integer cerulean$minCount() {
        //? if >=26.1 {
        return count.bounds().min().orElse(null);
        //?} else if >=1.21 {
        /*return count.min().orElse(null);
        *///?} else {
        /*return count.getMin();
        *///?}
    }

    @Unique
    private Integer cerulean$maxCount() {
        //? if >=26.1 {
        return count.bounds().max().orElse(null);
        //?} else if >=1.21 {
        /*return count.max().orElse(null);
        *///?} else {
        /*return count.getMax();
        *///?}
    }

    /**
     * Item matching, especially against tag, is very heavy. By comparing the stack count first,
     * we could avoid unneeded tag matching.
     * We also could use previous stack count to avoid even more unneeded matching.
     */
    @Override
    public boolean cerulean$fasterMatches(ItemStack itemStack) {
        Integer minThr = cerulean$minCount();
        Integer maxThr = cerulean$maxCount();
        int stackCount = itemStack.getCount();
        int prevStackCount = ((IItemStackMixin) (Object) itemStack).cerulean$getPreviousStackSize();

        LogHelper.debug(() -> "Checking stack %d for range [%d; %d]".formatted(stackCount, minThr, maxThr));

        if ((minThr == null ? prevStackCount == 0 : (prevStackCount < minThr && minThr <= stackCount))
            && (maxThr == null || stackCount <= maxThr)) {
            //? if >=1.21 {
            return ((ItemPredicate) (Object) this).test(itemStack);
            //?} else {
            /*return ((ItemPredicate) (Object) this).matches(itemStack);
            *///?}
        }
        return false;
    }
}
