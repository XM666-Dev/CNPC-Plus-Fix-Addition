package bin.cnpcplus.mixin.entity.data;

import net.minecraft.server.level.ServerLevel;
import bin.cnpcplus.entity.NpcVisibilitySync;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Queue visibility changes without spawning entities outside vanilla tracking. */
@Mixin(value = DataDisplay.class, remap = false)
public class MixinDataDisplayTrackNpc {

    @Shadow(remap = false)
    EntityNPCInterface npc;

    @Shadow(remap = false) private int visible;
    @Unique private int cnpcplus$previousVisible;

    @Inject(method = "setVisible", at = @At("HEAD"), remap = false, require = 1)
    private void cnpcplus$rememberVisible(int value, CallbackInfo ci) {
        cnpcplus$previousVisible = this.visible;
    }

    @Inject(method = "setVisible", at = @At("TAIL"), remap = false, require = 1)
    private void cnpcplus$trackNpc(int value, CallbackInfo ci) {
        if (cnpcplus$previousVisible == this.visible || this.npc == null
                || !(this.npc.level() instanceof ServerLevel level)
                || this.npc.isRemoved() || level.getEntity(this.npc.getId()) != this.npc) return;

        NpcVisibilitySync.schedule(this.npc);
    }
}
