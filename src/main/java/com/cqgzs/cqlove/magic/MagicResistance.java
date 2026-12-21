package com.cqgzs.cqlove.magic;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.cqgzs.cqlove.PlatformMods;

/**
 * <b>魔法抗性属性</b>（{@code cqlove:magic_resistance}）。
 *
 * <p>口径（用户确认 2026-12-21）：线性百分比减伤，
 * {@code 魔法伤害 × (1 - 魔抗值 / 100)}；0 = 不减免，100 = 完全免疫。</p>
 *
 * <p>属性默认值 0，通过 {@link EntityAttributeModificationEvent} 挂到所有活体实体类型上
 * （玩家、原版生物、暮色森林生物都能读取和叠加修饰符）。</p>
 */
public final class MagicResistance {

    /** 自定义属性注册器，在 Main 类构造时挂到 mod 事件总线 */
    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, PlatformMods.MODID);

    /** 魔法抗性：0 ~ 100（百分比点，线性乘区） */
    public static final DeferredHolder<Attribute, Attribute> MAGIC_RESISTANCE =
            ATTRIBUTES.register("magic_resistance",
                    () -> new RangedAttribute("attribute.cqlove.magic_resistance", 0.0D, 0.0D, 100.0D)
                            .setSyncable(true));

    private MagicResistance() {
    }

    /** 在主类构造时调用：注册属性 + 挂到所有活体实体类型 */
    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        modBus.addListener(MagicResistance::onAttributeModification);
    }

    /** 给所有已有属性表的活体类型补上魔法抗性属性（默认 0），玩家与所有生物通用 */
    private static void onAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (!event.has(type, MAGIC_RESISTANCE)) {
                event.add(type, MAGIC_RESISTANCE);
            }
        }
    }

    /** 读取实体的魔法抗性数值（0 ~ 100），没有该属性时按 0 处理 */
    public static double value(LivingEntity entity) {
        AttributeInstance instance = entity.getAttribute(MAGIC_RESISTANCE);
        if (instance == null) {
            return 0.0D;
        }
        return Math.max(0.0D, Math.min(100.0D, instance.getValue()));
    }

    /** 对一次魔法伤害应用魔法抗性减伤：{@code damage × (1 - 魔抗 / 100)} */
    public static float reduce(LivingEntity entity, float damage) {
        double resistance = value(entity);
        if (resistance <= 0.0D) {
            return damage;
        }
        return (float) (damage * (1.0D - resistance / 100.0D));
    }
}
