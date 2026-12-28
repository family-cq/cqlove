package com.cqgzs.cqlove.entity;

import com.cqgzs.cqlove.PlatformMods;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 9 个精灵刷怪蛋（3 种精灵 × 3 阶级）。
 *
 * <p>用原版 {@link SpawnEggItem} 实现，通过 {@code ENTITY_DATA} 数据组件把阶级写进
 * {@code ElfEggTier}，生成实体时由 {@link ElfEntity#readAdditionalSaveData} 读取并套用
 * 对应阶级的属性倍率与掉落品级；元素仍按生成时随机决定。</p>
 *
 * <p>全部 9 个物品加入原版刷怪蛋标签 {@code data/minecraft/tags/item/spawn_eggs.json}。</p>
 */
public final class ElfSpawnEggs {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PlatformMods.MODID);

    public static final DeferredItem<Item> ELF_T0 = register(ElfKind.FOREST, 0);
    public static final DeferredItem<Item> ELF_T1 = register(ElfKind.FOREST, 1);
    public static final DeferredItem<Item> ELF_T2 = register(ElfKind.FOREST, 2);
    public static final DeferredItem<Item> HELL_ELF_T0 = register(ElfKind.HELL, 0);
    public static final DeferredItem<Item> HELL_ELF_T1 = register(ElfKind.HELL, 1);
    public static final DeferredItem<Item> HELL_ELF_T2 = register(ElfKind.HELL, 2);
    public static final DeferredItem<Item> END_ELF_T0 = register(ElfKind.END, 0);
    public static final DeferredItem<Item> END_ELF_T1 = register(ElfKind.END, 1);
    public static final DeferredItem<Item> END_ELF_T2 = register(ElfKind.END, 2);

    private ElfSpawnEggs() {
    }

    /** 物品 id：<种类>_t<阶级0/1/2>_spawn_egg */
    public static String itemId(ElfKind kind, int tier) {
        return kind.id() + "_t" + tier + "_spawn_egg";
    }

    private static DeferredItem<Item> register(ElfKind kind, int tier) {
        return ITEMS.registerItem(itemId(kind, tier), properties -> new SpawnEggItem(properties),
                () -> {
                    CompoundTag tag = new CompoundTag();
                    tag.putInt("ElfEggTier", tier);
                    var type = ElfEntities.typeOf(kind);
                    return new Item.Properties()
                            .spawnEgg(type)
                            .component(DataComponents.ENTITY_DATA, TypedEntityData.of(type, tag));
                });
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
