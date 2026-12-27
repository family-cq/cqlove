package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.MjolnirRangedProjectileEntity;
import net.mcreator.bloxysbosses.entity.ThorEntity;
import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class ThorOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof ThorEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     ThorEntity.DATA_attackdelay,
                     (entity instanceof ThorEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ThorEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof ThorEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ThorEntity.DATA_attackdelay) : 0) == 60) {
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

            if ((entity instanceof ThorEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ThorEntity.DATA_attackdelay) : 0) == 100) {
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
                                 .getArrow(projectileLevel, entity, 5.0F, 1);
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
                  .timedLoop(0, 3, 30);
            }

            if ((entity instanceof ThorEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ThorEntity.DATA_attackdelay) : 0) == 220) {
               if (entity instanceof Mob _entity) {
                  _entity.getNavigation().stop();
               }

               entity.lookAt(
                  Anchor.EYES,
                  new Vec3(
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                  )
               );
               entity.setDeltaMovement(
                  new Vec3(
                     entity.getDeltaMovement().x() * 2.5 + entity.getLookAngle().x * 1.75,
                     entity.getDeltaMovement().y() + 0.5 + entity.getLookAngle().y * 0.25,
                     entity.getDeltaMovement().z() * 2.5 + entity.getLookAngle().z * 1.75
                  )
               );
            }

            if ((entity instanceof ThorEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ThorEntity.DATA_attackdelay) : 0) == 280) {
               if (entity instanceof ThorEntity _datEntSetI) {
                  _datEntSetI.getEntityData().set(ThorEntity.DATA_attackdelay, 0);
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound(
                        null,
                        BlockPos.containing(x, y, z),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.splash_potion.break")),
                        SoundSource.HOSTILE,
                        0.5F,
                        1.0F
                     );
                  } else {
                     _level.playLocalSound(
                        x,
                        y,
                        z,
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.splash_potion.break")),
                        SoundSource.HOSTILE,
                        0.5F,
                        1.0F,
                        false
                     );
                  }
               }

               if (Math.random() < 0.77) {
                  if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 120, 0));
                  }
               } else if (Math.random() < 0.66) {
                  if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 120, 0));
                  }
               } else if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
               }
            }
         }
      }
   }
}
