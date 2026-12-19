package bin.cnpcplus.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLevel.class)
public interface ClientLevelNpcAccess {
    @Accessor("tickingEntities") EntityTickList cnpcplus$tickingEntities();
    @Accessor("entityStorage") TransientEntitySectionManager<Entity> cnpcplus$entityStorage();
}
