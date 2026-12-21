package com.cqgzs.cqlove.mixin;

import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 饱食度上限翻倍：原版上限 20 → 40（20 颗鸡腿）。
 *
 * <p>原版 {@link FoodData} 里所有硬编码的「20」按 2 倍处理：
 * 吃食物的 clamp 上限、回血阈值（20→40、18→36）、needsFood 阈值、读档默认值。
 * 饱食度消耗速度不变，只是上限翻倍，所以更耐饿。</p>
 *
 * <p>HUD 显示由 {@code GuiFoodMixin} 负责把 40 点映射到 20 颗鸡腿。</p>
 */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {

    /** 上限与回血满值：20 → 40 */
    @ModifyConstant(method = "*", constant = @Constant(intValue = 20, ordinal = -1))
    private int cqlove$doubleFood20(int original) {
        return 40;
    }

    /** 回血次级阈值：18 → 36 */
    @ModifyConstant(method = "*", constant = @Constant(intValue = 18, ordinal = -1))
    private int cqlove$doubleFood18(int original) {
        return 36;
    }
}
