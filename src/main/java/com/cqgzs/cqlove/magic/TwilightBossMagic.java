package com.cqgzs.cqlove.magic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import twilightforest.entity.boss.AlphaYeti;
import twilightforest.entity.boss.Hydra;
import twilightforest.entity.boss.KnightPhantom;
import twilightforest.entity.boss.Lich;
import twilightforest.entity.boss.Minoshroom;
import twilightforest.entity.boss.Naga;
import twilightforest.entity.boss.SnowQueen;
import twilightforest.entity.boss.UrGhast;
import twilightforest.entity.monster.GiantMiner;
import twilightforest.entity.monster.Minotaur;

import com.cqgzs.cqlove.PlatformMods;

/**
 * <b>暮色森林怪物属性改造</b>（依赖前置 mod {@code twilightforest}，2026-12-21 需求）。
 *
 * <p>规则表（2026-12-21 第二版：双抗改为固定数值，并让魔力值等于物理攻击）：</p>
 * <ul>
 *   <li>娜迦：双抗 10（物理护甲 +10、魔法抗性 +10%）；攻击附带植物元素；免疫植物系魔法；火系魔法 ×2。</li>
 *   <li>巫妖：双抗 10；攻击附带空间元素；免疫空间系魔法；雷系魔法 ×2。</li>
 *   <li>米诺陶（Boss 米诺菇 / 牛头人）：双抗 20；攻击附带毒元素；每秒 10 点毒伤（吃玩家魔抗）；
 *       免疫毒系魔法；治愈系魔法 ×2。</li>
 *   <li>幻影骑士：双抗 20；攻击附带暗影元素；免疫暗影系魔法；光系魔法 ×2。</li>
 *   <li>雪怪首领：双抗 20；攻击附带水元素；免疫水系魔法；火系魔法 ×2。</li>
 *   <li>九头蛇：双抗 30；攻击附带火元素；免疫火系魔法。</li>
 *   <li>暮初恶魂：双抗 30；攻击附带风元素；免疫风系魔法。</li>
 *   <li>冰雪女王：双抗 30；攻击附带冰元素；免疫冰系魔法。</li>
 *   <li>矿工巨人：双抗 40（物理护甲 +40、魔法抗性 +40%）；物理攻击 ×2；
 *       不附带元素攻击、无元素免疫/弱点。</li>
 * </ul>
 *
 * <p><b>双抗</b> = 两项属性同值：物理护甲 {@link Attributes#ARMOR} 加值修饰符 +
 * 魔法抗性 {@link MagicResistance#MAGIC_RESISTANCE} 加值修饰符（线性百分比减伤）。</p>
 *
 * <p><b>魔力值（魔法攻击力）</b> = {@link SummonStats.Stats#magicPower()} 与当前物理攻击
 * （{@link Attributes#ATTACK_DAMAGE}）保持一致；矿工巨人不会魔法攻击，魔力值固定为 0。
 * 每 20 tick 校准。</p>
 *
 * <p>攻击元素沿用 {@link MobMagic} 的口径：把该生物造成的一次伤害改为对应系列的
 * {@code cqlove:magic_*} 魔法伤害重新结算（弹射物/多部位自动追溯 owner）。</p>
 */
public final class TwilightBossMagic {

    /** 附件：是否已应用过本模组规则（避免重复挂属性修饰符） */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlatformMods.MODID);

    public static final Supplier<AttachmentType<Boolean>> APPLIED =
            ATTACHMENTS.register("tf_rule_applied",
                    () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    // ---------------- 数值常量 ----------------
    /** 米诺陶毒伤：每秒 10 点 */
    private static final double POISON_DPS = 10.0D;
    private static final int POISON_INTERVAL_TICKS = 20;
    /** 毒伤持续 10 秒（200 tick），再次命中刷新持续时间 */
    private static final int POISON_DURATION_TICKS = 10 * 20;

    /** 矿工巨人：物理攻击翻倍（+100%） */
    private static final Identifier GIANT_MINER_ATTACK_ID = id("tf_giant_miner_attack");
    /** 双抗·物理护甲加值修饰符 */
    private static final Identifier DUAL_ARMOR_ID = id("tf_dual_resist_armor");
    /** 双抗·魔法抗性加值修饰符 */
    private static final Identifier DUAL_MAGIC_ID = id("tf_dual_resist_magic");

    /** 重入保护：把攻击转换成元素魔法伤害后再次进入事件时不再转换 */
    private static boolean converting = false;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PlatformMods.MODID, path);
    }

    /**
     * 一只暮色怪物的规则。
     *
     * @param type        实体类
     * @param attack      攻击附带的元素（null = 不转化，保持原版伤害）
     * @param immune      免疫的魔法元素（null = 无）
     * @param weak        受双倍伤害的魔法元素（null = 无）
     * @param poisonDot   命中是否附加毒伤 DOT（每秒 10 点）
     * @param giantMiner  矿工巨人特殊规则（物理攻击 ×2）
     * @param dualResist  双抗数值 = 物理护甲加值 与 魔法抗性加值（同值）
     */
    private enum Rule {
        NAGA(Naga.class, MagicElement.PLANT, MagicElement.PLANT, MagicElement.FIRE, false, false, 10.0D),
        LICH(Lich.class, MagicElement.SPACE, MagicElement.SPACE, MagicElement.THUNDER, false, false, 10.0D),
        MINOSHROOM(Minoshroom.class, MagicElement.POISON, MagicElement.POISON, MagicElement.HEAL, true, false, 20.0D),
        MINOTAUR(Minotaur.class, MagicElement.POISON, MagicElement.POISON, MagicElement.HEAL, true, false, 20.0D),
        KNIGHT_PHANTOM(KnightPhantom.class, MagicElement.SHADOW, MagicElement.SHADOW, MagicElement.LIGHT, false, false, 20.0D),
        ALPHA_YETI(AlphaYeti.class, MagicElement.WATER, MagicElement.WATER, MagicElement.FIRE, false, false, 20.0D),
        HYDRA(Hydra.class, MagicElement.FIRE, MagicElement.FIRE, null, false, false, 30.0D),
        UR_GHAST(UrGhast.class, MagicElement.WIND, MagicElement.WIND, null, false, false, 30.0D),
        SNOW_QUEEN(SnowQueen.class, MagicElement.ICE, MagicElement.ICE, null, false, false, 30.0D),
        GIANT_MINER(GiantMiner.class, null, null, null, false, true, 40.0D);

        final Class<? extends LivingEntity> type;
        final @Nullable MagicElement attack;
        final @Nullable MagicElement immune;
        final @Nullable MagicElement weak;
        final boolean poisonDot;
        final boolean giantMiner;
        final double dualResist;

        Rule(Class<? extends LivingEntity> type, @Nullable MagicElement attack, @Nullable MagicElement immune,
             @Nullable MagicElement weak, boolean poisonDot, boolean giantMiner, double dualResist) {
            this.type = type;
            this.attack = attack;
            this.immune = immune;
            this.weak = weak;
            this.poisonDot = poisonDot;
            this.giantMiner = giantMiner;
            this.dualResist = dualResist;
        }
    }

    /** 米诺陶毒伤状态：一只目标一条，再次命中刷新持续时间 */
    private static final class PoisonState {
        final LivingEntity target;
        LivingEntity source;
        long expireTick;
        long nextTick;

        PoisonState(LivingEntity target) {
            this.target = target;
        }
    }

    /** 目标 UUID -> 毒伤状态 */
    private static final Map<UUID, PoisonState> POISONS = new HashMap<>();

    private TwilightBossMagic() {
    }

    // ==================================================================
    // 规则查询与属性应用
    // ==================================================================

    private static @Nullable Rule ruleOf(LivingEntity entity) {
        for (Rule rule : Rule.values()) {
            if (rule.type.isInstance(entity)) {
                return rule;
            }
        }
        return null;
    }

    /** 是否为本模组要改造的暮色森林怪物 */
    public static boolean isTarget(LivingEntity entity) {
        return ruleOf(entity) != null;
    }

    /**
     * 实体进入世界时调用：挂双抗（物理护甲 + 魔法抗性）与矿工巨人攻击翻倍，对齐魔力值=物理攻击。
     */
    public static void onEntityJoin(LivingEntity entity) {
        Rule rule = ruleOf(entity);
        if (rule == null) {
            return;
        }
        if (!entity.getData(APPLIED)) {
            entity.setData(APPLIED, Boolean.TRUE);
            applyDualResist(entity, rule);
            if (rule.giantMiner) {
                applyGiantMinerAttack(entity);
            }
        }
        syncMagicPower(entity);
    }

    /**
     * 每 tick 兜底：老存档/区块重载没走到 onEntityJoin 时补挂规则；
     * 每 20 tick 校准一次魔力值，确保与当前物理攻击一致。
     */
    public static void tickEntity(LivingEntity entity) {
        Rule rule = ruleOf(entity);
        if (rule == null) {
            return;
        }
        if (!entity.getData(APPLIED)) {
            entity.setData(APPLIED, Boolean.TRUE);
            applyDualResist(entity, rule);
            if (rule.giantMiner) {
                applyGiantMinerAttack(entity);
            }
            syncMagicPower(entity);
            return;
        }
        if (entity.level().getGameTime() % 20L == 0L) {
            syncMagicPower(entity);
        }
    }

    /** 双抗：物理护甲与魔法抗性都加同一个数值（原属性/装备保留，仅叠加） */
    private static void applyDualResist(LivingEntity entity, Rule rule) {
        AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(DUAL_ARMOR_ID);
            armor.addTransientModifier(new AttributeModifier(
                    DUAL_ARMOR_ID, rule.dualResist, AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance magic = entity.getAttribute(MagicResistance.MAGIC_RESISTANCE);
        if (magic != null) {
            magic.removeModifier(DUAL_MAGIC_ID);
            magic.addTransientModifier(new AttributeModifier(
                    DUAL_MAGIC_ID, rule.dualResist, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** 矿工巨人：物理攻击翻倍（幂等，先移除旧修饰符） */
    private static void applyGiantMinerAttack(LivingEntity entity) {
        AttributeInstance attack = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.removeModifier(GIANT_MINER_ATTACK_ID);
            attack.addTransientModifier(new AttributeModifier(
                    GIANT_MINER_ATTACK_ID, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    /**
     * 暮色 Boss 魔力值（魔法攻击力）= 当前物理攻击力（SummonStats 统一属性里的 magicPower）。
     * 矿工巨人不会魔法攻击，魔力值固定记为 0。
     */
    private static void syncMagicPower(LivingEntity entity) {
        Rule rule = ruleOf(entity);
        double target;
        if (rule != null && rule.giantMiner) {
            target = 0.0D;
        } else {
            AttributeInstance attack = entity.getAttribute(Attributes.ATTACK_DAMAGE);
            target = attack == null ? 0.0D : attack.getValue();
        }
        SummonStats.Stats stats = SummonStats.get(entity);
        if (Math.abs(stats.magicPower() - target) > 1.0E-4D) {
            stats.setMagicPower(target);
        }
    }

    // ==================================================================
    // 攻击转元素魔法（LivingIncomingDamageEvent）
    // ==================================================================

    /**
     * 尝试把暮色怪物的攻击改成其附带元素的魔法伤害。
     *
     * @return true = 已处理（原事件已取消并以元素魔法伤害重新结算），调用方直接 return
     */
    public static boolean tryConvert(LivingIncomingDamageEvent event) {
        if (converting || event.isCanceled()) {
            return false;
        }
        DamageSource source = event.getSource();
        // 已经是本模组的元素魔法伤害（例如本类自己的毒伤 DOT），不再转换，避免递归
        if (MagicDamageTypes.isElementMagic(source)) {
            return false;
        }
        LivingEntity attacker = resolveAttacker(source);
        if (attacker == null) {
            return false;
        }
        Rule rule = ruleOf(attacker);
        if (rule == null || rule.attack == null) {
            return false;
        }
        LivingEntity victim = event.getEntity();
        if (victim == attacker) {
            return false;
        }
        if (!(victim.level() instanceof ServerLevel level)) {
            return false;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F || !attacker.isAlive()) {
            return false;
        }
        // 水盾 / 水花天幕优先吸收这次魔法伤害（转换后属于魔法，可被挡）
        if (WaterMagic.tryBlockMagic(victim)) {
            event.setCanceled(true);
            return true;
        }

        MagicElement element = rule.attack;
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
            if (rule.poisonDot) {
                applyPoison(victim, attacker);
            }
        }
        return true;
    }

    /** 追溯攻击者：直接实体 / 弹射物主人 / 多部位父实体（九头蛇头、娜迦体节等） */
    private static @Nullable LivingEntity resolveAttacker(DamageSource source) {
        LivingEntity attacker = resolveLiving(source.getEntity());
        if (attacker != null) {
            return attacker;
        }
        attacker = resolveLiving(source.getDirectEntity());
        if (attacker != null) {
            return attacker;
        }
        // 部分弹射物伤害源的 causing 为空，再从弹射物 owner 兜底取一次
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile) {
            return resolveLiving(projectile.getOwner());
        }
        return null;
    }

    private static @Nullable LivingEntity resolveLiving(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof PartEntity<?> part) {
            return resolveLiving(part.getParent());
        }
        return entity instanceof LivingEntity living ? living : null;
    }

    // ==================================================================
    // 元素免疫 / 元素弱点
    // ==================================================================

    /**
     * 在 MagicEvents 的伤害修正阶段调用。
     *
     * @return true = 已免疫（事件已取消），调用方直接 return
     */
    public static boolean onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Rule rule = ruleOf(victim);
        if (rule == null) {
            return false;
        }
        MagicElement element = MagicDamageTypes.elementOf(event.getSource());
        if (element != null) {
            if (rule.immune == element) {
                event.setCanceled(true);
                return true;
            }
            if (rule.weak == element) {
                event.setAmount(event.getAmount() * 2.0F);
            }
        }
        return false;
    }

    // ==================================================================
    // 米诺陶 / 米诺菇：毒伤 DOT（每秒 10 点，按目标魔法抗性削减）
    // ==================================================================

    private static void applyPoison(LivingEntity target, LivingEntity attacker) {
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        PoisonState state = POISONS.get(target.getUUID());
        if (state == null) {
            state = new PoisonState(target);
            state.nextTick = now + POISON_INTERVAL_TICKS;
            POISONS.put(target.getUUID(), state);
        }
        state.source = attacker;
        state.expireTick = now + POISON_DURATION_TICKS;
    }

    /** 服务端每 tick 驱动毒伤（MagicEvents.onServerTick 调用） */
    public static void tickWorld() {
        if (POISONS.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, PoisonState>> iterator = POISONS.entrySet().iterator();
        while (iterator.hasNext()) {
            PoisonState state = iterator.next().getValue();
            LivingEntity target = state.target;
            if (!target.isAlive() || target.isRemoved() || !(target.level() instanceof ServerLevel level)) {
                iterator.remove();
                continue;
            }
            long now = level.getGameTime();
            if (now >= state.expireTick) {
                iterator.remove();
                continue;
            }
            if (now < state.nextTick) {
                continue;
            }
            state.nextTick = now + POISON_INTERVAL_TICKS;
            LivingEntity cause = state.source != null && state.source.isAlive() ? state.source : target;
            float before = target.getHealth();
            // 伤害源是 cqlove:magic_poison：经 MagicEvents 自动吃目标的魔法抗性与毒系免疫等判定
            boolean hurt = target.hurtServer(level,
                    MagicDamageTypes.source(level, MagicElement.POISON, cause), (float) POISON_DPS);
            if (hurt) {
                float dealt = Math.max(0.0F, before - target.getHealth());
                if (dealt > 0.0F) {
                    DamageNumbers.spawn(level,
                            target.position().add(0.0D, target.getBbHeight() + 0.25D, 0.0D),
                            dealt, MagicElement.POISON.color());
                }
                level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                                MagicElement.POISON.color()),
                        target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                        6, 0.25D, 0.3D, 0.25D, 0.02D);
            }
        }
    }

    /** 服务器关闭：清掉所有毒伤状态 */
    public static void clearAll() {
        POISONS.clear();
    }
}
