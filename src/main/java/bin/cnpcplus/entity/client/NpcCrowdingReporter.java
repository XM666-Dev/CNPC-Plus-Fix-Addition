package bin.cnpcplus.entity.client;

import bin.cnpcplus.CnpcPlus;
import bin.cnpcplus.mixin.client.ClientLevelNpcAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.*;

/** Diagnostic only: legitimate stacked NPCs must never be deleted by a density heuristic. */
@EventBusSubscriber(modid = CnpcPlus.MODID, value = Dist.CLIENT)
public final class NpcCrowdingReporter {
    private static final int THRESHOLD = 8;
    private static ClientLevel lastLevel;
    private static int ticks;
    private static final Map<BlockPos, Integer> LAST_REPORT = new HashMap<>();

    private NpcCrowdingReporter() {}

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level != lastLevel) {
            lastLevel = level;
            ticks = 0;
            LAST_REPORT.clear();
        }
        if (level == null || mc.isPaused() || ++ticks % 100 != 0) return;
        Map<BlockPos, List<EntityNPCInterface>> groups = new HashMap<>();
        Set<EntityNPCInterface> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        // Include ticking entries too: a stale instance may be absent from the ID lookup.
        for (var entity : level.entitiesForRendering()) {
            if (entity instanceof EntityNPCInterface npc) seen.add(npc);
        }
        ((ClientLevelNpcAccess) level).cnpcplus$tickingEntities().forEach(entity -> {
            if (entity instanceof EntityNPCInterface npc) seen.add(npc);
        });
        for (var npc : seen) {
            groups.computeIfAbsent(npc.blockPosition().immutable(), key -> new ArrayList<>()).add(npc);
        }
        LAST_REPORT.keySet().removeIf(pos -> !groups.containsKey(pos)
                || groups.get(pos).size() < THRESHOLD);
        int reports = 0;
        int total = 0;
        for (var entry : groups.entrySet()) {
            var npcs = entry.getValue();
            if (npcs.size() < THRESHOLD) continue;
            total++;
            if (ticks - LAST_REPORT.getOrDefault(entry.getKey(), -1200) < 1200 || reports >= 5) continue;
            LAST_REPORT.put(entry.getKey(), ticks);
            reports++;
            long ids = npcs.stream().map(EntityNPCInterface::getId).distinct().count();
            long uuids = npcs.stream().map(EntityNPCInterface::getUUID).distinct().count();
            CnpcPlus.LOGGER.warn("[NPC crowding] dimension={} block={} count={} uniqueIds={} uniqueUUIDs={}",
                    level.dimension().location(), entry.getKey(), npcs.size(), ids, uuids);
            npcs.stream().limit(32).forEach(npc -> CnpcPlus.LOGGER.warn(
                    "[NPC crowding] id={} uuid={} instance={} name={} pos={} visible={} invisible={} removed={} indexed={}",
                    npc.getId(), npc.getUUID(), System.identityHashCode(npc), npc.getName().getString(),
                    npc.position(), npc.display.getVisible(), npc.isInvisible(), npc.isRemoved(),
                    level.getEntity(npc.getId()) == npc));
        }
        if (reports > 0 && mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[CNPCPlus] 检测到 " + total
                    + " 处同格 NPC 过量聚集（每格至少 " + THRESHOLD
                    + " 个），实体详情已记录至 logs/latest.log；本次报告 " + reports + " 处。"), false);
        }
    }
}
