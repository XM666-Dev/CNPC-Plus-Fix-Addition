package bin.cnpcplus.mixin.entity;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.controllers.VisibilityController;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = VisibilityController.class, remap = false)
public class MixinVisibilityControllerEditorSync {
    @WrapWithCondition(method = "checkIsVisible", at = @At(value = "INVOKE",
            target = "Lnoppes/npcs/entity/EntityNPCInterface;setVisible(Lnet/minecraft/server/level/ServerPlayer;)V"),
            require = 1)
    private static boolean cnpcplus$skipUnchangedReveal(EntityNPCInterface npc, ServerPlayer player) {
        // The visibility recheck can resend display data over unsaved editor values.
        return npc.display.getVisible() != 1 || !npc.tracking.contains(player.getId());
    }
}
