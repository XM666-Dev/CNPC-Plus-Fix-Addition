package bin.cnpcplus.mixin.entity;

import bin.cnpcplus.entity.NpcVisibility;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinNpcVisibilityTracking {
    @Inject(method = "setVisible", at = @At("HEAD"), cancellable = true, require = 1)
    private void cnpcplus$requireTracking(ServerPlayer player, CallbackInfo ci) {
        var npc = (EntityNPCInterface) (Object) this;
        if (!NpcVisibility.isWatching(npc, player)) {
            return;
        }

        if (npc.tracking.contains(player.getId())) {
            // CNPC sends a full snapshot even for an unchanged visibility check. The editor shares
            // its display data with the client entity, so that snapshot can overwrite pending edits.
            ci.cancel();
        }
    }
}
