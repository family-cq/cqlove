package net.mcreator.bloxysbosses.procedures;

import java.util.Comparator;
import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.FitMCEntity;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FitMCOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof FitMCEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     FitMCEntity.DATA_attackdelay,
                     (entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) == 60) {
               (new Object() {
                     void timedLoop(int current, int total, int ticks) {
                        if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
                           entity.lookAt(
                              Anchor.EYES,
                              new Vec3(
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY() + 1.5,
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                              )
                           );
                           Entity _shootFrom = entity;
                           Level projectileLevel = _shootFrom.level();
                           if (!projectileLevel.isClientSide()) {
                              Projectile _entityToSpawn = (new Object() {
                                 public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                                    AbstractArrow entityToSpawn = new Arrow(EntityType.ARROW, level);
                                    entityToSpawn.setOwner(shooter);
                                    entityToSpawn.setBaseDamage(damage);
                                    net.mcreator.bloxysbosses.compat.BMCompat.setKnockback(entityToSpawn, knockback);
                                    return entityToSpawn;
                                 }
                              }).getArrow(projectileLevel, entity, 2.0F, 1);
                              _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                              _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 2.0F, 0.0F);
                              projectileLevel.addFreshEntity(_entityToSpawn);
                           }
                        }

                        int tick2 = ticks;
                        BloxysBossesMod.queueServerWork(tick2, () -> {
                           if (total > current + 1) {
                              this.timedLoop(current + 1, total, tick2);
                           }
                        });
                     }
                  })
                  .timedLoop(0, 3, 4);
            }

            if ((entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) == 140) {
               entity.lookAt(
                  Anchor.EYES,
                  new Vec3(
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY() + 0.25,
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                  )
               );
               Entity _shootFrom = entity;
               Level projectileLevel = _shootFrom.level();
               if (!projectileLevel.isClientSide()) {
                  Projectile _entityToSpawn = (new Object() {
                     public Projectile getProjectile(Level level, Entity shooter) {
                        Projectile entityToSpawn = new ThrownEnderpearl(EntityType.ENDER_PEARL, level);
                        entityToSpawn.setOwner(shooter);
                        return entityToSpawn;
                     }
                  }).getProjectile(projectileLevel, entity);
                  _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                  _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 4.0F, 0.0F);
                  projectileLevel.addFreshEntity(_entityToSpawn);
               }
            }

            if ((entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) == 210
               && entity instanceof LivingEntity _entity
               && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0));
            }

            if ((entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) == 230
               && world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.END_CRYSTAL.spawn(_level, BlockPos.containing(x, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
               }
            }

            if ((entity instanceof FitMCEntity _datEntI ? (Integer)_datEntI.getEntityData().get(FitMCEntity.DATA_attackdelay) : 0) > 245) {
               if (entity instanceof FitMCEntity _datEntSetI) {
                  _datEntSetI.getEntityData().set(FitMCEntity.DATA_attackdelay, 0);
               }

               Vec3 _center = new Vec3(x, y, z);

               for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
                  .stream()
                  .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                  .toList()) {
                  if (entityiterator instanceof EndCrystal && world instanceof Level _level && !_level.isClientSide()) {
                     _level.explode(null, entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), 3.0F, ExplosionInteraction.MOB);
                  }

                  if (entityiterator instanceof Player) {
                     entityiterator.setDeltaMovement(
                        new Vec3(entityiterator.getDeltaMovement().x(), entityiterator.getDeltaMovement().y() + 1.0, entityiterator.getDeltaMovement().z())
                     );
                  }
               }
            }
         }
      }
   }
}
