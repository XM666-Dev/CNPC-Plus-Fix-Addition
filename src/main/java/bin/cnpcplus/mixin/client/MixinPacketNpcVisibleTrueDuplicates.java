package bin.cnpcplus.mixin.client;

import bin.cnpcplus.CnpcPlus;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.client.PacketNpcVisibleTrue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Deduplicate CNPC visibility spawns without changing vanilla entity insertion. */
@Mixin(value = PacketNpcVisibleTrue.class, remap = false)
public class MixinPacketNpcVisibleTrueDuplicates {
    @Shadow @Final private ClientboundAddEntityPacket pkt;
    @Shadow @Final private int id;

    @Inject(method = "handle()V", at = @At("HEAD"), cancellable = true, require = 1)
    private void cnpcplus$deduplicateNpc(CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            ci.cancel();
            return;
        }
        // The upstream handler also checks ID. Check the packet identity before UUID cleanup.
        if (id != pkt.getId() || level.getEntity(id) != null) {
            ci.cancel();
            return;
        }
        Entity byUuid = ((ClientLevelNpcAccess) level).cnpcplus$entityStorage()
                .getEntityGetter().get(pkt.getUUID());
        if (byUuid instanceof EntityNPCInterface) {
            CnpcPlus.LOGGER.warn("[NPC visibility] Replacing UUID collision: uuid={} oldId={} newId={} pos={}",
                    pkt.getUUID(), byUuid.getId(), id, byUuid.position());
            level.removeEntity(byUuid.getId(), Entity.RemovalReason.DISCARDED);
        } else if (byUuid != null) {
            // Never replace a different kind of entity on behalf of a visibility packet.
            ci.cancel();
        }
    }
}
