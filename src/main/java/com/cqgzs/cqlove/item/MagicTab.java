package com.cqgzs.cqlove.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.cqgzs.cqlove.PlatformMods;

/**
 * 魔法世界专属创造模式物品栏 Tab（需求：四本书与后续物品统一放这里）。
 *
 * <p>Tab 图标用模组徽记（贴图来自存档的 icon_32x32.png，
 * 注册物品 {@code cqlove:mod_icon} 承载贴图，因为 Tab 图标必须是 ItemStack）。</p>
 */
public final class MagicTab {

    /** Tab 注册器 */
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PlatformMods.MODID);

    /** 主 Tab：名称走语言文件 itemGroup.cqlove */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cqlove"))
                    .icon(() -> new ItemStack(MagicItems.MOD_ICON.get()))
                    .displayItems((parameters, output) -> {
                        // 四本魔法书
                        output.accept(MagicItems.AWAKEN_BOOK.get());
                        output.accept(MagicItems.TALENT_BOOK.get());
                        output.accept(MagicItems.RANK_BOOK.get());
                        output.accept(MagicItems.BODY_BOOK.get());
                        // 蓝量瓶
                        output.accept(MagicItems.MANA_BOTTLE.get());
                        // 七把法杖（木→石→铜→铁→金→钻石→下界合金）
                        for (var staff : MagicItems.STAFFS) {
                            output.accept(staff.get());
                        }
                        // 徽记也放进来，方便辨认 Tab 图标来源
                        output.accept(MagicItems.MOD_ICON.get());
                    })
                    .build());

    /**
     * 魔法种子专属 Tab：18 个魔法系 × 9 个种子品级（共 162 个物品）。
     * 图标用 5 号黄色（光系）灵种贴图，标签名「魔法种子」。
     */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_SEEDS = TABS.register("magic_seeds",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cqlove.magic_seeds"))
                    .icon(() -> new ItemStack(MagicSeeds.tabIcon().get()))
                    .displayItems((parameters, output) -> {
                        for (var seed : MagicSeeds.all()) {
                            output.accept(seed.get());
                        }
                    })
                    .build());

    private MagicTab() {
    }

    /** 主类构造时调用 */
    public static void register(IEventBus modEventBus) {
        // 先把 18×9=162 个魔法种子登记进 MagicItems.ITEMS，再挂 Tab 注册事件
        MagicSeeds.bootstrap();
        TABS.register(modEventBus);
    }
}
