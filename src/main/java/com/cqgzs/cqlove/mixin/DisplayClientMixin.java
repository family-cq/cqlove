package com.cqgzs.cqlove.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.math.Transformation;

import net.minecraft.world.entity.Display;

/**
 * 客户端骨骼动画需要直接写 Display 的变换（{@code setTransformation} 是私有的，
 * {@code load(NBT)} 路径每 tick 编解码太重），用 invoker 直通。
 */
@Mixin(Display.class)
public interface DisplayClientMixin {

    @Invoker("setTransformation")
    void cqlove$setTransformation(Transformation transformation);
}
