package bin.cnpcplus.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.entity.EntityNPCInterface;

public final class NpcVisibility {
    private NpcVisibility() {
    }

    public static boolean isWatching(EntityNPCInterface npc, ServerPlayer player) {
        return npc.level() instanceof ServerLevel level && player.level() == level
                && !npc.isRemoved() && level.getEntity(npc.getId()) == npc
                && level.getChunkSource().chunkMap.getPlayersWatching(npc).contains(player);
    }
}
