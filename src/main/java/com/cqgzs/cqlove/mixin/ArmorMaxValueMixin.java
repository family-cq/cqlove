package com.cqgzs.cqlove.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 放宽原版 {@code minecraft:armor} 属性的上限：30 → 100。
 *
 * <p>原版 {@link Attributes#ARMOR} 的上限是 30（{@code RangedAttribute("attribute.name.armor", 0, 0, 30)}），
 * 精灵生物高阶级需要 35 / 40 / 45 / 50 点护甲，不放宽会被 {@code sanitizeValue} 截断到 30。
 * {@code 30.0} 在整个 {@code Attributes.<clinit>} 中只用于 armor 上限这一处，
 * 因此这里只改这一个常量，其他属性（默认值、其它上限）完全不受影响，原版生物数值也不变。</p>
 */
@Mixin(Attributes.class)
public class ArmorMaxValueMixin {

    @ModifyConstant(method = "<clinit>", constant = @Constant(doubleValue = 30.0D, ordinal = 0))
    private static double cqlove$widenArmorMax(double original) {
        return 100.0D;
    }
}
