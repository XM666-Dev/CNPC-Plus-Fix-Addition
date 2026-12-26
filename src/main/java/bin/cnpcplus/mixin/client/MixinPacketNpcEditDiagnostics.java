package bin.cnpcplus.mixin.client;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.entity.NpcEditDebug;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.packets.client.PacketNpcEdit;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketNpcEdit.class, remap = false)
public class MixinPacketNpcEditDiagnostics {
    @Shadow @Final private int id;

    @Inject(method = "handle", at = @At("TAIL"), require = 1)
    private void cnpcplus$traceSelection(CallbackInfo ci) {
        if (NpcEditDebug.ENABLED) {
            CnpcPlus.LOGGER.info("[NpcEdit] client selection requestedId={} resolved={}",
                    id, NpcEditDebug.describe(NoppesUtil.getLastNpc()));
        }
    }
}
