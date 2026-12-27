package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.PrestonPlayzEntity;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class PrestonPlayzOnEntityTickUpdateProcedure {
   public static void execute(final LevelAccessor world, final double x, final double y, final double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof PrestonPlayzEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     PrestonPlayzEntity.DATA_attackdelay,
                     (entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackdelay) : 0) == 65
               && entity instanceof LivingEntity _entity
               && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 15, 1));
            }

            if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackdelay) : 0) == 80) {
               if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackselected) : 0) == 0) {
                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackselected, 1);
                  }

                  (new Object() {
                        void timedLoop(int current, int total, int ticks) {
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
                                 public Projectile getFireball(Level level, Entity shooter) {
                                    AbstractHurtingProjectile entityToSpawn = new SmallFireball(EntityType.SMALL_FIREBALL, level);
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
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.blaze.shoot")),
                                    SoundSource.HOSTILE,
                                    1.0F,
                                    (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8)
                                 );
                              } else {
                                 _level.playLocalSound(
                                    x,
                                    y,
                                    z,
                                    (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.blaze.shoot")),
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
                     .timedLoop(0, 3, 5);
               } else if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackselected) : 0)
                  == 1) {
                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackselected, 2);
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
                        public Projectile getFireball(Level level, Entity shooter) {
                           AbstractHurtingProjectile entityToSpawn = new LargeFireball(EntityType.FIREBALL, level);
                           entityToSpawn.setOwner(shooter);
                           return entityToSpawn;
                        }
                     }).getFireball(projectileLevel, entity);
                     _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                     _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 1.5F, 0.0F);
                     projectileLevel.addFreshEntity(_entityToSpawn);
                  }

                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound(
                           null,
                           BlockPos.containing(x, y, z),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.blaze.shoot")),
                           SoundSource.HOSTILE,
                           1.5F,
                           (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8)
                        );
                     } else {
                        _level.playLocalSound(
                           x,
                           y,
                           z,
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.blaze.shoot")),
                           SoundSource.HOSTILE,
                           1.5F,
                           (float)Mth.nextDouble(RandomSource.create(), 0.5, 0.8),
                           false
                        );
                     }
                  }
               } else if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackselected) : 0)
                  == 2) {
                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof PrestonPlayzEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(PrestonPlayzEntity.DATA_attackselected, 0);
                  }

                  Entity _ent = entity;
                  if (!_ent.level().isClientSide() && _ent.level().getServer() != null) {
                     _ent.level().getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                              CommandSource.NULL,
                              _ent.position(),
                              _ent.getRotationVector(),
                              _ent.level() instanceof ServerLevel ? (ServerLevel)_ent.level() : null, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS,
                              _ent.getName().getString(),
                              _ent.getDisplayName(),
                              _ent.level().getServer(),
                              _ent
                           ),
                           "execute at @s run fill ~2 ~2 ~2 ~-2 ~-2 ~-2 fire replace minecraft:air"
                        );
                  }
               }
            }
         }

         if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() == Blocks.WATER) {
            if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackdelay) : 0) == 65
               && (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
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

            entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.DROWN)), 1.0F);
         } else if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() == Blocks.WATER) {
            if ((entity instanceof PrestonPlayzEntity _datEntI ? (Integer)_datEntI.getEntityData().get(PrestonPlayzEntity.DATA_attackdelay) : 0) == 65
               && (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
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

            entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.DROWN)), 1.0F);
         }

         if (net.mcreator.bloxysbosses.compat.BMCompat.isRaining(world) && world.canSeeSkyFromBelowWater(BlockPos.containing(x, y, z))) {
            entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.DROWN)), 1.0F);
         }
      }
   }
}
