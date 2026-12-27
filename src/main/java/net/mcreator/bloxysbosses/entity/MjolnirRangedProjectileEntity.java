package net.mcreator.bloxysbosses.entity;

import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.mcreator.bloxysbosses.procedures.MjolnirRangedProjectileHitsBlockProcedure;
import net.mcreator.bloxysbosses.procedures.MjolnirRangedProjectileProjectileHitsBlockProcedure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class MjolnirRangedProjectileEntity extends AbstractArrow implements ItemSupplier, com.cqgzs.cqlove.magic.ElementalProjectile {
   public static final ItemStack PROJECTILE_ITEM = new ItemStack(Blocks.AIR);

   public MjolnirRangedProjectileEntity(EntityType<? extends MjolnirRangedProjectileEntity> type, Level world) {
      super(type, 0.0, 0.0, 0.0, world, PROJECTILE_ITEM, (ItemStack) null);
   }

   public MjolnirRangedProjectileEntity(EntityType<? extends MjolnirRangedProjectileEntity> type, double x, double y, double z, Level world) {
      super(type, x, y, z, world, PROJECTILE_ITEM, (ItemStack) null);
   }

   public MjolnirRangedProjectileEntity(EntityType<? extends MjolnirRangedProjectileEntity> type, LivingEntity entity, Level world) {
      super(type, entity, world, PROJECTILE_ITEM, (ItemStack) null);
   }

   public ItemStack getItem() {
      return PROJECTILE_ITEM;
   }

   /** 雷神之锤投掷物命中造成的伤害转为雷元素魔法伤害（见 ElementalWeaponMagic） */
   @Override
   public com.cqgzs.cqlove.magic.MagicElement element() {
      return com.cqgzs.cqlove.magic.MagicElement.THUNDER;
   }

   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Blocks.AIR);
   }

   /** 26.1.2 已移除 AbstractArrow.setKnockback，保留兼容入口 */
   public void setKnockback(int knockback) {
   }

   protected void doPostHurtEffects(LivingEntity entity) {
      super.doPostHurtEffects(entity);
      entity.setArrowCount(entity.getArrowCount() - 1);
   }

   public void onHitEntity(EntityHitResult entityHitResult) {
      super.onHitEntity(entityHitResult);
      MjolnirRangedProjectileHitsBlockProcedure.execute(this.level(), entityHitResult.getEntity(), this.getOwner());
   }

   public void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      MjolnirRangedProjectileProjectileHitsBlockProcedure.execute(
         this.level(), blockHitResult.getBlockPos().getX(), blockHitResult.getBlockPos().getY(), blockHitResult.getBlockPos().getZ()
      );
   }

   public void tick() {
      super.tick();
      if (this.isInGround()) {
         this.discard();
      }
   }

   public static MjolnirRangedProjectileEntity shoot(Level world, LivingEntity entity, RandomSource source) {
      return shoot(world, entity, source, 5.5F, 0.0, 0);
   }

   public static MjolnirRangedProjectileEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
      return shoot(world, entity, source, pullingPower * 5.5F, 0.0, 0);
   }

   public static MjolnirRangedProjectileEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
      MjolnirRangedProjectileEntity entityarrow = new MjolnirRangedProjectileEntity(
         (EntityType<? extends MjolnirRangedProjectileEntity>)BloxysBossesModEntities.MJOLNIR_RANGED_PROJECTILE.get(), entity, world
      );
      entityarrow.shoot(entity.getViewVector(1.0F).x, entity.getViewVector(1.0F).y, entity.getViewVector(1.0F).z, power * 2.0F, 0.0F);
      entityarrow.setSilent(true);
      entityarrow.setCritArrow(false);
      entityarrow.setBaseDamage(damage);
      entityarrow.setKnockback(knockback);
      world.addFreshEntity(entityarrow);
      world.playSound(
         null,
         entity.getX(),
         entity.getY(),
         entity.getZ(),
         (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.lightning_bolt.thunder")),
         SoundSource.PLAYERS,
         1.0F,
         1.0F / (random.nextFloat() * 0.5F + 1.0F) + power / 2.0F
      );
      return entityarrow;
   }

   public static MjolnirRangedProjectileEntity shoot(LivingEntity entity, LivingEntity target) {
      MjolnirRangedProjectileEntity entityarrow = new MjolnirRangedProjectileEntity(
         (EntityType<? extends MjolnirRangedProjectileEntity>)BloxysBossesModEntities.MJOLNIR_RANGED_PROJECTILE.get(), entity, entity.level()
      );
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + target.getEyeHeight() - 1.1;
      double dz = target.getZ() - entity.getZ();
      entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * 0.2F, dz, 11.0F, 12.0F);
      entityarrow.setSilent(true);
      entityarrow.setBaseDamage(0.0);
      entityarrow.setKnockback(0);
      entityarrow.setCritArrow(false);
      entity.level().addFreshEntity(entityarrow);
      entity.level()
         .playSound(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.lightning_bolt.thunder")),
            SoundSource.PLAYERS,
            1.0F,
            1.0F / (RandomSource.create().nextFloat() * 0.5F + 1.0F)
         );
      return entityarrow;
   }
}
