package bin.cnpcplus.entity;

import noppes.npcs.entity.EntityNPCInterface;

public final class NpcEditDebug {
    public static final boolean ENABLED = Boolean.parseBoolean(System.getProperty("cnpcplus.debugNpcEditing", "true"));

    private NpcEditDebug() {
    }

    public static String describe(EntityNPCInterface npc) {
        if (npc == null) return "none";

        return "id=" + npc.getId() + " uuid=" + npc.getUUID()
                + " instance=" + Integer.toHexString(System.identityHashCode(npc))
                + " dimension=" + npc.level().dimension().location() + " tick=" + npc.level().getGameTime()
                + " registered=" + (npc.level().getEntity(npc.getId()) == npc)
                + " removed=" + npc.getRemovalReason() + " visible=" + npc.display.getVisible()
                + " name=" + npc.display.getName() + " maxHealth=" + npc.stats.maxHealth
                + " updateClient=" + npc.updateClient;
    }
}
