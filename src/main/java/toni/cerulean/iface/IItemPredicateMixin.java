package toni.cerulean.iface;

import net.minecraft.world.item.ItemStack;

/**
 * What Cerulean adds to an item predicate.
 */
public interface IItemPredicateMixin {
    /**
     * The match check, with the count compared first.
     * @param itemStack stack to check
     * @return match result
     */
    boolean cerulean$fasterMatches(ItemStack itemStack);

    /** The smallest stack size the predicate asks for, or null when it asks for none. */
    Integer cerulean$minCount();
}
