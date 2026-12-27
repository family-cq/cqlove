package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.CreeperKingEntity;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class CreeperKingOnEntityTickUpdateProcedure {
   public static void execute(final LevelAccessor world, final double x, final double y, final double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof CreeperKingEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     CreeperKingEntity.DATA_attackdelay,
                     (entity instanceof CreeperKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(CreeperKingEntity.DATA_attackdelay) : 0) + 1
                  );
            }

            if ((entity instanceof CreeperKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(CreeperKingEntity.DATA_attackdelay) : 0) == 100) {
               if ((entity instanceof CreeperKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(CreeperKingEntity.DATA_attackselected) : 0) == 0) {
                  if (entity instanceof CreeperKingEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(CreeperKingEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof CreeperKingEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(CreeperKingEntity.DATA_attackselected, 1);
                  }

                  if (world.canSeeSkyFromBelowWater(
                     BlockPos.containing(
                        (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                        (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                        (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                     )
                  )) {
                     (new Object() {
                           void timedLoop(int current, int total, int ticks) {
                              if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player && world instanceof ServerLevel _level) {
                                 _level.getServer()
                                    .getCommands()
                                    .performPrefixedCommand(
                                       new CommandSourceStack(
                                             CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null
                                          )
                                          .withSuppressedOutput(),
                                       "execute at "
                                          + (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getStringUUID()
                                          + " run summon tnt ~ 385 ~ {Motion:[0d,-8d],fuse:100}"
                                    );
                              }

                              int tick2 = ticks;
                              BloxysBossesMod.queueServerWork(tick2, () -> {
                                 if (total > current + 1) {
                                    this.timedLoop(current + 1, total, tick2);
                                 }
                              });
                           }
                        })
                        .timedLoop(0, 3, 20);
                  } else if (world instanceof ServerLevel _level) {
                     _level.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "summon creeper ~ ~ ~ {ExplosionRadius:2,Health:5,Attributes:[{Name:\"generic.scale\",Base:0.5f},{Name:\"generic.movement_speed\",Base:0.4f},{Name:\"generic.step_height\",Base:1.6f},{Name:\"generic.max_health\",Base:5f}],fuse:5}"
                        );
                  }
               } else if ((entity instanceof CreeperKingEntity _datEntI ? (Integer)_datEntI.getEntityData().get(CreeperKingEntity.DATA_attackselected) : 0)
                  == 1) {
                  if (entity instanceof CreeperKingEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(CreeperKingEntity.DATA_attackdelay, 0);
                  }

                  if (entity instanceof CreeperKingEntity _datEntSetI) {
                     _datEntSetI.getEntityData().set(CreeperKingEntity.DATA_attackselected, 0);
                  }

                  for (int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 2, 3); index0++) {
                     if (world instanceof ServerLevel _level) {
                        _level.getServer()
                           .getCommands()
                           .performPrefixedCommand(
                              new CommandSourceStack(
                                    CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null
                                 )
                                 .withSuppressedOutput(),
                              "summon creeper ~ ~ ~ {ExplosionRadius:2,Health:5,Attributes:[{Name:\"generic.scale\",Base:0.5f},{Name:\"generic.movement_speed\",Base:0.4f},{Name:\"generic.step_height\",Base:1.6f},{Name:\"generic.max_health\",Base:5f}],fuse:5}"
                           );
                     }
                  }
               }
            }
         }
      }
   }
}
