package bin.cnpcplus.mixin.client;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.entity.NpcEditDebug;
import net.minecraft.client.Minecraft;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.packets.client.PacketGuiOpen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketGuiOpen.class, remap = false)
public class MixinPacketGuiOpenDiagnostics {
    @Shadow @Final private EnumGuiType gui;

    @Inject(method = "handle", at = @At("TAIL"), require = 1)
    private void cnpcplus$traceOpen(CallbackInfo ci) {
        if (!NpcEditDebug.ENABLED || gui != EnumGuiType.MainMenuDisplay) return;

        var screen = Minecraft.getInstance().screen;
        CnpcPlus.LOGGER.info("[NpcEdit] client editor screen={} selection={}",
                screen == null ? "none" : screen.getClass().getSimpleName(),
                NpcEditDebug.describe(NoppesUtil.getLastNpc()));
    }
}
