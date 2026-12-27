package com.cqgzs.cqlove.mixin;

import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 26.1.2 将 ChunkGenerator.biomeSource 设为 protected final，
 * bloxys_bosses 的 WorldGen 注入需要在 ServerAboutToStartEvent 阶段替换它。
 */
@Mixin(ChunkGenerator.class)
public interface ChunkGeneratorBiomeAccessor {
    @Accessor("biomeSource")
    BiomeSource cqlove$getBiomeSource();

    @Mutable
    @Accessor("biomeSource")
    void cqlove$setBiomeSource(BiomeSource biomeSource);
}
