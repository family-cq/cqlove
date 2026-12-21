package com.cqgzs.cqlove.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 饱食度上限翻倍后（上限 40），HUD 仍只画 10 颗鸡腿：
 * 把读取到的食物值减半，让每颗鸡腿代表 4 点真实饱食度。
 *
 * <p>这样视觉布局与原版完全一致（10 颗、不越界、不与生命值重叠），
 * 但满格对应 40 点。只改 HUD 显示，不影响服务端 FoodData 逻辑。</p>
 */
@Mixin(Gui.class)
public abstract class GuiFoodMixin {

    @Redirect(
            method = "extractFood",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;getFoodLevel()I")
    )
    private int cqlove$scaledFoodLevel(FoodData instance) {
        return instance.getFoodLevel() / 2;
    }
}
