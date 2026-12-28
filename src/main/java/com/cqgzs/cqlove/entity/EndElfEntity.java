package com.cqgzs.cqlove.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** 末地精灵（敌对，末地）。 */
public class EndElfEntity extends ElfEntity {

    public EndElfEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ElfKind kind() {
        return ElfKind.END;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ElfEntity.baseAttributes(ElfKind.END);
    }
}
