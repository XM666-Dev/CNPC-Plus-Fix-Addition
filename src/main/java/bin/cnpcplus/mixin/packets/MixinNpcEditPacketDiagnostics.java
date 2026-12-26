package bin.cnpcplus.mixin.packets;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.entity.NpcEditDebug;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.CustomItems;
import noppes.npcs.packets.PacketServerBasic;
import noppes.npcs.packets.server.SPacketRemoteMenuOpen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketServerBasic.class, remap = false)
public class MixinNpcEditPacketDiagnostics {
    @Inject(method = "lambda$handle$0", at = @At(value = "RETURN", ordinal = 0), require = 1)
    private static void cnpcplus$noTarget(PacketServerBasic packet, ServerPlayer player, CallbackInfo ci) {
        cnpcplus$trace(packet, player, "missing editing NPC");
    }

    @Inject(method = "lambda$handle$0", at = @At(value = "RETURN", ordinal = 1), require = 1)
    private static void cnpcplus$permissionDenied(PacketServerBasic packet, ServerPlayer player, CallbackInfo ci) {
        cnpcplus$trace(packet, player, "permission denied");
    }

    @Inject(method = "lambda$handle$0", at = @At(value = "RETURN", ordinal = 2), require = 1)
    private static void cnpcplus$wrongTool(PacketServerBasic packet, ServerPlayer player, CallbackInfo ci) {
        cnpcplus$trace(packet, player, "tool rejected");
    }

    @Inject(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Lnoppes/npcs/packets/PacketServerBasic;handle()V"), require = 1)
    private static void cnpcplus$dispatch(PacketServerBasic packet, ServerPlayer player, CallbackInfo ci) {
        cnpcplus$trace(packet, player, "dispatching");
    }

    @Inject(method = "lambda$handle$0", at = @At(value = "RETURN", ordinal = 3), require = 1)
    private static void cnpcplus$complete(PacketServerBasic packet, ServerPlayer player, CallbackInfo ci) {
        cnpcplus$trace(packet, player, "handler returned");
    }

    @Unique
    private static void cnpcplus$trace(PacketServerBasic packet, ServerPlayer player, String outcome) {
        if (!NpcEditDebug.ENABLED || (!packet.requiresNpc() && !(packet instanceof SPacketRemoteMenuOpen))) return;

        var npc = packet.npc;
        boolean holdingWand = player.getMainHandItem().is(CustomItems.wand);
        if (!holdingWand && (npc == null || npc.display.getVisible() != 1)) return;

        CnpcPlus.LOGGER.info("[NpcEdit] server packet={} outcome={} player={} playerDimension={} hand={} {}",
                packet.getClass().getSimpleName(), outcome, player.getGameProfile().getName(),
                player.level().dimension().location(), BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()),
                NpcEditDebug.describe(npc));
    }
}
