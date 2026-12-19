package bin.cnpcplus.mixin.entity;

import bin.cnpcplus.CnpcPlus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies to periodic controller checks as well as scripted display changes.
 */
@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinNpcVisibilityTracking {
    @Inject(method = "setVisible(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void cnpcplus$requireTracking(ServerPlayer player, CallbackInfo ci) {
        var npc = (EntityNPCInterface) (Object) this;
        if (!(npc.level() instanceof ServerLevel level) || npc.isRemoved()
                || player.level() != level || level.getEntity(npc.getId()) != npc
                || !level.getChunkSource().chunkMap.getPlayersWatching(npc).contains(player)) {
            // This collection describes visibility, not vanilla tracking. Do not leave stale entries.
            npc.tracking.remove(player.getId());
            CnpcPlus.LOGGER.info("remove tracking: {}", npc.getId());
            ci.cancel();
        }
    }
}
