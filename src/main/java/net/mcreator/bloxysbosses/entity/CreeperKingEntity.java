package net.mcreator.bloxysbosses.entity;

import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.mcreator.bloxysbosses.procedures.CreeperKingEntityDiesProcedure;
import net.mcreator.bloxysbosses.procedures.CreeperKingEntityIsHurtProcedure;
import net.mcreator.bloxysbosses.procedures.CreeperKingOnEntityTickUpdateProcedure;
import net.mcreator.bloxysbosses.procedures.GrianPlayerCollidesWithThisEntityProcedure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;

public class CreeperKingEntity extends Monster {
   public static final EntityDataAccessor<Integer> DATA_attackselected = SynchedEntityData.defineId(CreeperKingEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Integer> DATA_attackdelay = SynchedEntityData.defineId(CreeperKingEntity.class, EntityDataSerializers.INT);
   private final ServerBossEvent bossInfo = new ServerBossEvent(java.util.UUID.randomUUID(), this.getDisplayName(), BossBarColor.GREEN, BossBarOverlay.PROGRESS);

   public CreeperKingEntity(EntityType<CreeperKingEntity> type, Level world) {
      super(type, world);
      this.xpReward = 12;
      this.setNoAi(false);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_attackselected, 0);
      builder.define(DATA_attackdelay, 0);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false) {
         protected boolean canPerformAttack(LivingEntity entity) {
            return this.isTimeToAttack() && this.mob.distanceToSqr(entity) < 6.25 && this.mob.getSensing().hasLineOfSight(entity);
         }
      });
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
      this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(5, new FloatGoal(this));
      this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Player.class, false, false));
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
      super.dropCustomDeathLoot((ServerLevel) this.level(), source, recentlyHitIn);
      this.spawnAtLocation((ServerLevel) this.level(), new ItemStack((ItemLike)BloxysBossesModItems.CREEPER_RING.get()));
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.creeper.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.creeper.death"));
   }

   public boolean hurtServer(ServerLevel serverlevel, DamageSource damagesource, float amount) {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      Level world = this.level();
      Entity entity = this;
      Entity sourceentity = damagesource.getEntity();
      Entity immediatesourceentity = damagesource.getDirectEntity();
      CreeperKingEntityIsHurtProcedure.execute(entity, sourceentity);
      if (damagesource.is(DamageTypes.IN_FIRE)) {
         return false;
      } else if (damagesource.is(DamageTypes.FALL)) {
         return false;
      } else {
         return !damagesource.is(DamageTypes.EXPLOSION) && !damagesource.is(DamageTypes.PLAYER_EXPLOSION) ? super.hurtServer(serverlevel, damagesource, amount) : false;
      }
   }

   public boolean ignoreExplosion(Explosion explosion) {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public void die(DamageSource source) {
      super.die(source);
      CreeperKingEntityDiesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
   }

   public void addAdditionalSaveData(ValueOutput compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("Dataattackselected", (Integer)this.entityData.get(DATA_attackselected));
      compound.putInt("Dataattackdelay", (Integer)this.entityData.get(DATA_attackdelay));
   }

   public void readAdditionalSaveData(ValueInput compound) {
      super.readAdditionalSaveData(compound);
      if (compound.getInt("Dataattackselected").isPresent()) {
         this.entityData.set(DATA_attackselected, compound.getInt("Dataattackselected").orElse(0));
      }

      if (compound.getInt("Dataattackdelay").isPresent()) {
         this.entityData.set(DATA_attackdelay, compound.getInt("Dataattackdelay").orElse(0));
      }
   }

   public void baseTick() {
      super.baseTick();
      CreeperKingOnEntityTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
   }

   public void playerTouch(Player sourceentity) {
      super.playerTouch(sourceentity);
      GrianPlayerCollidesWithThisEntityProcedure.execute(this);
   }

   public boolean canChangeDimensions() {
      return false;
   }

   public void startSeenByPlayer(ServerPlayer player) {
      super.startSeenByPlayer(player);
      this.bossInfo.addPlayer(player);
   }

   public void stopSeenByPlayer(ServerPlayer player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   public void customServerAiStep(ServerLevel serverlevel) {
      super.customServerAiStep(serverlevel);
      this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.36);
      builder = builder.add(Attributes.MAX_HEALTH, 175.0);
      builder = builder.add(Attributes.ARMOR, 4.0);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 5.0);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0);
      builder = builder.add(Attributes.STEP_HEIGHT, 1.6);
      return builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
   }
}
