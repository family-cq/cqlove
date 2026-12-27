package com.cqgzs.cqlove.magic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import com.cqgzs.cqlove.item.ElementalWeaponItem;
import com.cqgzs.cqlove.lan.PvpApi;

/**
 * 元素武器（雷神之锤等）的元素转化。
 *
 * <p>在 {@code LivingIncomingDamageEvent} 中识别两类攻击：</p>
 * <ul>
 *   <li><b>左键近战</b>：直接攻击者主手拿着 {@link ElementalWeaponItem}，按武器
 *       {@link ElementalWeaponItem#procChance()} 概率判定（雷神之锤 45%）。
 *       触发：本次伤害取消并按雷元素魔法伤害重新结算（玩家为 自身攻击力 + 魔力值，
 *       走 {@link MagicDamage#magicDamage} 统一公式），同时落下视觉闪电并点燃目标 4 秒；
 *       未触发：不处理，保持原版物理伤害（无闪电、无点燃）。</li>
 *   <li><b>右键/投掷弹射物</b>：直接实体是 {@link ElementalProjectile}（如雷神之锤投射物），
 *       必定转为对应元素魔法伤害；玩家投掷同样按 自身攻击力 + 魔力值 结算。</li>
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
        Entity direct = source.getDirectEntity();

        MagicElement element;
        LivingEntity attacker;
        boolean melee;

        if (direct instanceof ElementalProjectile projectile) {
            // 右键 / 投掷弹射物：元素由弹射物自身提供，杀伤归属记为发射者，必定触发
            element = projectile.element();
            attacker = null;
            if (direct instanceof Projectile vanillaProjectile
                    && vanillaProjectile.getOwner() instanceof LivingEntity owner) {
                attacker = owner;
            } else if (direct instanceof LivingEntity livingDirect) {
                attacker = livingDirect;
            }
            if (attacker == null && source.getEntity() instanceof LivingEntity causing) {
                attacker = causing;
            }
            melee = false;
        } else {
            // 左键近战：直接攻击者主手持有元素武器，按武器概率判定是否触发
            LivingEntity living = direct instanceof LivingEntity le ? le
                    : (source.getEntity() instanceof LivingEntity le ? le : null);
            if (living == null) {
                return false;
            }
            ItemStack held = living.getMainHandItem();
            if (!(held.getItem() instanceof ElementalWeaponItem weaponItem)) {
                return false;
            }
            element = weaponItem.attackElement();
            attacker = living;
            melee = true;
            double chance = weaponItem.procChance();
            // 未触发：不拦截，本次攻击保持原版物理伤害
            if (chance < 1.0D && living.getRandom().nextDouble() >= chance) {
                return false;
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
        try {
            if (attacker instanceof ServerPlayer player) {
                // 玩家攻击：元素伤害 = 玩家自身攻击力 + 魔力值（手持雷神之锤 +11），
                // 走 MagicDamage 统一公式（元素精通 / 魔暴击 / 魔暴伤），与魔法技能同口径
                AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
                double attackDamage = attackAttr != null ? attackAttr.getValue() : 1.0D;
                boolean hurt = MagicDamage.magicDamage(player, victim, attackDamage, element);
                if (hurt) {
                    if (melee) {
                        // 保留原版左键表现：命中处落下视觉闪电 + 点燃目标 4 秒
                        spawnVisualLightning(level, victim);
                        victim.igniteForSeconds(4.0F);
                        // 本次被取消重结算，外层原版流程不会扣耐久：手动扣 1 点
                        ItemStack held = player.getMainHandItem();
                        if (!held.isEmpty() && held.isDamageableItem()) {
                            held.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
                        }
                    }
                    // 弹射物命中后的原版点燃/闪电由投射物自身的 onHitEntity 处理，这里不重复
                }
                return true;
            }
            // 非玩家（如 Boss 挥锤 / Boss 的雷锤投射物）：按原伤害数值转成对应元素魔法伤害
            boolean hurt = victim.hurtServer(level, MagicDamageTypes.source(level, element, attacker), amount);
            if (hurt) {
                if (melee) {
                    spawnVisualLightning(level, victim);
                    victim.igniteForSeconds(4.0F);
                }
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

    /** 视觉闪电（无雷电伤害，只为表现）：与雷神之锤原近战命中效果一致 */
    private static void spawnVisualLightning(ServerLevel level, LivingEntity target) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (bolt == null) {
            return;
        }
        BlockPos pos = BlockPos.containing(target.getX(), target.getY(), target.getZ());
        bolt.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }
}
