package bin.cnpcplus.mixin.entity;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.entity.NpcEditDebug;
import bin.cnpcplus.entity.NpcVisibility;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.CustomItems;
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
            boolean cleared = npc.tracking.remove(player.getId());
            if (NpcEditDebug.ENABLED && (cleared || (npc.level() == player.level()
                    && player.getMainHandItem().is(CustomItems.wand) && player.distanceToSqr(npc) <= 256))) {
                CnpcPlus.LOGGER.info("[NpcEdit] server reveal skipped player={} clearedVisibilityEntry={} {}",
                        player.getGameProfile().getName(), cleared, NpcEditDebug.describe(npc));
            }
            ci.cancel();
            return;
        }

        if (npc.tracking.contains(player.getId())) {
            // CNPC sends a full snapshot even for an unchanged visibility check. The editor shares
            // its display data with the client entity, so that snapshot can overwrite pending edits.
            ci.cancel();
        }
    }

    @Inject(method = "setVisible", at = @At("TAIL"), require = 1)
    private void cnpcplus$traceReveal(ServerPlayer player, CallbackInfo ci) {
        if (NpcEditDebug.ENABLED) {
            CnpcPlus.LOGGER.info("[NpcEdit] server reveal and sync player={} {}",
                    player.getGameProfile().getName(), NpcEditDebug.describe((EntityNPCInterface) (Object) this));
        }
    }

    @Inject(method = "setInvisible", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnoppes/npcs/packets/Packets;send(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),
            require = 1)
    private void cnpcplus$traceHide(ServerPlayer player, CallbackInfo ci) {
        if (NpcEditDebug.ENABLED) {
            CnpcPlus.LOGGER.info("[NpcEdit] server hide player={} {}", player.getGameProfile().getName(),
                    NpcEditDebug.describe((EntityNPCInterface) (Object) this));
        }
    }
}
