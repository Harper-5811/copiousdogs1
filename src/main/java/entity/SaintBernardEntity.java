package entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

/**
 * Golden Retriever entity.
 * Uses all shared behavior from AbstractCopiousDogEntity.
 */
public class SaintBernardEntity extends AbstractCopiousDogEntity {

    public SaintBernardEntity(EntityType<? extends AbstractCopiousDogEntity> type, World world) {
        super(type, world);
    }
}