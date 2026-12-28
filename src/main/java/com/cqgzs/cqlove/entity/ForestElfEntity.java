package com.cqgzs.cqlove.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** 小精灵（友善，主世界）。 */
public class ForestElfEntity extends ElfEntity {

    public ForestElfEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ElfKind kind() {
        return ElfKind.FOREST;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ElfEntity.baseAttributes(ElfKind.FOREST);
    }
}
