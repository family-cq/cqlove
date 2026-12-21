package com.cqgzs.cqlove.magic;

import java.util.List;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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
 * <b>天境 Boss 属性改造</b>（依赖前置 mod {@code aether_ii} / The Aether II，2026-12-22 需求）。
 *
 * <p>规则表：</p>
 * <ul>
 *   <li><b>滑行魔石</b>（{@code aether_ii:slider}）：攻击附带<b>土系</b>元素；免疫土系魔法伤害；
 *       被<b>水系</b>魔法攻击造成<b>双倍</b>伤害；双抗 20（物理护甲 +20、魔法抗性 +20%）。</li>
 *   <li><b>武神女王</b>（{@code aether_ii:valkyrie_queen}）：攻击附带<b>光系</b>元素；免疫光系魔法伤害；
 *       双抗 30（物理护甲 +30、魔法抗性 +30%）。</li>
 *   <li><b>烈阳巨灵</b>（{@code aether_ii:sentry_golem}）：攻击附带<b>火系</b>元素；免疫火系魔法伤害；
 *       双抗 40（物理护甲 +40、魔法抗性 +40%）。</li>
 *   <li><b>魔像哨兵长</b>（{@code aether_ii:sentry_guardian}）：攻击附带<b>水系</b>元素；免疫水系魔法伤害；
 *       被<b>雷系</b>魔法攻击造成<b>双倍</b>伤害；双抗 30。</li>
 *   <li><b>迷宫之眼</b>（{@code aether_ii:labyrinth_eye}）：攻击附带<b>诅咒系</b>元素；免疫诅咒系魔法伤害；
 *       双抗 40。</li>
 *   <li><b>收割者</b>（{@code aether_ii:harvester}）：攻击附带<b>空间系</b>元素；免疫空间系魔法伤害；
 *       双抗 50。</li>
 * </ul>
 *
 * <p>三者的<b>魔力值（魔法攻击力）= 当前物理攻击力</b>，每 20 tick 校准一次。</p>
 *
 * <p><b>双抗</b> = 两项属性同值：物理护甲 {@link Attributes#ARMOR} 加值修饰符 +
 * 魔法抗性 {@link MagicResistance#MAGIC_RESISTANCE} 加值修饰符（线性百分比减伤）。</p>
 *
 * <p><b>实现说明</b>：天境是<b>外部前置 mod</b>（jar 版本会随上游更新变动），因此这里
 * <b>按实体注册名（Identifier）匹配</b>，不直接引用 {@code com.aetherteam.aetherii.*} 类，
 * 这样 Aether II 升级或新增 Boss 时 cqlove 无需重新编译即可继续生效；
 * 同时兼容 Aether I 的旧注册名（{@code aether:slider} / {@code aether:valkyrie_queen}）。</p>
 *
 * <p><b>当前生效情况</b>（Aether II 26.1.2-alpha.4.2 实测）：
 * 滑行魔石、烈阳巨灵两个实体已存在并生效；武神女王、魔像哨兵长、迷宫之眼、收割者
 * 目前上游尚未实现，规则<b>已预留在表里</b>，等原作者更新后<b>自动生效、无需改代码</b>。
 * 启动时 {@link #verifyRegisteredTypes()} 会打印每条规则的注册名命中情况。</p>
 *
 * <p>⚠️ 26.1.2 的 {@link Identifier} 严格校验路径字符集（只允许 {@code [a-z0-9/._-]}），
 * 所以这里只列全小写候选；老版本 The Aether 的驼峰注册名（{@code sentryGuardian} 等）无法在 26.1.2 注册。</p>
 *
 * <p>与 {@link TwilightBossMagic} 是两套平行实现（暮色按类匹配、天境按注册名匹配），
 * 机制一致：攻击转元素魔法 → 目标吃魔法抗性 → 免疫/弱点判定。</p>
 */
public final class AetherBossMagic {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** 附件：是否已应用过本模组规则（避免重复挂属性修饰符） */
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlatformMods.MODID);

    public static final Supplier<AttachmentType<Boolean>> APPLIED =
            ATTACHMENTS.register("aether_rule_applied",
                    () -> AttachmentType.builder(() -> Boolean.FALSE).build());

    /** 双抗·物理护甲加值修饰符 */
    private static final Identifier DUAL_ARMOR_ID = id("aether_dual_resist_armor");
    /** 双抗·魔法抗性加值修饰符 */
    private static final Identifier DUAL_MAGIC_ID = id("aether_dual_resist_magic");

    /** 重入保护：把攻击转换成元素魔法伤害后再次进入事件时不再转换 */
    private static boolean converting = false;

    private AetherBossMagic() {
    }

    // ==================================================================
    // 规则表
    // ==================================================================

    /**
     * 一只天境 Boss 的规则。
     *
     * @param dualResist 双抗数值 = 物理护甲加值 与 魔法抗性加值（同值）
     * @param attack     攻击附带的元素
     * @param immune     免疫的魔法元素
     * @param weak       受双倍伤害的魔法元素（null = 无）
     * @param ids        实体注册名候选（Aether II / Aether I 命名）
     *
     * <p>⚠️ 注册名路径只允许 {@code [a-z0-9/._-]}，不能有大写字母。
     * 老版本 The Aether 的驼峰注册名（{@code sentryGuardian} 等）在 26.1.2 上无法注册，
     * 因此这里只列全小写候选。</p>
     */
    private enum Rule {
        /** 滑行魔石：土系攻击 / 免疫土系 / 水系 ×2 / 双抗 20 */
        SLIDER(20.0D, MagicElement.EARTH, MagicElement.EARTH, MagicElement.WATER,
                List.of("aether_ii:slider", "aether:slider")),
        /** 武神女王：光系攻击 / 免疫光系 / 双抗 30 */
        VALKYRIE_QUEEN(30.0D, MagicElement.LIGHT, MagicElement.LIGHT, null,
                List.of("aether_ii:valkyrie_queen", "aether:valkyrie_queen")),
        /** 烈阳巨灵：火系攻击 / 免疫火系 / 双抗 40 */
        SENTRY_GOLEM(40.0D, MagicElement.FIRE, MagicElement.FIRE, null,
                List.of("aether_ii:sentry_golem", "aether:sentry_golem")),
        /** 魔像哨兵长：水系攻击 / 免疫水系 / 雷系 ×2 / 双抗 30 */
        SENTRY_GUARDIAN(30.0D, MagicElement.WATER, MagicElement.WATER, MagicElement.THUNDER,
                List.of("aether_ii:sentry_guardian", "aether:sentry_guardian")),
        /** 迷宫之眼：诅咒系攻击 / 免疫诅咒系 / 双抗 40 */
        LABYRINTH_EYE(40.0D, MagicElement.CURSE, MagicElement.CURSE, null,
                List.of("aether_ii:labyrinth_eye", "aether:labyrinth_eye")),
        /** 收割者：空间系攻击 / 免疫空间系 / 双抗 50 */
        HARVESTER(50.0D, MagicElement.SPACE, MagicElement.SPACE, null,
                List.of("aether_ii:harvester", "aether:harvester", "aether:the_harvester"));

        final double dualResist;
        final MagicElement attack;
        final MagicElement immune;
        final @Nullable MagicElement weak;
        final List<Identifier> ids;

        Rule(double dualResist, MagicElement attack, MagicElement immune,
             @Nullable MagicElement weak, List<String> ids) {
            this.dualResist = dualResist;
            this.attack = attack;
            this.immune = immune;
            this.weak = weak;
            this.ids = parseIds(ids);
        }
    }

    /**
     * 解析实体注册名候选。26.1.2 的 Identifier 严格校验路径字符集
     * （只允许 {@code [a-z0-9/._-]}），非法写法直接跳过并记日志，
     * 绝不因为一个拼写错误让整个 mod 加载失败。
     */
    private static List<Identifier> parseIds(List<String> raw) {
        List<Identifier> out = new java.util.ArrayList<>(raw.size());
        for (String nsPath : raw) {
            try {
                int idx = nsPath.indexOf(':');
                out.add(Identifier.fromNamespaceAndPath(nsPath.substring(0, idx), nsPath.substring(idx + 1)));
            } catch (RuntimeException ex) {
                LOGGER.warn("[天境 Boss 规则] 非法实体注册名已跳过: {}", nsPath);
            }
        }
        return out;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PlatformMods.MODID, path);
    }

    private static @Nullable Rule ruleOf(LivingEntity entity) {
        Identifier key = EntityType.getKey(entity.getType());
        if (key == null) {
            return null;
        }
        for (Rule rule : Rule.values()) {
            if (rule.ids.contains(key)) {
                return rule;
            }
        }
        return null;
    }

    /** 是否为本模组要改造的天境 Boss */
    public static boolean isTarget(LivingEntity entity) {
        return ruleOf(entity) != null;
    }

    /**
     * 服务器启动时自检：把每条规则涉及的实体注册名与实际注册表比对，
     * 命中与否打进日志，避免「注册名写错 → 规则静默失效」这种问题被掩盖。
     */
    public static void verifyRegisteredTypes() {
        try {
            for (Rule rule : Rule.values()) {
                StringBuilder sb = new StringBuilder();
                for (Identifier id : rule.ids) {
                    boolean exists = BuiltInRegistries.ENTITY_TYPE.containsKey(id);
                    if (sb.length() > 0) {
                        sb.append(" | ");
                    }
                    sb.append(id).append(exists ? " ✔已注册" : " ✘未找到(该 mod 未安装或尚未实现)");
                }
                LOGGER.info("[天境 Boss 规则] {}: {}", rule.name(), sb);
            }
        } catch (Throwable t) {
            // 自检失败绝不能影响游戏启动
            LOGGER.error("[天境 Boss 规则] 注册名校验异常（已忽略）", t);
        }
    }

    /**
     * 实测：构造实体实例并应用规则，打印护甲/魔抗/攻击力/魔力值，
     * 用于确认属性修饰符真的挂上了。需在有 ServerLevel 时调用。
     *
     * <p>设置环境变量 {@code CQLOVE_DEBUG_AETHERBOSS=1} 才会真正执行。</p>
     */
    public static void debugMeasure(@Nullable ServerLevel level) {
        if (level == null || !Boolean.parseBoolean(System.getenv("CQLOVE_DEBUG_AETHERBOSS"))) {
            return;
        }
        for (Rule rule : Rule.values()) {
            for (Identifier id : rule.ids) {
                if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                    continue;
                }
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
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
                LOGGER.info("[天境 Boss 实测] {} ({}) 规则命中={} 物理护甲={} 魔法抗性={} 攻击力={} 魔力值={}",
                        rule.name(), id, isTarget(living),
                        armor == null ? "N/A" : round(armor.getValue()),
                        magic == null ? "N/A" : round(magic.getValue()),
                        attack == null ? "N/A" : round(attack.getValue()),
                        round(SummonStats.get(living).magicPower()));
            }
        }
    }

    private static String round(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    // ==================================================================
    // 规则查询与属性应用
    // ==================================================================

    /**
     * 实体进入世界时调用：挂双抗（物理护甲 + 魔法抗性），对齐魔力值=物理攻击。
     */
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

    /**
     * 天境 Boss 魔力值（魔法攻击力）= 当前物理攻击力（SummonStats 统一属性里的 magicPower）。
     */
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
     * 尝试把天境 Boss 的攻击改成其附带元素的魔法伤害。
     *
     * @return true = 已处理（原事件已取消并以元素魔法伤害重新结算），调用方直接 return
     */
    public static boolean tryConvert(LivingIncomingDamageEvent event) {
        if (converting || event.isCanceled()) {
            return false;
        }
        DamageSource source = event.getSource();
        // 已经是本模组的元素魔法伤害，不再转换，避免递归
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
        // 部分弹射物伤害源的 causing 为空，再从弹射物 owner 兜底取一次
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
}
