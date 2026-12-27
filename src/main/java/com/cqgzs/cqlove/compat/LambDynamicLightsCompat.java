package com.cqgzs.cqlove.compat;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;

import com.cqgzs.cqlove.item.MagicItems;
import com.cqgzs.cqlove.item.MagicSeeds;

/**
 * LambDynamicLights 兼容入口（mods.toml 的 lambdynlights:initializer）。
 *
 * <p>把 7 把法杖注册成动态光源，手持时像火把一样照亮周围。
 * 这是可选集成：没装 LambDynamicLights 时这个入口不会被调用，玩家仍能正常进游戏。</p>
 */
public final class LambDynamicLightsCompat implements DynamicLightsInitializer {

    /** 法杖光照等级（0~15），与火把同级 */
    private static final int STAFF_LUMINANCE = 14;

    /**
     * 18 个魔法系的种子光照等级，顺序同 {@link MagicSeeds#ELEMENT_ORDER}：
     * 雷、火、风、水、光、土、冰、心灵、毒、治愈、音、暗影、植物、祝福、诅咒、召唤、亡灵、空间。
     * 按各系灵种贴图的平均亮度换算到 7~15（暗色系如暗影/诅咒亮度低一点，光/空间/召唤最亮）。
     */
    private static final int[] SEED_LUMINANCE = {
            10, 8, 11, 10, 13, 10, 12, 12, 9, 13, 12, 7, 10, 10, 7, 15, 9, 15
    };

    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        context.itemLightSourceManager().onRegisterEvent().register(manager -> {
            for (var staff : MagicItems.STAFFS) {
                manager.register(staff.get(), STAFF_LUMINANCE);
            }
            // 162 个魔法种子全部加动态光源（同系 9 个种子共用该系亮度）
            MagicSeeds.bootstrap();
            var order = MagicSeeds.ELEMENT_ORDER;
            for (int i = 0; i < order.size() && i < SEED_LUMINANCE.length; i++) {
                for (var seed : MagicSeeds.of(order.get(i))) {
                    manager.register(seed.get(), SEED_LUMINANCE[i]);
                }
            }
        });
    }
}
