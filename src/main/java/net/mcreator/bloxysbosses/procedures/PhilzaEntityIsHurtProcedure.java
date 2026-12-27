package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

public class PhilzaEntityIsHurtProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (Math.random() < 0.7) {
            Entity _shootFrom = entity;
            Level projectileLevel = _shootFrom.level();
            if (!projectileLevel.isClientSide()) {
               Projectile _entityToSpawn = (new Object() {
                  public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                     AbstractArrow entityToSpawn = new Arrow(EntityType.ARROW, level);
                     entityToSpawn.setOwner(shooter);
                     entityToSpawn.setBaseDamage(damage);
                     net.mcreator.bloxysbosses.compat.BMCompat.setKnockback(entityToSpawn, knockback);
                     entityToSpawn.setCritArrow(true);
                     return entityToSpawn;
                  }
               }).getArrow(projectileLevel, entity, 3.0F, 1);
               _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
               _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 1.5F, 0.0F);
               projectileLevel.addFreshEntity(_entityToSpawn);
            }
         }
      }
   }
}
