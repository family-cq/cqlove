package com.cqgzs.cqlove.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** 地狱精灵（敌对，下界）。 */
public class HellElfEntity extends ElfEntity {

    public HellElfEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ElfKind kind() {
        return ElfKind.HELL;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ElfEntity.baseAttributes(ElfKind.HELL);
    }
}
