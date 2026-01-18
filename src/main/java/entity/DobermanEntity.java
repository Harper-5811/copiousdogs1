package entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

/**
 * Golden Retriever entity.
 * Uses all shared behavior from AbstractCopiousDogEntity.
 */
public class DobermanEntity extends AbstractCopiousDogEntity {

    public DobermanEntity(EntityType<? extends AbstractCopiousDogEntity> type, World world) {
        super(type, world);
    }
}