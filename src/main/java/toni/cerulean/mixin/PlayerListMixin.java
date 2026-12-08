package toni.cerulean.mixin;

import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.cerulean.impl.StackSizeThresholdManager;

/** After a data pack reload the advancements may ask for other item counts. */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {
    @Inject(method = "reloadResources", at = @At("HEAD"))
    private void cerulean$reloaded(CallbackInfo ci) {
        StackSizeThresholdManager.invalidate();
    }
}
