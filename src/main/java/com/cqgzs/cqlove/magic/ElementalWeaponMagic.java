package com.cqgzs.cqlove.magic;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import com.cqgzs.cqlove.item.ElementalWeaponItem;
import com.cqgzs.cqlove.lan.PvpApi;

/**
 * 元素武器（雷神之锤等）的攻击转元素魔法伤害。
 *
 * <p>在 {@code LivingIncomingDamageEvent} 中识别两类攻击：</p>
 * <ul>
 *   <li><b>左键近战</b>：直接攻击者主手拿着 {@link ElementalWeaponItem}（如雷神之锤）；</li>
 *   <li><b>右键/投掷弹射物</b>：直接实体是 {@link ElementalProjectile}（如雷神之锤投射物）。</li>
 * </ul>
 *
 * <p>处理方式与 {@link MobMagic} / {@link BloxysBossMagic} 一致：先过 PVP 开关与水盾，
 * 取消原伤害后按原数值改成 {@code cqlove:magic_<元素>} 重新结算——绕过护甲、吃魔抗与元素免疫、
 * 弹系列色伤害数字、正常附着元素并触发元素反应。转换后的伤害再次进入本事件会被
 * {@link MagicDamageTypes#isElementMagic} 挡住，不会递归。</p>
 */
public final class ElementalWeaponMagic {

    /** 重入保护：转换后的元素伤害再次进入事件时不再转换 */
    private static boolean converting = false;

    private ElementalWeaponMagic() {
    }

    /**
     * 尝试把一次元素武器攻击转换成对应元素的魔法伤害。
     *
     * @return true = 已处理（原事件已取消 / 已改为元素魔法伤害），调用方直接 return
     */
    public static boolean tryConvert(LivingIncomingDamageEvent event) {
        if (converting || event.isCanceled()) {
            return false;
        }
        DamageSource source = event.getSource();
        if (MagicDamageTypes.isElementMagic(source)) {
            return false;
        }

        MagicElement element = null;
        LivingEntity attacker = null;
        Entity direct = source.getDirectEntity();

        if (direct instanceof ElementalProjectile projectile) {
            // 右键 / 投掷弹射物：元素由弹射物自身提供，杀伤归属记为发射者
            element = projectile.element();
            if (direct instanceof Projectile vanillaProjectile
                    && vanillaProjectile.getOwner() instanceof LivingEntity owner) {
                attacker = owner;
            } else if (direct instanceof LivingEntity livingDirect) {
                attacker = livingDirect;
            }
            if (attacker == null && source.getEntity() instanceof LivingEntity causing) {
                attacker = causing;
            }
        } else {
            // 左键近战：直接攻击者主手持有元素武器
            LivingEntity living = direct instanceof LivingEntity le ? le
                    : (source.getEntity() instanceof LivingEntity le ? le : null);
            if (living != null) {
                ItemStack held = living.getMainHandItem();
                if (held.getItem() instanceof ElementalWeaponItem weaponItem) {
                    element = weaponItem.attackElement();
                    attacker = living;
                }
            }
        }

        if (element == null || attacker == null) {
            return false;
        }
        LivingEntity victim = event.getEntity();
        if (victim == attacker || !(victim.level() instanceof ServerLevel level)) {
            return false;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F || !attacker.isAlive()) {
            return false;
        }
        // PVP API：玩家打玩家必须过 PVP 开关（与 MagicDamage 同口径）
        if (!PvpApi.canHurt(attacker, victim)) {
            event.setCanceled(true);
            return true;
        }
        // 水盾 / 水花天幕优先吸收这次魔法伤害（转换后属于魔法，可被挡）
        if (WaterMagic.tryBlockMagic(victim)) {
            event.setCanceled(true);
            return true;
        }

        event.setCanceled(true);
        converting = true;
        boolean hurt;
        try {
            hurt = victim.hurtServer(level, MagicDamageTypes.source(level, element, attacker), amount);
        } finally {
            converting = false;
        }
        if (hurt) {
            Vec3 pos = victim.position().add(0.0D, victim.getBbHeight() + 0.25D, 0.0D);
            DamageNumbers.spawn(level, pos, amount, element.color());
            level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, element.color()),
                    victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(),
                    10, 0.3D, 0.4D, 0.3D, 0.02D);
        }
        return true;
    }
}
