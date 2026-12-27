package com.cqgzs.cqlove.magic;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.cqgzs.cqlove.PlatformMods;

/**
 * <b>Bloxy's Bosses 属性改造</b>（内置模组 {@code bloxys_bosses}，2026-12-27 需求）。
 *
 * <p>规则表（按实体注册名匹配 {@code bloxys_bosses:*}，避免引用 MCreator 生成类）：</p>
 * <ul>
 *   <li><b>炽焰</b>（{@code blazing_entity}）：火属性攻击；免疫火、黑暗（暗影）魔法；被光明元素魔法 ×2；双抗 20。</li>
 *   <li><b>旅行末影人</b>（{@code traveling_enderman}）：空间属性攻击；免疫空间、黑暗魔法；被草（植物）元素魔法 ×2；双抗 20。</li>
 *   <li><b>僵尸王</b>（{@code zombie_king}）：毒属性攻击；免疫毒、草（植物）魔法；被火元素魔法 ×2；双抗 20。</li>
 *   <li><b>血神</b>（{@code technoblade}，一阶段）：黑暗攻击；免疫黑暗、火魔法；被水元素魔法 ×2；双抗 40。</li>
 *   <li><b>血神（神格）</b>（{@code technoblade_godlike}，二阶段）：空间属性攻击；免疫空间、黑暗、火魔法；双抗 50。</li>
 *   <li><b>梦境</b>（{@code dream}）：冰属性攻击；免疫冰、土魔法；被诅咒元素魔法 ×2；双抗 30。</li>
 *   <li><b>苦力怕王</b>（{@code creeper_king}）：火属性攻击；免疫火、雷魔法；被诅咒元素魔法 ×2；双抗 20。</li>
 *   <li><b>格里安</b>（{@code grian}）：风属性攻击；免疫风、土魔法；被毒元素魔法 ×2；双抗 30。</li>
 *   <li><b>普雷斯顿</b>（{@code preston_playz}）：火属性攻击；免疫火、冰、水魔法；免疫爆炸伤害；双抗 40。</li>
 *   <li><b>菲尔扎</b>（{@code philza}）：诅咒属性攻击；免疫诅咒、治愈系魔法；被黑暗（暗影）元素魔法 ×2；双抗 40。</li>
 *   <li><b>菲特</b>（{@code fit_mc}）：黑暗属性攻击；免疫黑暗、火魔法；免疫爆炸伤害；双抗 40。</li>
 *   <li><b>托尔</b>（{@code thor}）：雷属性攻击；免疫雷、黑暗魔法；免疫爆炸伤害；双抗 50。</li>
 * </ul>
 *
 * <p>口径与 {@link AetherBossMagic} / {@link TwilightBossMagic} 一致：</p>
 * <ul>
 *   <li>双抗 N = {@link Attributes#ARMOR} + N 与 {@link MagicResistance#MAGIC_RESISTANCE} + N% 同值叠加；</li>
 *   <li>魔力值（魔法攻击力）= 当前物理攻击力，每 20 tick 校准；</li>
 *   <li>攻击转元素魔法伤害走 {@link #tryConvert}，防御（免疫/双倍/爆炸免疫）走 {@link #onIncomingDamage}。</li>
 * </ul>
 */
public final class BloxysBossMagic {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String NS = "bloxys_bosses";

    /** 附件：是否已应用过本模组规则（避免重复挂属性修饰符） */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlatformMods.MODID);

    public static final Supplier<AttachmentType<Boolean>> APPLIED =
            ATTACHMENTS.register("bloxys_rule_applied",
                    () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    /** 双抗·物理护甲加值修饰符 */
    private static final Identifier DUAL_ARMOR_ID = id("bloxys_dual_resist_armor");
    /** 双抗·魔法抗性加值修饰符 */
    private static final Identifier DUAL_MAGIC_ID = id("bloxys_dual_resist_magic");

    /** 重入保护：把攻击转换成元素魔法伤害后再次进入事件时不再转换 */
    private static boolean converting = false;

    private BloxysBossMagic() {
    }

    // ==================================================================
    // 规则表
    // ==================================================================

    private enum Rule {
        BLAZING(id("blazing_entity"), 20.0D, MagicElement.FIRE,
                Set.of(MagicElement.FIRE, MagicElement.SHADOW), MagicElement.LIGHT, false),
        TRAVELING_ENDERMAN(id("traveling_enderman"), 20.0D, MagicElement.SPACE,
                Set.of(MagicElement.SPACE, MagicElement.SHADOW), MagicElement.PLANT, false),
        ZOMBIE_KING(id("zombie_king"), 20.0D, MagicElement.POISON,
                Set.of(MagicElement.POISON, MagicElement.PLANT), MagicElement.FIRE, false),
        TECHNOBLADE(id("technoblade"), 40.0D, MagicElement.SHADOW,
                Set.of(MagicElement.SHADOW, MagicElement.FIRE), MagicElement.WATER, false),
        TECHNOBLADE_GODLIKE(id("technoblade_godlike"), 50.0D, MagicElement.SPACE,
                Set.of(MagicElement.SPACE, MagicElement.SHADOW, MagicElement.FIRE), null, false),
        DREAM(id("dream"), 30.0D, MagicElement.ICE,
                Set.of(MagicElement.ICE, MagicElement.EARTH), MagicElement.CURSE, false),
        CREEPER_KING(id("creeper_king"), 20.0D, MagicElement.FIRE,
                Set.of(MagicElement.FIRE, MagicElement.THUNDER), MagicElement.CURSE, false),
        GRIAN(id("grian"), 30.0D, MagicElement.WIND,
                Set.of(MagicElement.WIND, MagicElement.EARTH), MagicElement.POISON, false),
        PRESTON_PLAYZ(id("preston_playz"), 40.0D, MagicElement.FIRE,
                Set.of(MagicElement.FIRE, MagicElement.ICE, MagicElement.WATER), null, true),
        PHILZA(id("philza"), 40.0D, MagicElement.CURSE,
                Set.of(MagicElement.CURSE, MagicElement.HEAL), MagicElement.SHADOW, false),
        FIT_MC(id("fit_mc"), 40.0D, MagicElement.SHADOW,
                Set.of(MagicElement.SHADOW, MagicElement.FIRE), null, true),
        THOR(id("thor"), 50.0D, MagicElement.THUNDER,
                Set.of(MagicElement.THUNDER, MagicElement.SHADOW), null, true);

        final Identifier id;
        final double dualResist;
        final MagicElement attack;
        final Set<MagicElement> immune;
        final @Nullable MagicElement weak;
        final boolean explosionImmune;

        Rule(Identifier id, double dualResist, MagicElement attack,
             Set<MagicElement> immune, @Nullable MagicElement weak, boolean explosionImmune) {
            this.id = id;
            this.dualResist = dualResist;
            this.attack = attack;
            this.immune = immune;
            this.weak = weak;
            this.explosionImmune = explosionImmune;
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NS, path);
    }

    private static @Nullable Rule ruleOf(LivingEntity entity) {
        Identifier key = EntityType.getKey(entity.getType());
        if (key == null || !NS.equals(key.getNamespace())) {
            return null;
        }
        for (Rule rule : Rule.values()) {
            if (rule.id.equals(key)) {
                return rule;
            }
        }
        return null;
    }

    /** 是否为本模组要改造的 Bloxy's Boss 生物 */
    public static boolean isTarget(LivingEntity entity) {
        return ruleOf(entity) != null;
    }

    /** 服务器启动自检：确认每条规则的实体注册名确实存在 */
    public static void verifyRegisteredTypes() {
        try {
            int hit = 0;
            for (Rule rule : Rule.values()) {
                boolean exists = BuiltInRegistries.ENTITY_TYPE.containsKey(rule.id);
                if (exists) {
                    hit++;
                }
                LOGGER.info("[Bloxys Boss 规则] {}: {} {}", rule.name(), rule.id,
                        exists ? "✔已注册" : "✘未找到");
            }
            LOGGER.info("[Bloxys Boss 规则] 命中 {}/{}", hit, Rule.values().length);
        } catch (Throwable t) {
            LOGGER.error("[Bloxys Boss 规则] 注册名校验异常（已忽略）", t);
        }
    }

    /** 实测：构造各 Boss 实例并应用规则，打印护甲/魔抗/攻击力/魔力值（需 CQLOVE_DEBUG_BLOXYSBOSS=1） */
    public static void debugMeasure(@Nullable ServerLevel level) {
        if (level == null || !Boolean.parseBoolean(System.getenv("CQLOVE_DEBUG_BLOXYSBOSS"))) {
            return;
        }
        for (Rule rule : Rule.values()) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(rule.id)) {
                continue;
            }
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(rule.id);
            if (type == null) {
                continue;
            }
            Entity instance = type.create(level, EntitySpawnReason.COMMAND);
            if (!(instance instanceof LivingEntity living)) {
                continue;
            }
            SummonStats.generate(living);
            onEntityJoin(living);
            AttributeInstance armor = living.getAttribute(Attributes.ARMOR);
            AttributeInstance magic = living.getAttribute(MagicResistance.MAGIC_RESISTANCE);
            AttributeInstance attack = living.getAttribute(Attributes.ATTACK_DAMAGE);
            LOGGER.info("[Bloxys Boss 实测] {} 规则命中={} 物理护甲={} 魔法抗性={} 攻击力={} 魔力值={}",
                    rule.name(), isTarget(living),
                    armor == null ? "N/A" : round(armor.getValue()),
                    magic == null ? "N/A" : round(magic.getValue()),
                    attack == null ? "N/A" : round(attack.getValue()),
                    round(SummonStats.get(living).magicPower()));
        }
    }

    private static String round(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    // ==================================================================
    // 规则查询与属性应用
    // ==================================================================

    /** 实体进入世界时调用：挂双抗（物理护甲 + 魔法抗性），对齐魔力值=物理攻击 */
    public static void onEntityJoin(LivingEntity entity) {
        Rule rule = ruleOf(entity);
        if (rule == null) {
            return;
        }
        if (!entity.getData(APPLIED)) {
            entity.setData(APPLIED, Boolean.TRUE);
            applyDualResist(entity, rule);
        }
        syncMagicPower(entity);
    }

    /** 每 tick 兜底：老存档/区块重载没走到 onEntityJoin 时补挂规则；每 20 tick 校准魔力值 */
    public static void tickEntity(LivingEntity entity) {
        Rule rule = ruleOf(entity);
        if (rule == null) {
            return;
        }
        if (!entity.getData(APPLIED)) {
            entity.setData(APPLIED, Boolean.TRUE);
            applyDualResist(entity, rule);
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

    /** 魔力值（魔法攻击力）= 当前物理攻击力 */
    private static void syncMagicPower(LivingEntity entity) {
        AttributeInstance attack = entity.getAttribute(Attributes.ATTACK_DAMAGE);
        double target = attack == null ? 0.0D : attack.getValue();
        SummonStats.Stats stats = SummonStats.get(entity);
        if (Math.abs(stats.magicPower() - target) > 1.0E-4D) {
            stats.setMagicPower(target);
        }
    }

    // ==================================================================
    // 攻击转元素魔法（LivingIncomingDamageEvent）
    // ==================================================================

    /**
     * 尝试把 Bloxy's Boss 的攻击改成其附带元素的魔法伤害。
     *
     * @return true = 已处理（原事件已取消并以元素魔法伤害重新结算），调用方直接 return
     */
    public static boolean tryConvert(LivingIncomingDamageEvent event) {
        if (converting || event.isCanceled()) {
            return false;
        }
        DamageSource source = event.getSource();
        if (MagicDamageTypes.isElementMagic(source)) {
            return false;
        }
        LivingEntity attacker = resolveAttacker(source);
        if (attacker == null) {
            return false;
        }
        Rule rule = ruleOf(attacker);
        if (rule == null) {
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
        }
        return true;
    }

    /** 追溯攻击者：直接实体 / 弹射物主人 / 多部位父实体 */
    private static @Nullable LivingEntity resolveAttacker(DamageSource source) {
        LivingEntity attacker = resolveLiving(source.getEntity());
        if (attacker != null) {
            return attacker;
        }
        attacker = resolveLiving(source.getDirectEntity());
        if (attacker != null) {
            return attacker;
        }
        if (source.getDirectEntity() instanceof Projectile projectile) {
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
    // 元素免疫 / 元素弱点 / 爆炸免疫
    // ==================================================================

    /**
     * 在 MagicEvents 的伤害修正阶段调用。
     *
     * @return true = 已完全免疫（事件已取消），调用方直接 return
     */
    public static boolean onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        Rule rule = ruleOf(victim);
        if (rule == null) {
            return false;
        }
        // 爆炸免疫（普雷斯顿 / 菲特 / 托尔）：TNT、苦力怕、末影水晶等爆炸伤害全免
        if (rule.explosionImmune && event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            event.setCanceled(true);
            return true;
        }
        MagicElement element = MagicDamageTypes.elementOf(event.getSource());
        if (element != null) {
            if (rule.immune.contains(element)) {
                event.setCanceled(true);
                return true;
            }
            if (rule.weak == element) {
                event.setAmount(event.getAmount() * 2.0F);
            }
        }
        return false;
    }
}
