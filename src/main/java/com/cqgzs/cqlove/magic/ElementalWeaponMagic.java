package com.cqgzs.cqlove.magic;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import com.cqgzs.cqlove.lan.PvpApi;

/**
 * 元素武器（雷神之锤等）的<b>右键/投掷弹射物</b>命中转为元素魔法伤害。
 *
 * <p>左键近战不在此列：武器近战保持原版物理伤害（武器攻击力照常生效）。
 * 只有实现 {@link ElementalProjectile} 的弹射物命中实体时才会转换：</p>
 * <ul>
 *   <li><b>玩家投掷</b>：按 {@link MagicDamage#magicDamage} 的统一公式结算——
 *       雷元素伤害 = 玩家自身攻击力（{@code Attributes.ATTACK_DAMAGE}，含武器加成）
 *       + 玩家魔力值（含手持雷神之锤的 +11），再吃元素精通 / 魔暴击等魔法缩放；</li>
 *   <li><b>非玩家（Boss）投掷</b>：按本次弹射物原始伤害数值转为对应元素魔法伤害。</li>
 * </ul>
 *
 * <p>转换后的伤害使用 {@code cqlove:magic_<元素>} 伤害类型：绕过护甲、吃魔法抗性/元素免疫、
 * 弹系列色伤害数字、正常附着元素并触发元素反应。转换后的伤害再次进入本事件会被
 * {@link MagicDamageTypes#isElementMagic} 挡住，不会递归。</p>
 */
public final class ElementalWeaponMagic {

    /** 重入保护：转换后的元素伤害再次进入事件时不再转换 */
    private static boolean converting = false;

    private ElementalWeaponMagic() {
    }

    /**
     * 尝试把一次元素武器弹射物攻击转换成对应元素的魔法伤害。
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
        // 左键近战保持物理伤害，只有元素弹射物命中才转换
        Entity direct = source.getDirectEntity();
        if (!(direct instanceof ElementalProjectile projectile)) {
            return false;
        }

        MagicElement element = projectile.element();
        LivingEntity attacker = null;
        if (direct instanceof Projectile vanillaProjectile
                && vanillaProjectile.getOwner() instanceof LivingEntity owner) {
            attacker = owner;
        } else if (direct instanceof LivingEntity livingDirect) {
            attacker = livingDirect;
        }
        if (attacker == null && source.getEntity() instanceof LivingEntity causing) {
            attacker = causing;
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
        try {
            if (attacker instanceof ServerPlayer player) {
                // 玩家投掷：雷元素伤害 = 玩家自身攻击力 + 魔力值（手持雷神之锤 +11），
                // 走 MagicDamage 统一公式（元素精通 / 魔暴击 / 魔暴伤），与魔法技能同口径
                AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
                double attackDamage = attackAttr != null ? attackAttr.getValue() : 1.0D;
                MagicDamage.magicDamage(player, victim, attackDamage, element);
                return true;
            }
            // 非玩家（如 Boss 的雷锤投射物）：按原伤害数值转成对应元素魔法伤害
            boolean hurt = victim.hurtServer(level, MagicDamageTypes.source(level, element, attacker), amount);
            if (hurt) {
                Vec3 pos = victim.position().add(0.0D, victim.getBbHeight() + 0.25D, 0.0D);
                DamageNumbers.spawn(level, pos, amount, element.color());
                level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, element.color()),
                        victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(),
                        10, 0.3D, 0.4D, 0.3D, 0.02D);
            }
            return true;
        } finally {
            converting = false;
        }
    }
}
