package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.TravelingEndermanEntity;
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
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class EnderPhantomOnEntityTickUpdateProcedure {
   public static void execute(final LevelAccessor world, final double x, final double y, final double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof TravelingEndermanEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     TravelingEndermanEntity.DATA_attackdelay,
                     (entity instanceof TravelingEndermanEntity _datEntI ? (Integer)_datEntI.getEntityData().get(TravelingEndermanEntity.DATA_attackdelay) : 0)
                        + 1
                  );
            }

            if ((entity instanceof TravelingEndermanEntity _datEntI ? (Integer)_datEntI.getEntityData().get(TravelingEndermanEntity.DATA_attackdelay) : 0)
               == 80) {
               if ((entity instanceof TravelingEndermanEntity _datEntI ? (Integer)_datEntI.getEntityData().get(TravelingEndermanEntity.DATA_attackselected) : 0)
                  == 0) {
                  if (entity instanceof TravelingEndermanEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(TravelingEndermanEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof TravelingEndermanEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(TravelingEndermanEntity.DATA_attackselected, 1);
                  }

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
                           }

                           Entity _shootFrom = entity;
                           Level projectileLevel = _shootFrom.level();
                           if (!projectileLevel.isClientSide()) {
                              Projectile _entityToSpawn = (new Object() {
                                 public Projectile getFireball(Level level, Entity shooter) {
                                    AbstractHurtingProjectile entityToSpawn = new WitherSkull(EntityType.WITHER_SKULL, level);
                                    entityToSpawn.setOwner(shooter);
                                    return entityToSpawn;
                                 }
                              }).getFireball(projectileLevel, entity);
                              _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                              _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 2.0F, 0.0F);
                              projectileLevel.addFreshEntity(_entityToSpawn);
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound(
                                    null,
                                    BlockPos.containing(x, y, z),
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.wither.shoot")),
                                    SoundSource.HOSTILE,
                                    1.0F,
                                    (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8)
                                 );
                              } else {
                                 _level.playLocalSound(
                                    x,
                                    y,
                                    z,
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.wither.shoot")),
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
                     .timedLoop(0, 3, 6);
               } else if ((
                     entity instanceof TravelingEndermanEntity _datEntI
                        ? (Integer)_datEntI.getEntityData().get(TravelingEndermanEntity.DATA_attackselected)
                        : 0
                  )
                  == 1) {
                  if (entity instanceof TravelingEndermanEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(TravelingEndermanEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof TravelingEndermanEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(TravelingEndermanEntity.DATA_attackselected, 0);
                  }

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
                           }

                           Entity _shootFrom = entity;
                           Level projectileLevel = _shootFrom.level();
                           if (!projectileLevel.isClientSide()) {
                              Projectile _entityToSpawn = (new Object() {
                                 public Projectile getFireball(Level level, Entity shooter) {
                                    AbstractHurtingProjectile entityToSpawn = new DragonFireball(EntityType.DRAGON_FIREBALL, level);
                                    entityToSpawn.setOwner(shooter);
                                    return entityToSpawn;
                                 }
                              }).getFireball(projectileLevel, entity);
                              _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                              _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 2.0F, 0.0F);
                              projectileLevel.addFreshEntity(_entityToSpawn);
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound(
                                    null,
                                    BlockPos.containing(x, y, z),
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.ender_dragon.shoot")),
                                    SoundSource.HOSTILE,
                                    1.5F,
                                    (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8)
                                 );
                              } else {
                                 _level.playLocalSound(
                                    x,
                                    y,
                                    z,
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.ender_dragon.shoot")),
                                    SoundSource.HOSTILE,
                                    1.5F,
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
                     .timedLoop(0, 2, 35);
               }
            }
         }
      }
   }
}
