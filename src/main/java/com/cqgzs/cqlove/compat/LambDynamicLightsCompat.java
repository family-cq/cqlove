package com.cqgzs.cqlove.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;

import com.cqgzs.cqlove.item.MagicItems;

/**
 * LambDynamicLights 兼容入口（mods.toml 的 lambdynlights:initializer）。
 *
 * <p>把 7 把法杖注册成动态光源，手持时像火把一样照亮周围。
 * 这是可选集成：没装 LambDynamicLights 时这个入口不会被调用，玩家仍能正常进游戏。</p>
 */
public final class LambDynamicLightsCompat implements DynamicLightsInitializer {

    /** 法杖光照等级（0~15），与火把同级 */
    private static final int STAFF_LUMINANCE = 14;

    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        context.itemLightSourceManager().onRegisterEvent().register(manager -> {
            for (var staff : MagicItems.STAFFS) {
                manager.register(staff.get(), STAFF_LUMINANCE);
            }
        });
    }
}
