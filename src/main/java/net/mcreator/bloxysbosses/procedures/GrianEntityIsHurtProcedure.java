package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.CobbleRangedEntity;
import net.mcreator.bloxysbosses.entity.GrianEntity;
import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class GrianEntityIsHurtProcedure {
   public static void execute(final LevelAccessor world, final double x, final double y, final double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof GrianEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     GrianEntity.DATA_attackdelay,
                     (entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_attackdelay) : 0) == 80) {
               if ((entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_cobble) : 0) == 0) {
                  if (entity instanceof GrianEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(GrianEntity.DATA_cobble, 2);
                  }

                  if (entity instanceof GrianEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(GrianEntity.DATA_attackdelay, 0);
                  }

                  if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
                     entity.lookAt(
                        Anchor.EYES,
                        new Vec3(
                           (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                           (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY() + 1.0,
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
                        _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 2.0F, 0.0F);
                        projectileLevel.addFreshEntity(_entityToSpawn);
                     }
                  }
               } else if ((entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_cobble) : 0) == 2) {
                  if (entity instanceof GrianEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(GrianEntity.DATA_attackdelay, 0);
                  }

                  (new Object() {
                        void timedLoop(int current, int total, int ticks) {
                           if (entity instanceof GrianEntity _datEntSetI) {
                              _datEntSetI.getEntityData()
                                 .set(
                                    GrianEntity.DATA_cobble,
                                    (entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_cobble) : 0) - 1
                                 );
                           }

                           if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
                              entity.lookAt(
                                 Anchor.EYES,
                                 new Vec3(
                                    (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                                    (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY() + 1.0,
                                    (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                                 )
                              );
                           }

                           Entity _shootFrom = entity;
                           Level projectileLevel = _shootFrom.level();
                           if (!projectileLevel.isClientSide()) {
                              Projectile _entityToSpawn = (new Object() {
                                    public Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
                                       AbstractArrow entityToSpawn = new CobbleRangedEntity(
                                          (EntityType<? extends CobbleRangedEntity>)BloxysBossesModEntities.COBBLE_RANGED.get(), level
                                       );
                                       entityToSpawn.setOwner(shooter);
                                       entityToSpawn.setBaseDamage(damage);
                                       net.mcreator.bloxysbosses.compat.BMCompat.setKnockback(entityToSpawn, knockback);
                                       entityToSpawn.setSilent(true);
                                       return entityToSpawn;
                                    }
                                 })
                                 .getArrow(projectileLevel, entity, 3.0F, 1);
                              _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                              _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 2.0F, 0.0F);
                              projectileLevel.addFreshEntity(_entityToSpawn);
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound(
                                    null,
                                    BlockPos.containing(x, y, z),
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.stone.place")),
                                    SoundSource.HOSTILE,
                                    1.0F,
                                    (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8)
                                 );
                              } else {
                                 _level.playLocalSound(
                                    x,
                                    y,
                                    z,
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.stone.place")),
                                    SoundSource.HOSTILE,
                                    1.0F,
                                    (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8),
                                    false
                                 );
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
                     .timedLoop(0, 2, 20);
               }
            }
         }
      }
   }
}
