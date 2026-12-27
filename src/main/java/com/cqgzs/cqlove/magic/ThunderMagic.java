package com.cqgzs.cqlove.magic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;

/**
 * 雷系中阶 ~ 超阶技能实现（雷系初阶 3 个在 {@link SkillRegistry} 里，沿用同一套特效）。
 *
 * <p>对照需求文档：</p>
 * <ul>
 *   <li>霹雳·轰顶：5 条天雷，每条 9 点；5 只以内生物分摊，没有生物就砸方块 5 次</li>
 *   <li>霹雳·夜叉：落点 + 前后左右共 5 格同时天雷，每条 60 点</li>
 *   <li>霹雳·狂舞：同上 5 格，分 3 波（间隔 1 秒），共 15 条，每条 50 点</li>
 *   <li>寂雷死光：以自身为圆心展开跟随移动的 8 格旋转雷环 30 秒，环内敌对每秒 100 点</li>
 *   <li>雷神降临：60 秒雷神 buff（属性加成 + 四免疫 + 攻击附雷），buff 结束再进冷却</li>
 * </ul>
 */
public final class ThunderMagic {

    /** 雷神 buff 的攻击加成属性修饰器 id */
    private static final Identifier THUNDER_GOD_ATTACK =
            Identifier.fromNamespaceAndPath(com.cqgzs.cqlove.PlatformMods.MODID, "thunder_god_attack");


    private ThunderMagic() {
    }

    // ------------------------------------------------------------------
    // 中阶·霹雳
    // ------------------------------------------------------------------

    /** 蓄力前摇时长（tick）：按下技能键即触发，无需长按 */
    private static final int WINDUP_TICKS = 15;

    /**
     * 轰顶：5 条天雷（每 3 tick 一条落向同一目标点）。
     * 落点附近 5 格内最多 5 只生物时分别命中，没有生物就砸同一方块位置 5 次。
     * 先经过一段"蓄力-炸开"前摇。
     */
    public static void skyStrike(SkillContext ctx) {
        ServerLevel level = ctx.level();
        Vec3 center = ctx.targetPos();
        windupThen(ctx, () -> {
            // 前摇结束才取目标，保证劈的是蓄力结束时真正在那里的生物
            List<LivingEntity> targets = nearbyTargets(ctx, center, 5.0D, 5);
            MagicScheduler.every(level, 3, 5 * 3, () -> {
                // 每轮挑一个还没被打过的目标，目标用完就砸方块位置
                LivingEntity target = nextTarget(targets);
                Vec3 to = target != null
                        ? target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D)
                        : center;
                MagicDamage.skyBolt(level, to);
                if (target != null) {
                    ctx.damage(target, 9.0D);
                }
            }, null);
        });
    }

    /** 夜叉：落点 + 前后左右 5 格落雷（中心先落，四方随后，雷声滚成一片），每条 60 点，先蓄力 */
    public static void yaksha(SkillContext ctx) {
        windupThen(ctx, () -> fivePointBolts(ctx, 60.0D));
    }

    /** 狂舞：同上 5 格落雷，分 3 波（间隔 1 秒），共 15 条，每条 50 点，先蓄力 */
    public static void madDance(SkillContext ctx) {
        ServerLevel level = ctx.level();
        windupThen(ctx, () -> MagicScheduler.every(level, 20, 3 * 20, () -> fivePointBolts(ctx, 50.0D), null));
    }

    // ------------------------------------------------------------------
    // 高阶·寂雷死光
    // ------------------------------------------------------------------

    /** 寂雷死光持续时长（tick）：30 秒 */
    private static final int DEATH_RAY_TICKS = 30 * 20;
    /** 雷环半径（格） */
    private static final double DEATH_RAY_RADIUS = 8.0D;
    /** 每次闪电命中伤害（技能伤害，最终由 MagicDamage 再叠加魔力与暴击等） */
    private static final double DEATH_RAY_DAMAGE = 100.0D;
    /** 同一生物再次被雷击的最小间隔（tick）：1 秒 */
    private static final int DEATH_RAY_HIT_INTERVAL = 20;
    /** 雷环由多少段短电弧拼成一圈 */
    private static final int RING_ARC_COUNT = 20;
    /** 每多少 tick 发一轮旋转后的电弧环（旧环在寿命内淡出，形成流动感） */
    private static final int RING_EMIT_INTERVAL = 2;
    /** 单条环上电弧寿命（tick） */
    private static final int RING_ARC_LIFE = 6;
    /** 每轮电弧环旋转的角度（弧度）：约 7 秒转一圈 */
    private static final double RING_ROTATE_STEP = 0.09D;
    /** 雷环相对玩家脚底的高度（格） */
    private static final double RING_HEIGHT = 0.35D;

    /** 当前在场上的寂雷死光领域 */
    private static final List<DeathRayField> DEATH_RAYS = new ArrayList<>();

    /**
     * 寂雷死光：以玩家为原点展开半径 8 格、持续 30 秒的寂雷领域。
     *
     * <p>表现：一圈水平旋转的闪电圆弧始终围绕并跟随玩家移动（由 {@link ArcFx} 逐段生成，
     * 每 2 tick 旋转一点并叠一圈新电弧，旧电弧淡出后形成连续流动的雷环）；
     * 范围内出现敌对生物时，立刻从玩家向其拉出一条闪电并造成 100 点雷系伤害；
     * 同一只生物每秒最多被电一次，不同生物可在同一时刻各自被一条闪电同时攻击。</p>
     *
     * <p>技能持续期间只锁定本技能，不显示冷却；30 秒结束后才进入正常冷却。</p>
     */
    public static void deathRay(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        long now = level.getGameTime();
        PlayerMagicData data = MagicData.get(player);
        int cooldownSeconds = ctx.skill().cooldownSeconds(data.rank());
        // 雷神降临：仅觉醒雷系时冷却 -50%（与 MagicCaster 起手冷却口径一致）
        if (data.thunderGodActive() && data.awakened().size() <= 1) {
            cooldownSeconds = Math.max(1, cooldownSeconds / 2);
        }

        // 持续 30 秒：先清掉起手冷却并锁住本技能，30 秒结束后再写入完整冷却
        data.setCooldown(ctx.skill().id(), 0L);
        data.lockSkill(ctx.skill().id(), now + DEATH_RAY_TICKS + 4L);

        // 重复释放/残留兜底
        DEATH_RAYS.removeIf(field -> field.owner == player);
        DeathRayField field = new DeathRayField(player, level, ctx.skill().id(), cooldownSeconds, now + DEATH_RAY_TICKS);
        field.nextRingTick = now + RING_EMIT_INTERVAL;
        field.ringAngle = RING_ROTATE_STEP;
        DEATH_RAYS.add(field);

        // 起始瞬间先画出完整的一圈雷环
        emitDeathRayRing(level, player, 0.0D);
        MagicDamage.playSound(level, player.position(), SoundEvents.BEACON_ACTIVATE, 1.0F, 1.5F);
        MagicDamage.playSound(level, player.position(), SoundEvents.CONDUIT_ATTACK_TARGET, 0.8F, 1.2F);
    }

    /** 服务端每 tick 驱动所有寂雷死光领域（MagicEvents.onServerTick 调用） */
    public static void tickWorld() {
        for (int i = DEATH_RAYS.size() - 1; i >= 0; i--) {
            DeathRayField field = DEATH_RAYS.get(i);
            ServerLevel level = field.level;
            ServerPlayer owner = field.owner;
            long now = level.getGameTime();
            boolean expired = now >= field.endTick;
            boolean invalid = !owner.isAlive() || owner.isRemoved() || owner.isSpectator()
                    || owner.level() != level;
            if (expired || invalid) {
                DEATH_RAYS.remove(i);
                finishDeathRay(field);
                continue;
            }
            tickDeathRay(field, now);
        }
    }

    /** 玩家死亡/下线：收掉其正在维持的寂雷死光并正常进入冷却 */
    public static void removePlayer(ServerPlayer player) {
        for (int i = DEATH_RAYS.size() - 1; i >= 0; i--) {
            DeathRayField field = DEATH_RAYS.get(i);
            if (field.owner == player) {
                DEATH_RAYS.remove(i);
                finishDeathRay(field);
            }
        }
    }

    /** 服务器关闭：清掉全部领域状态 */
    public static void clearAll() {
        DEATH_RAYS.clear();
    }

    /** 收尾：解除技能锁定并写入完整冷却（从技能结束这一刻起算） */
    private static void finishDeathRay(DeathRayField field) {
        ServerPlayer owner = field.owner;
        long now = owner.level().getGameTime();
        PlayerMagicData data = MagicData.get(owner);
        data.noteGameTime(now);
        data.clearSkillLock(field.skillId);
        data.setCooldown(field.skillId, now + field.cooldownSeconds * 20L);
        if (owner.connection != null) {
            MagicSync.sync(owner);
        }
    }

    /** 每 tick：推动雷环旋转 / 发放新电弧 + 检测并电击范围内的敌对生物 */
    private static void tickDeathRay(DeathRayField field, long now) {
        ServerPlayer owner = field.owner;
        ServerLevel level = field.level;

        // 1. 旋转雷环：每 2 tick 按新角度铺一圈电弧，旧圆弧在寿命里淡出
        if (now >= field.nextRingTick) {
            field.nextRingTick = now + RING_EMIT_INTERVAL;
            emitDeathRayRing(level, owner, field.ringAngle);
            field.ringAngle += RING_ROTATE_STEP;
            if (field.ringAngle >= Math.PI * 2.0D) {
                field.ringAngle -= Math.PI * 2.0D;
            }
        }

        // 2. 范围内敌对生物：各自独立 1 秒间隔；不同生物可同时被多条闪电攻击
        Vec3 center = owner.position();
        Vec3 from = center.add(0.0D, owner.getBbHeight() * 0.7D, 0.0D);
        AABB area = new AABB(center, center).inflate(DEATH_RAY_RADIUS, 8.0D, DEATH_RAY_RADIUS);
        double radiusSq = DEATH_RAY_RADIUS * DEATH_RAY_RADIUS;
        boolean struck = false;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (!SummonRegistry.isValidEnemy(owner, entity)) {
                continue;
            }
            double dx = entity.getX() - center.x;
            double dz = entity.getZ() - center.z;
            if (dx * dx + dz * dz > radiusSq) {
                continue;
            }
            UUID id = entity.getUUID();
            Long next = field.nextHitTick.get(id);
            if (next != null && now < next) {
                continue;
            }
            field.nextHitTick.put(id, now + DEATH_RAY_HIT_INTERVAL);
            Vec3 hit = entity.getBoundingBox().getCenter();
            ArcFx.bolt(level, from, hit, ArcFx.DEFAULT_THICKNESS, 8, 9);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z,
                    10, 0.25D, 0.35D, 0.25D, 0.35D);
            MagicDamage.magicDamage(owner, entity, DEATH_RAY_DAMAGE, MagicElement.THUNDER);
            struck = true;
        }
        if (struck && now >= field.nextHitSoundTick) {
            field.nextHitSoundTick = now + 4L;
            MagicDamage.playSound(level, center, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.5F, 1.35F);
        }
        // 没打到目标时的低频噼啪声，避免 30 秒里只有视觉没有听觉反馈
        if (now >= field.nextHumTick) {
            field.nextHumTick = now + 25L;
            MagicDamage.playSound(level, center, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.16F, 1.9F);
        }
    }

    /**
     * 以玩家为圆心铺一圈水平雷电圆弧（半径 {@link #DEATH_RAY_RADIUS} 格）。
     * 每段都是一条独立的 {@link ArcFx} 电弧，带随机抖动与细小分叉；整圈按 {@code startAngle} 旋转。
     *
     * <p>电弧用<b>跟随玩家实体</b>的偏移坐标发送：客户端每帧按玩家的插值位置重新定位，
     * 所以就算玩家开风之翼、骑马或高速移动，雷环也始终牢牢套在玩家身上，不会被甩在身后。</p>
     */
    private static void emitDeathRayRing(ServerLevel level, ServerPlayer owner, double startAngle) {
        double y = RING_HEIGHT;
        double step = Math.PI * 2.0D / RING_ARC_COUNT;
        var rnd = level.getRandom();
        for (int i = 0; i < RING_ARC_COUNT; i++) {
            double a0 = startAngle + i * step;
            // 略微重叠 6%，相邻两段首尾交叠，围成完整一圈不会出现接缝断口
            double a1 = a0 + step * 1.06D;
            double y0 = y + (rnd.nextDouble() - 0.5D) * 0.16D;
            double y1 = y + (rnd.nextDouble() - 0.5D) * 0.16D;
            Vec3 from = new Vec3(Math.cos(a0) * DEATH_RAY_RADIUS, y0, Math.sin(a0) * DEATH_RAY_RADIUS);
            Vec3 to = new Vec3(Math.cos(a1) * DEATH_RAY_RADIUS, y1, Math.sin(a1) * DEATH_RAY_RADIUS);
            float thickness = ArcFx.DEFAULT_THICKNESS * (0.55F + rnd.nextFloat() * 0.25F);
            ArcFx.boltFollowing(level, owner, from, to, thickness, 3, RING_ARC_LIFE);
        }
    }

    /** 一次寂雷死光领域的运行时状态（不存档，持续 30 秒） */
    private static final class DeathRayField {
        final ServerPlayer owner;
        final ServerLevel level;
        final String skillId;
        final int cooldownSeconds;
        final long endTick;
        /** 每个被电过的生物 -> 下次可再次受击的 tick（每只独立 1 秒间隔） */
        final Map<UUID, Long> nextHitTick = new HashMap<>();
        long nextRingTick;
        long nextHitSoundTick;
        long nextHumTick;
        double ringAngle;

        DeathRayField(ServerPlayer owner, ServerLevel level, String skillId, int cooldownSeconds, long endTick) {
            this.owner = owner;
            this.level = level;
            this.skillId = skillId;
            this.cooldownSeconds = cooldownSeconds;
            this.endTick = endTick;
        }
    }

    // ------------------------------------------------------------------
    // 超阶·雷神降临
    // ------------------------------------------------------------------

    /**
     * 雷神降临：60 秒 buff。
     * 属性 +100（魔力/蓝量在 {@link PlayerMagicData}，魔暴伤在 {@link MagicDamage}，攻击在这里挂修饰器）；
     * 四免疫与攻击附雷在 {@link MagicEvents} 判定；冷却在 buff 结束时才开始算。
     */
    public static void thunderGod(SkillContext ctx) {
        ServerPlayer player = ctx.player();
        PlayerMagicData data = MagicData.get(player);
        data.startThunderGod();
        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.addOrUpdateTransientModifier(
                    new AttributeModifier(THUNDER_GOD_ATTACK, 100.0D, AttributeModifier.Operation.ADD_VALUE));
        }
        data.addMana(100.0D);
        MagicSync.sync(player);

        ServerLevel level = ctx.level();
        // 从天上向玩家 Y 轴落一条雷（文档：从天上向玩家 Y 轴坐标落下一条雷电）
        MagicDamage.skyBolt(level, player.position());
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0D, player.getZ(),
                30, 0.6D, 1.0D, 0.6D, 0.1D);
        MagicDamage.playSound(level, player.position(), SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 1.0F);
        // 脚下法阵是客户端渲染层（PlayerFxLayer），由 MagicFxSync 广播开关位，这里不直接碰
    }

    /** 每 tick 驱动雷神 buff：周围环绕雷电粒子；到期卸加成、技能进 60 秒冷却 */
    public static void tickBuff(ServerPlayer player) {
        PlayerMagicData data = MagicData.get(player);
        if (!data.thunderGodActive()) {
            return;
        }
        // 每 5 tick 补一次环绕雷电，避免每 tick 发包
        if (data.thunderGodTicks() % 5 == 0 && player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 1.0D, player.getZ(), 4, 0.7D, 0.9D, 0.7D, 0.02D);
        }
        if (data.tickThunderGod()) {
            var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.removeModifier(THUNDER_GOD_ATTACK);
            }
            // buff 结束才开始 60 秒冷却（文档：buff 完 + 冷却完才能再放）
            data.endSuperRing("thunder_3_1");
            data.setCooldown("thunder_3_1", player.level().getGameTime() + 60L * 20L);
            MagicSync.sync(player);
        }
    }

    /** 雷神 buff 期间：玩家攻击命中时的附加雷电特效（MagicEvents 调用，纯表现，不额外结算伤害） */
    public static void attackSpark(ServerPlayer player, LivingEntity target) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 hit = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        // 从天而降的一条短电弧砸在目标身上（原来是 ELECTRIC_SPARK 粒子直线）
        ArcFx.bolt(level, hit.add(0.0D, 3.0D, 0.0D), hit, ArcFx.DEFAULT_THICKNESS, 5, 5);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 6, 0.3D, 0.3D, 0.3D, 0.05D);
    }

    /**
     * "蓄力-炸开"前摇：按下技能键即触发（无需长按）。
     * 目标点先出现一圈向内收缩、边收边旋转的电弧（0.75 秒），中心电弧向上升腾且越来越密；
     * 收拢瞬间炸开一团白闪 + 电流炸响，随后执行真正的落雷效果。
     */
    private static void windupThen(SkillContext ctx, Runnable effect) {
        ServerLevel level = ctx.level();
        Vec3 center = ctx.targetPos();
        // 起手：一声蓄能鸣响（高音调，提示开始聚力）
        MagicDamage.playSound(level, center, SoundEvents.BEACON_ACTIVATE, 0.7F, 1.8F);
        int[] elapsed = {0};
        // 云冰晶界领域内：所有技能施法时间（前摇）-50%
        int windup = IceMagic.castTicks(ctx.player(), WINDUP_TICKS);
        MagicScheduler.every(level, 1, windup, () -> {
            elapsed[0]++;
            double progress = (double) elapsed[0] / windup;
            // 1. 收缩中的旋转电弧环：半径从 2.5 格收拢到 0
            double radius = 2.5D * (1.0D - progress);
            int points = 10;
            for (int i = 0; i < points; i++) {
                double angle = i * Math.PI * 2.0D / points + progress * 3.0D;
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        center.x + Math.cos(angle) * radius, center.y + 0.15D, center.z + Math.sin(angle) * radius,
                        1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
            // 2. 中心电弧升腾，越接近爆发越密
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    center.x, center.y + 0.3D, center.z,
                    2 + (int) (progress * 8.0D), 0.15D, 0.5D, 0.15D, 0.03D);
            // 3. 从收缩环向中心抽一条短电弧：电荷往中心聚的「噼啪」感（每 3 tick 一条）
            if (radius > 0.35D && elapsed[0] % 3 == 0) {
                double arcAngle = level.getRandom().nextDouble() * Math.PI * 2.0D;
                Vec3 outer = center.add(Math.cos(arcAngle) * radius, 0.2D, Math.sin(arcAngle) * radius);
                ArcFx.spark(level, outer, center.add(0.0D, 0.7D, 0.0D));
            }
            // 4. 收拢瞬间：小炸闪 + 一记电流炸响，紧接着天雷落下
            if (elapsed[0] == windup) {
                level.sendParticles(net.minecraft.core.particles.ColorParticleOption.create(
                        ParticleTypes.FLASH, 0xFFEAF6FF), center.x, center.y + 0.6D, center.z,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                MagicDamage.playSound(level, center, SoundEvents.CONDUIT_ATTACK_TARGET, 1.0F, 1.3F);
            }
        }, effect);
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------

    /**
     * 落点 + 前后左右（±1 格）共 5 个位置落雷。
     * 视觉：中心雷先落，四方雷每隔 2 tick 错开落下，雷声滚成一片、满屏闪电接连炸开。
     * 每条雷命中该格附近的生物（同一只生物一次技能只被打一次）。
     */
    private static void fivePointBolts(SkillContext ctx, double damage) {
        ServerLevel level = ctx.level();
        Vec3 center = ctx.targetPos();
        BlockPos base = BlockPos.containing(center);
        int[][] offsets = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        List<LivingEntity> hit = new ArrayList<>();
        for (int i = 0; i < offsets.length; i++) {
            int[] offset = offsets[i];
            Vec3 pos = new Vec3(base.getX() + offset[0] + 0.5D, center.y, base.getZ() + offset[1] + 0.5D);
            MagicScheduler.later(level, i * 2, () -> {
                MagicDamage.skyBolt(level, pos);
                for (LivingEntity entity : level.getEntitiesOfClass(
                        LivingEntity.class, new AABB(pos, pos).inflate(0.9D, 2.0D, 0.9D))) {
                    if (entity == ctx.player() || !entity.isAlive() || hit.contains(entity)) {
                        continue;
                    }
                    hit.add(entity);
                    ctx.damage(entity, damage);
                }
            });
        }
    }

    /** 取落点附近最近的 n 只生物（不含施法者） */
    private static List<LivingEntity> nearbyTargets(SkillContext ctx, Vec3 center, double radius, int limit) {
        List<LivingEntity> targets = new ArrayList<>(ctx.level().getEntitiesOfClass(
                LivingEntity.class, new AABB(center, center).inflate(radius)));
        targets.removeIf(entity -> entity == ctx.player() || !entity.isAlive());
        targets.sort((a, b) -> Double.compare(a.distanceToSqr(center), b.distanceToSqr(center)));
        while (targets.size() > limit) {
            targets.remove(targets.size() - 1);
        }
        return targets;
    }

    /** 依次取出还没被本次技能打过的目标（列表里的元素用完即从列表移除） */
    private static LivingEntity nextTarget(List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            return null;
        }
        LivingEntity picked = targets.get(0);
        targets.remove(0);
        return picked.isAlive() ? picked : nextTarget(targets);
    }
}
