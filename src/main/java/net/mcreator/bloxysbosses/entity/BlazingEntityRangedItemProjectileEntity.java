package net.mcreator.bloxysbosses.entity;

import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.mcreator.bloxysbosses.procedures.BlazingEntityRangedItemBulletHitsBlockProcedure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class BlazingEntityRangedItemProjectileEntity extends AbstractArrow implements ItemSupplier {
   public static final ItemStack PROJECTILE_ITEM = new ItemStack(Items.FIRE_CHARGE);

   public BlazingEntityRangedItemProjectileEntity(EntityType<? extends BlazingEntityRangedItemProjectileEntity> type, Level world) {
      super(type, 0.0, 0.0, 0.0, world, PROJECTILE_ITEM, ItemStack.EMPTY);
   }

   public BlazingEntityRangedItemProjectileEntity(EntityType<? extends BlazingEntityRangedItemProjectileEntity> type, double x, double y, double z, Level world) {
      super(type, x, y, z, world, PROJECTILE_ITEM, ItemStack.EMPTY);
   }

   public BlazingEntityRangedItemProjectileEntity(EntityType<? extends BlazingEntityRangedItemProjectileEntity> type, LivingEntity entity, Level world) {
      super(type, entity, world, PROJECTILE_ITEM, ItemStack.EMPTY);
   }

   @OnlyIn(Dist.CLIENT)
   public ItemStack getItem() {
      return PROJECTILE_ITEM;
   }

   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.FIRE_CHARGE);
   }

   /** 26.1.2 已移除 AbstractArrow.setKnockback，保留兼容入口 */
   public void setKnockback(int knockback) {
   }

   protected void doPostHurtEffects(LivingEntity entity) {
      super.doPostHurtEffects(entity);
      entity.setArrowCount(entity.getArrowCount() - 1);
   }

   public void playerTouch(Player entity) {
      super.playerTouch(entity);
      BlazingEntityRangedItemBulletHitsBlockProcedure.execute(entity);
   }

   public void tick() {
      super.tick();
      if (this.isInGround()) {
         this.discard();
      }
   }

   public static BlazingEntityRangedItemProjectileEntity shoot(Level world, LivingEntity entity, RandomSource source) {
      return shoot(world, entity, source, 1.0F, 1.0, 1);
   }

   public static BlazingEntityRangedItemProjectileEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
      return shoot(world, entity, source, pullingPower * 1.0F, 1.0, 1);
   }

   public static BlazingEntityRangedItemProjectileEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
      BlazingEntityRangedItemProjectileEntity entityarrow = new BlazingEntityRangedItemProjectileEntity(
         (EntityType<? extends BlazingEntityRangedItemProjectileEntity>)BloxysBossesModEntities.BLAZING_ENTITY_RANGED_ITEM_PROJECTILE.get(), entity, world
      );
      entityarrow.shoot(entity.getViewVector(1.0F).x, entity.getViewVector(1.0F).y, entity.getViewVector(1.0F).z, power * 2.0F, 0.0F);
      entityarrow.setSilent(true);
      entityarrow.setCritArrow(true);
      entityarrow.setBaseDamage(damage);
      entityarrow.setKnockback(knockback);
      entityarrow.igniteForSeconds(100);
      world.addFreshEntity(entityarrow);
      world.playSound(
         null,
         entity.getX(),
         entity.getY(),
         entity.getZ(),
         (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.explode")),
         SoundSource.PLAYERS,
         1.0F,
         1.0F / (random.nextFloat() * 0.5F + 1.0F) + power / 2.0F
      );
      return entityarrow;
   }

   public static BlazingEntityRangedItemProjectileEntity shoot(LivingEntity entity, LivingEntity target) {
      BlazingEntityRangedItemProjectileEntity entityarrow = new BlazingEntityRangedItemProjectileEntity(
         (EntityType<? extends BlazingEntityRangedItemProjectileEntity>)BloxysBossesModEntities.BLAZING_ENTITY_RANGED_ITEM_PROJECTILE.get(),
         entity,
         entity.level()
      );
      double dx = target.getX() - entity.getX();
      double dy = target.getY() + target.getEyeHeight() - 1.1;
      double dz = target.getZ() - entity.getZ();
      entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * 0.2F, dz, 2.0F, 12.0F);
      entityarrow.setSilent(true);
      entityarrow.setBaseDamage(1.0);
      entityarrow.setKnockback(1);
      entityarrow.setCritArrow(true);
      entityarrow.igniteForSeconds(100);
      entity.level().addFreshEntity(entityarrow);
      entity.level()
         .playSound(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.explode")),
            SoundSource.PLAYERS,
            1.0F,
            1.0F / (RandomSource.create().nextFloat() * 0.5F + 1.0F)
         );
      return entityarrow;
   }
}
