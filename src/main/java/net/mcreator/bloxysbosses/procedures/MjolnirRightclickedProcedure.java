package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.entity.MjolnirRangedProjectileEntity;
import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MjolnirRightclickedProcedure {
   public static void execute(Entity entity, ItemStack itemstack) {
      if (entity != null) {
         if (entity instanceof Player _player) {
            _player.getCooldowns().addCooldown(itemstack, 60);
         }

         Entity _shootFrom = entity;
         Level projectileLevel = _shootFrom.level();
         if (!projectileLevel.isClientSide()) {
            Projectile _entityToSpawn = (new Object() {
                  public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                     AbstractArrow entityToSpawn = new MjolnirRangedProjectileEntity(
                        (EntityType<? extends MjolnirRangedProjectileEntity>)BloxysBossesModEntities.MJOLNIR_RANGED_PROJECTILE.get(), level
                     );
                     entityToSpawn.setOwner(shooter);
                     entityToSpawn.setBaseDamage(damage);
                     net.mcreator.bloxysbosses.compat.BMCompat.setKnockback(entityToSpawn, knockback);
                     entityToSpawn.setSilent(true);
                     return entityToSpawn;
                  }
               })
               .getArrow(projectileLevel, entity, 1.0F, 0);
            _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
            _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 9.0F, 0.0F);
            projectileLevel.addFreshEntity(_entityToSpawn);
         }

         ItemStack _ist = itemstack;
         if (entity instanceof net.minecraft.world.entity.LivingEntity _living) {
            _ist.hurtAndBreak(1, _living, net.minecraft.world.InteractionHand.MAIN_HAND);
         }
      }
   }
}
