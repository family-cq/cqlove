package com.cqgzs.cqlove.entity;

import org.jspecify.annotations.Nullable;

import com.cqgzs.cqlove.PlatformMods;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 精灵生物注册（实体类型 + 属性表）。
 *
 * <p>3 种精灵：小精灵 {@code cqlove:elf}、地狱精灵 {@code cqlove:hell_elf}、末地精灵 {@code cqlove:end_elf}。
 * 每个种类按生成区域分 3 个阶级（tier 0/1/2），阶级在生成/读取存档时写入实体并在属性上生效。</p>
 */
public final class ElfEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, PlatformMods.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ForestElfEntity>> ELF =
            register("elf", ForestElfEntity::new);
    public static final DeferredHolder<EntityType<?>, EntityType<HellElfEntity>> HELL_ELF =
            register("hell_elf", HellElfEntity::new);
    public static final DeferredHolder<EntityType<?>, EntityType<EndElfEntity>> END_ELF =
            register("end_elf", EndElfEntity::new);

    private ElfEntities() {
    }

    private static <T extends ElfEntity> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String id, EntityType.EntityFactory<T> factory) {
        return ENTITY_TYPES.register(id, () -> EntityType.Builder.of(factory, MobCategory.MONSTER)
                .sized(0.6F, 1.8F)
                .eyeHeight(1.55F)
                .clientTrackingRange(10)
                .updateInterval(3)
                .noLootTable()
                .build(ResourceKey.create(Registries.ENTITY_TYPE,
                        Identifier.fromNamespaceAndPath(PlatformMods.MODID, id))));
    }

    /** 在主类构造时调用：挂实体注册器 + 属性注册事件 */
    public static void register(IEventBus modBus) {
        ENTITY_TYPES.register(modBus);
        modBus.addListener(ElfEntities::registerAttributes);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ELF.get(), ForestElfEntity.createAttributes().build());
        event.put(HELL_ELF.get(), HellElfEntity.createAttributes().build());
        event.put(END_ELF.get(), EndElfEntity.createAttributes().build());
    }

    /** 按种类取实体类型 */
    public static EntityType<? extends ElfEntity> typeOf(ElfKind kind) {
        return switch (kind) {
            case FOREST -> ELF.get();
            case HELL -> HELL_ELF.get();
            case END -> END_ELF.get();
        };
    }

    /** 按实体类型反查种类（非精灵返回 null） */
    public static ElfKind kindOf(Entity entity) {
        if (entity instanceof ElfEntity elf) {
            return elf.kind();
        }
        return null;
    }

    /** 实测 9 只精灵的护甲 / 魔抗（需 CQLOVE_DEBUG_ELF=1） */
    public static void debugMeasure(net.minecraft.server.level.@Nullable ServerLevel level) {
        if (level == null || !Boolean.parseBoolean(System.getenv("CQLOVE_DEBUG_ELF"))) {
            return;
        }
        for (ElfKind kind : ElfKind.values()) {
            for (int tier = 0; tier < 3; tier++) {
                Entity entity = typeOf(kind).create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                if (!(entity instanceof ElfEntity elf)) {
                    continue;
                }
                elf.setTier(tier);
                elf.applyTier(true);
                PlatformMods.LOGGER.info("[cqlove][elf 实测] {} tier={} 护甲={} 魔抗={} 攻击={} 生命={}",
                        kind.cnName(), tier,
                        elf.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),
                        elf.getAttributeValue(com.cqgzs.cqlove.magic.MagicResistance.MAGIC_RESISTANCE),
                        elf.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                        elf.getMaxHealth());
            }
        }
    }
}
