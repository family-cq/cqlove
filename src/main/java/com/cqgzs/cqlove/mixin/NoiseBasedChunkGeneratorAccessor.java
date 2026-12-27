package com.cqgzs.cqlove.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 26.1.2 将 NoiseBasedChunkGenerator.settings 设为 private final，
 * bloxys_bosses 需要在服务器启动前替换主世界的噪声设置（注入自定义地表规则）。
 */
@Mixin(NoiseBasedChunkGenerator.class)
public interface NoiseBasedChunkGeneratorAccessor {
    @Accessor("settings")
    Holder<NoiseGeneratorSettings> cqlove$getSettings();

    @Mutable
    @Accessor("settings")
    void cqlove$setSettings(Holder<NoiseGeneratorSettings> settings);
}
