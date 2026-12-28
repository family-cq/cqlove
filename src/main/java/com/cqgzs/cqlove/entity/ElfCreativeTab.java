package com.cqgzs.cqlove.entity;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import com.cqgzs.cqlove.PlatformMods;

/**
 * 把 9 个精灵刷怪蛋加入原版创造模式「刷怪蛋」标签页。
 *
 * <p>26.1.2 的 {@link CreativeModeTabs#SPAWN_EGGS} 是逐件 accept 构建的，
 * 不会因为物品带 {@code ENTITY_DATA} 组件或在 {@code spawn_eggs} 标签里就自动出现，
 * 必须用 {@link BuildCreativeModeTabContentsEvent} 显式加入。</p>
 */
@EventBusSubscriber(modid = PlatformMods.MODID)
public final class ElfCreativeTab {

    private ElfCreativeTab() {
    }

    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.SPAWN_EGGS) {
            return;
        }
        event.accept(ElfSpawnEggs.ELF_T0.get());
        event.accept(ElfSpawnEggs.ELF_T1.get());
        event.accept(ElfSpawnEggs.ELF_T2.get());
        event.accept(ElfSpawnEggs.HELL_ELF_T0.get());
        event.accept(ElfSpawnEggs.HELL_ELF_T1.get());
        event.accept(ElfSpawnEggs.HELL_ELF_T2.get());
        event.accept(ElfSpawnEggs.END_ELF_T0.get());
        event.accept(ElfSpawnEggs.END_ELF_T1.get());
        event.accept(ElfSpawnEggs.END_ELF_T2.get());
    }
}
