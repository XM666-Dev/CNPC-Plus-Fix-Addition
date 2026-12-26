package bin.cnpcplus.mixin.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.server.SPacketGuiOpen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketGuiOpen.class, remap = false)
public class MixinSPacketGuiOpenInvisibleNpc {
    @Inject(method = "sendOpenGui", at = @At(value = "INVOKE",
            target = "Lnoppes/npcs/NoppesUtilServer;setEditingNpc(Lnet/minecraft/world/entity/player/Player;Lnoppes/npcs/entity/EntityNPCInterface;)V"),
            require = 1)
    private static void cnpcplus$revealEditingTarget(Player player, EnumGuiType gui, EntityNPCInterface npc,
                                                      BlockPos pos, CallbackInfo ci) {
        if (gui != EnumGuiType.MainMenuDisplay || !CustomNpcs.EnableInvisibleNpcs
                || !(player instanceof ServerPlayer editor) || !editor.getMainHandItem().is(CustomItems.wand)
                || npc == null || npc.display.getVisible() != 1 || npc.tracking.contains(editor.getId())) return;

        ServerLevel level = editor.serverLevel();
        if (npc.level() == level && !npc.isRemoved()
                && level.getChunkSource().chunkMap.getPlayersWatching(npc).contains(editor)) {
            // Selecting the editing target resolves its entity ID on the client.
            npc.setVisible(editor);
        }
    }
}
