package entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

/**
 * Golden Retriever entity.
 * Uses all shared behavior from AbstractCopiousDogEntity.
 */
public class SamoyedEntity extends AbstractCopiousDogEntity {

    public SamoyedEntity(EntityType<? extends AbstractCopiousDogEntity> type, World world) {
        super(type, world);
    }
}
