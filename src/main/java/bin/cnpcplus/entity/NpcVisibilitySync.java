package bin.cnpcplus.entity;

import bin.cnpcplus.CnpcPlus;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import noppes.npcs.controllers.VisibilityController;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Coalesces display changes and keeps visibility packets inside vanilla entity tracking. */
@EventBusSubscriber(modid = CnpcPlus.MODID)
public final class NpcVisibilitySync {
    private static final Set<EntityNPCInterface> PENDING =
            Collections.newSetFromMap(new IdentityHashMap<>());

    private NpcVisibilitySync() {
    }

    public static void schedule(EntityNPCInterface npc) {
        PENDING.add(npc);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        var pending = PENDING.toArray(EntityNPCInterface[]::new);
        PENDING.clear();
        for (var npc : pending) {
            if (!(npc.level() instanceof ServerLevel level)
                    || level.getServer() != event.getServer() || npc.isRemoved()
                    || level.getEntity(npc.getId()) != npc) continue;

            // Also refresh visible=0: trackNpc removes it from periodic visibility checks.
            VisibilityController.instance.trackNpc(npc);
            // Distance alone ignores view distance, chunk delivery and vanilla tracking state.
            // Spawning for other players leaves client entities without a matching removal.
            for (var player : level.getChunkSource().chunkMap.getPlayersWatching(npc)) {
                VisibilityController.checkIsVisible(npc, player);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }
}
