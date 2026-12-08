package toni.cerulean.util;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Leaves out the mixins of the optimizations that are switched off in the config file. (ItemStackMixin and
 * ItemPredicateMixin only add what the others read, and are always applied.)
 */
public class MixinPlugin implements IMixinConfigPlugin {
    private Map<String, Boolean> conditions = Map.of();

    @Override
    public void onLoad(String mixinPackage) {
        Config config = Config.get();
        conditions = Map.of(
            mixinPackage + ".AbstractContainerMenuMixin", config.INITIALIZE_INVENTORY_LAST_SLOTS,
            mixinPackage + ".InventoryChangeTriggerInstanceMixin", config.OPTIMIZE_MULTIPLE_PREDICATE_TRIGGER
                || config.CHECK_COUNT_BEFORE_ITEM_PREDICATE_MATCH,
            mixinPackage + ".InventoryChangeTriggerMixin", config.ENABLE_SKIP_TICKS
                || config.IGNORE_TRIGGERS_FOR_EMPTIED_STACKS
                || config.IGNORE_TRIGGERS_FOR_DECREASED_STACKS
                || config.OPTIMIZE_TRIGGERS_FOR_INCREASED_STACKS
        );
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean status = conditions.getOrDefault(mixinClassName, true);
        LogHelper.debug(() -> "Apply mixin %s: %s".formatted(mixinClassName, status));
        return status;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
