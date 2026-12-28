package com.cqgzs.cqlove.entity;

import org.jspecify.annotations.Nullable;

import com.cqgzs.cqlove.item.MagicSeeds;
import com.cqgzs.cqlove.magic.DamageNumbers;
import com.cqgzs.cqlove.magic.MagicDamageTypes;
import com.cqgzs.cqlove.magic.MagicElement;
import com.cqgzs.cqlove.magic.MagicResistance;
import com.cqgzs.cqlove.magic.SummonStats;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 精灵生物基类（小精灵 / 地狱精灵 / 末地精灵共用）。
 *
 * <p>数值（攻击 / 生命以铁傀儡为基准：生命 100、攻击 15；护甲与魔抗按阶级给定固定值）：</p>
 * <ul>
 *   <li>攻击力 = 15 × 阶级倍率；防御（生命上限）= 100 × 阶级倍率；魔力值 = 攻击力；</li>
 *   <li>护甲值 = 魔抗值 = 阶级固定值：小精灵 10 / 15 / 20，地狱精灵 25 / 30 / 35，末地精灵 40 / 45 / 50；</li>
 *   <li>阶级倍率：小精灵 1.1 / 1.2 / 1.4，地狱精灵 1.7 / 2.1 / 2.6，末地精灵 3.2 / 3.9 / 4.7。</li>
 * </ul>
 *
 * <p>行为：可走可飞（{@link ElfMoveControl}）；按种类/阶级决定是否敌对：
 * 小精灵默认友善、只打敌对生物，被玩家打后转敌对；地狱/末地精灵默认敌对，
 * 阶级 1/2 还会主动攻击敌对生物。每次攻击随机携带一种元素（生成时掷定），
 * 造成对应系列的魔法伤害并弹出系列色粒子与伤害数字；死亡固定掉落对应系、对应品级的种子。</p>
 */
public abstract class ElfEntity extends PathfinderMob {

    /** 铁傀儡基础数值 */
    private static final double BASE_HEALTH = 100.0D;
    private static final double BASE_ATTACK = 15.0D;

    private static final EntityDataAccessor<Integer> DATA_TIER =
            SynchedEntityData.defineId(ElfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ELEMENT =
            SynchedEntityData.defineId(ElfEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HOSTILE =
            SynchedEntityData.defineId(ElfEntity.class, EntityDataSerializers.BOOLEAN);

    /** 攻击动画触发事件（原版最大 68，取 70 避开；服务端广播给追踪玩家） */
    public static final byte ATTACK_ANIM_EVENT = 70;
    /** 仅客户端渲染用：攻击动画剩余 tick（服务端攻击成功时广播事件置 24） */
    public int attackAnimTicks = 0;

    protected ElfEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.moveControl = new ElfMoveControl(this);
    }

    /** 精灵种类（由子类返回常量，构造期也可安全调用） */
    public abstract ElfKind kind();

    public static AttributeSupplier.Builder baseAttributes(ElfKind kind) {
        double mult = kind.multiplier(0);
        return MobAttributes.create()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH * mult)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK * mult)
                .add(Attributes.ARMOR, kind.defense(0))
                .add(MagicResistance.MAGIC_RESISTANCE, kind.defense(0))
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 256.0D);
    }

    /** 内部小工具：避免 import Mob 与字段名冲突 */
    private static final class MobAttributes {
        static AttributeSupplier.Builder create() {
            return net.minecraft.world.entity.Mob.createMobAttributes();
        }
    }

    // ------------------------------------------------------------------
    // 同步数据 / 存档
    // ------------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TIER, 0);
        builder.define(DATA_ELEMENT, -1);
        builder.define(DATA_HOSTILE, this.kind().defaultHostile());
    }

    public int tier() {
        return Math.max(0, Math.min(2, this.entityData.get(DATA_TIER)));
    }

    public void setTier(int tier) {
        this.entityData.set(DATA_TIER, Math.max(0, Math.min(2, tier)));
    }

    public MagicElement getElement() {
        int ordinal = this.entityData.get(DATA_ELEMENT);
        MagicElement[] values = MagicElement.values();
        if (ordinal >= 0 && ordinal < values.length) {
            return values[ordinal];
        }
        return MagicElement.THUNDER;
    }

    public void setElement(MagicElement element) {
        this.entityData.set(DATA_ELEMENT, element == null ? -1 : element.ordinal());
    }

    public boolean isHostile() {
        return this.entityData.get(DATA_HOSTILE);
    }

    public void setHostile(boolean hostile) {
        this.entityData.set(DATA_HOSTILE, hostile);
    }

    /** 按当前阶级写入属性（生命/攻击/护甲/魔抗/魔力值） */
    public void applyTier(boolean heal) {
        double mult = this.kind().multiplier(this.tier());
        setBase(Attributes.MAX_HEALTH, BASE_HEALTH * mult);
        setBase(Attributes.ATTACK_DAMAGE, BASE_ATTACK * mult);
        double defense = this.kind().defense(this.tier());
        setBase(Attributes.ARMOR, defense);
        setBase(MagicResistance.MAGIC_RESISTANCE, defense);
        if (!this.level().isClientSide()) {
            if (heal) {
                this.setHealth(this.getMaxHealth());
            }
            // 魔力值 = 攻击力
            SummonStats.Stats stats = SummonStats.get(this);
            stats.setMagicPower(this.getAttributeValue(Attributes.ATTACK_DAMAGE));
            if (this.getHealth() > this.getMaxHealth()) {
                this.setHealth(this.getMaxHealth());
            }
        }
    }

    private void setBase(net.minecraft.core.Holder<Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty,
                                                  EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        // 生成时随机一种元素魔法
        if (this.entityData.get(DATA_ELEMENT) < 0) {
            MagicElement[] values = MagicElement.values();
            this.setElement(values[level.getRandom().nextInt(values.length)]);
        }
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        this.applyTier(true);
        return data;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("ElfTier", this.tier());
        output.putInt("ElfElement", this.entityData.get(DATA_ELEMENT));
        output.putBoolean("ElfHostile", this.isHostile());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        // 刷怪蛋用 ElfEggTier 传入阶级（生成时回满血）；存档用 ElfTier（保留当前血量）
        var eggTier = input.getInt("ElfEggTier");
        boolean fromEgg = eggTier.isPresent();
        (fromEgg ? eggTier : input.getInt("ElfTier")).ifPresent(this::setTier);
        input.getInt("ElfElement").ifPresent(ordinal -> this.entityData.set(DATA_ELEMENT, ordinal));
        this.setHostile(input.getBooleanOr("ElfHostile", this.isHostile()));
        this.applyTier(fromEgg);
    }

    // ------------------------------------------------------------------
    // AI
    // ------------------------------------------------------------------

    /**
     * 是否主动攻击敌对生物：小精灵所有阶级都会；地狱/末地精灵阶级 1、2 会（阶级 0 只打玩家）。
     */
    public boolean attacksMonsters() {
        return this.kind() == ElfKind.FOREST || this.tier() >= 1;
    }

    public boolean canAttackPlayer(Player player) {
        return player != null && player.isAlive() && !player.isCreative() && !player.isSpectator();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        // 被谁打就还击（友善精灵被玩家打后也会在这里锁定攻击者）
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // 敌对时锁定玩家
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, level) -> target instanceof Player player && this.isHostile() && this.canAttackPlayer(player)));
        // 攻击敌对生物（僵尸/骷髅/爬行者等 Enemy）
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.Mob.class, 10, true, false,
                (target, level) -> this.attacksMonsters() && target instanceof Enemy
                        && !(target instanceof ElfEntity)));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof Player player) {
            // 遭受玩家攻击时转为敌对生物
            if (!this.isHostile()) {
                this.setHostile(true);
            }
            if (this.canAttackPlayer(player)) {
                this.setTarget(player);
            }
        }
        return hurt;
    }

    // ------------------------------------------------------------------
    // 攻击（元素魔法）
    // ------------------------------------------------------------------

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!(target instanceof LivingEntity victim) || victim == this || !victim.isAlive()) {
            return false;
        }
        MagicElement element = this.getElement();
        double attack = this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        // 魔力值 = 攻击力，这里按魔法公式结算（魔力值 + 元素精通 + 魔暴击）
        SummonStats.Stats stats = SummonStats.get(this);
        // 魔力值 = 攻击力：基础魔法伤害就是本次攻击力，再按元素精通 / 魔暴击缩放（与玩家魔法公式一致）
        double base = attack;
        double mastery = stats.elementMastery() <= 0.0D ? 100.0D : stats.elementMastery();
        base *= mastery / 100.0D;
        boolean crit = this.getRandom().nextDouble() < stats.magicCritChance() / 100.0D;
        double finalDamage = crit ? base * (1.0D + stats.magicCritDamage() / 100.0D) : base;

        boolean hurt = victim.hurtServer(level, MagicDamageTypes.source(level, element, this), (float) finalDamage);
        if (hurt) {
            // 攻击特效：对应魔法系列颜色的粒子（命中处 + 出手处）
            int color = element.color();
            level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
                    victim.getX(), victim.getY() + victim.getBbHeight() * 0.6D, victim.getZ(),
                    16, 0.35D, 0.4D, 0.35D, 0.03D);
            level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color),
                    this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(),
                    8, 0.25D, 0.25D, 0.25D, 0.02D);
            DamageNumbers.spawn(level, victim.position().add(0.0D, victim.getBbHeight() + 0.25D, 0.0D),
                    finalDamage, color);
            this.setLastHurtMob(victim);
            this.playAttackSound();
            // 广播攻击动画事件（26.1.2 的 attackAnim/swingTime 已不由 tick 驱动，必须自己同步）
            level.broadcastEntityEvent(this, ATTACK_ANIM_EVENT);
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_ANIM_EVENT) {
            this.attackAnimTicks = 24;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void playAttackSound() {
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 0.7F, 1.3F);
    }

    /** 攻击动画时长 1.2 秒（24 tick），与模型 attack 动作对齐 */
    @Override
    public int getCurrentSwingDuration() {
        return 24;
    }

    // ------------------------------------------------------------------
    // 死亡：结束自主行动 + 倒地动画结束后消散粒子
    // ------------------------------------------------------------------

    @Override
    public void die(DamageSource source) {
        super.die(source);
        // 进入倒地动画前结束自主走动/转向：清目标与全部 AI 目标、停寻路与移动控制，
        // 速度归零并把水平动量清零（保留竖直速度，空中被杀仍自然下落）。
        this.setTarget(null);
        this.goalSelector.removeAllGoals(goal -> true);
        this.targetSelector.removeAllGoals(goal -> true);
        double vy = this.getDeltaMovement().y;
        this.stopInPlace();                 // 停寻路、速度与移动输入归零、清零动量
        this.getMoveControl().setWait();    // 防止 MoveControl 残留的 MOVE_TO 继续驱动移动
        this.setDeltaMovement(0.0D, vy, 0.0D); // 保留竖直速度：空中被杀仍自然下落
    }

    /** 死亡后冻结身体/头部朝向：原版 BodyRotationControl 会在死后继续把 yBodyRot 转向 yHeadRot */
    @Override
    protected void tickHeadTurn(float yBodyRotT) {
        if (this.isDeadOrDying()) {
            return;
        }
        super.tickHeadTurn(yBodyRotT);
    }

    @Override
    protected void tickDeath() {
        // deathTime 在 super 里自增；自增前 == 19 即本 tick 自增到 20、动画（1.0 秒）播完并被移除的那一 tick
        if (!this.level().isClientSide() && this.deathTime == 19) {
            // 尸体消失瞬间：在倒地处迸出少量对应魔法系列颜色的粒子
            MagicElement element = this.getElement();
            if (this.level() instanceof ServerLevel level) {
                level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, element.color()),
                        this.getX(), this.getY() + this.getBbHeight() * 0.35D, this.getZ(),
                        12, 0.35D, 0.2D, 0.35D, 0.01D);
            }
        }
        super.tickDeath();
    }

    // ------------------------------------------------------------------
    // 掉落
    // ------------------------------------------------------------------

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        // 固定掉落：生成时随机到的魔法系列 × 对应阶级品级的种子
        MagicElement element = this.getElement();
        MagicSeeds.Grade grade = this.kind().grade(this.tier());
        this.spawnAtLocation(level, new ItemStack(MagicSeeds.get(element, grade).get()));
    }

    // ------------------------------------------------------------------
    // 音效
    // ------------------------------------------------------------------

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return switch (this.kind()) {
            case FOREST -> SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
            case HELL -> SoundEvents.BLAZE_AMBIENT;
            case END -> SoundEvents.ENDERMAN_AMBIENT;
        };
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return switch (this.kind()) {
            case FOREST -> SoundEvents.ALLAY_HURT;
            case HELL -> SoundEvents.BLAZE_HURT;
            case END -> SoundEvents.ENDERMAN_HURT;
        };
    }

    @Override
    protected SoundEvent getDeathSound() {
        return switch (this.kind()) {
            case FOREST -> SoundEvents.ALLAY_DEATH;
            case HELL -> SoundEvents.BLAZE_DEATH;
            case END -> SoundEvents.ENDERMAN_DEATH;
        };
    }
}
