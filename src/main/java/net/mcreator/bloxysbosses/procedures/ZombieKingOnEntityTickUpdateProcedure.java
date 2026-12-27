package net.mcreator.bloxysbosses.procedures;

import java.util.Comparator;
import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.ZombieKingEntity;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ZombieKingOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof ZombieKingEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     ZombieKingEntity.DATA_attackdelay,
                     (entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_attackdelay) : 0) == 50) {
               entity.lookAt(
                  Anchor.EYES,
                  new Vec3(
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                  )
               );
               if (entity instanceof Mob _entity) {
                  _entity.getNavigation().stop();
               }

               entity.setDeltaMovement(
                  new Vec3(
                     entity.getDeltaMovement().x() * 2.5 + entity.getLookAngle().x * 1.75,
                     entity.getDeltaMovement().y() + 0.55 + entity.getLookAngle().y * 0.15,
                     entity.getDeltaMovement().z() * 2.5 + entity.getLookAngle().z * 1.75
                  )
               );
               BloxysBossesMod.queueServerWork(
                  2,
                  () -> {
                     if ((entity instanceof Mob _mobEntxxxx ? _mobEntxxxx.getTarget() : null) instanceof Player && entity instanceof Mob _entityx) {
                        _entityx.getNavigation()
                           .moveTo(
                              (entity instanceof Mob _mobEntxxx ? _mobEntxxx.getTarget() : null).getX(),
                              (entity instanceof Mob _mobEntxx ? _mobEntxx.getTarget() : null).getY(),
                              (entity instanceof Mob _mobEntx ? _mobEntx.getTarget() : null).getZ(),
                              2.0
                           );
                     }
                  }
               );
            } else if ((entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_attackdelay) : 0) == 120) {
               if (entity instanceof ZombieKingEntity _datEntSetI) {
                  _datEntSetI.getEntityData().set(ZombieKingEntity.DATA_attackdelay, 0);
               }

               if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
                  Vec3 _center = new Vec3(x, y, z);

                  for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12.0), e -> true)
                     .stream()
                     .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                     .toList()) {
                     if (entityiterator.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)) {
                        if (entityiterator instanceof Mob _entity && (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof LivingEntity _ent) {
                           _entity.setTarget(_ent);
                        }

                        if (entityiterator instanceof Mob _entity) {
                           _entity.getNavigation()
                              .moveTo(
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ(),
                                 2.0
                              );
                        }
                     }
                  }
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 150.0F
            && (entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_zombiespawn) : 0) == 0) {
            if (entity instanceof ZombieKingEntity _datEntSetI) {
               _datEntSetI.getEntityData().set(ZombieKingEntity.DATA_zombiespawn, 2);
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z + 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x + 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z - 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x - 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 100.0F
            && (entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_zombiespawn) : 0) == 2) {
            if (entity instanceof ZombieKingEntity _datEntSetI) {
               _datEntSetI.getEntityData().set(ZombieKingEntity.DATA_zombiespawn, 4);
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z + 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x + 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z - 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x - 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 50.0F
            && (entity instanceof ZombieKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(ZombieKingEntity.DATA_zombiespawn) : 0) == 4) {
            if (entity instanceof ZombieKingEntity _datEntSetI) {
               _datEntSetI.getEntityData().set(ZombieKingEntity.DATA_zombiespawn, 5);
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z + 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x + 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x, y, z - 0.5), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }

            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = EntityType.ZOMBIE.spawn(_level, BlockPos.containing(x - 0.5, y, z), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }
         }
      }
   }
}
