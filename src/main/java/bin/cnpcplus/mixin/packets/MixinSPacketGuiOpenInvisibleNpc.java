package bin.cnpcplus.mixin.packets;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.entity.NpcEditDebug;
import bin.cnpcplus.entity.NpcVisibility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.client.PacketGuiOpen;
import noppes.npcs.packets.server.SPacketGuiOpen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SPacketGuiOpen.class, remap = false)
public class MixinSPacketGuiOpenInvisibleNpc {
    @Inject(method = "sendOpenGui", at = @At("HEAD"), cancellable = true, require = 1)
    private static void cnpcplus$openInvisibleNpc(Player player, EnumGuiType gui, EntityNPCInterface npc,
                                                   BlockPos pos, CallbackInfo ci) {
        if (gui != EnumGuiType.MainMenuDisplay || !(player instanceof ServerPlayer editor)
                || npc == null || npc.display.getVisible() != 1 || !editor.getMainHandItem().is(CustomItems.wand)) return;

        ci.cancel();
        boolean watching = NpcVisibility.isWatching(npc, editor);
        boolean visibleToEditor = npc.tracking.contains(editor.getId());
        if (NpcEditDebug.ENABLED) {
            CnpcPlus.LOGGER.info("[NpcEdit] server wand open player={} watching={} visibilityEntry={} {}",
                    editor.getGameProfile().getName(), watching, visibleToEditor, NpcEditDebug.describe(npc));
        }
        if (!watching) return;

        if (CustomNpcs.EnableInvisibleNpcs && !visibleToEditor) npc.setVisible(editor);
        // PacketNpcEdit resolves a client entity id. Order reveal, selection and GUI on the same connection.
        NoppesUtilServer.setEditingNpc(editor, npc);
        Packets.send(editor, new PacketGuiOpen(gui, pos));
    }
}
