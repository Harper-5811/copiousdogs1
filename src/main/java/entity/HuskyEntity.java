package entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public class HuskyEntity extends AbstractCopiousDogEntity {

    public HuskyEntity(EntityType<? extends AbstractCopiousDogEntity> type, World world) {
        super(type, world);
    }
}
