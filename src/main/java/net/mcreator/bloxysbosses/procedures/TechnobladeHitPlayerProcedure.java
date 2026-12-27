package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.mcreator.bloxysbosses.entity.TechnobladeGodlikeEntity;
import net.mcreator.bloxysbosses.network.BloxysBossesModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = "bloxys_bosses")
public class TechnobladeHitPlayerProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingIncomingDamageEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity(), event.getSource().getEntity());
      }
   }

   public static void execute(LevelAccessor world, Entity entity, Entity sourceentity) {
      execute(null, world, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (entity instanceof Player && sourceentity instanceof TechnobladeGodlikeEntity) {
            entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * -4.0, 1.0, entity.getLookAngle().z * -4.0));
            entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC)), 6.0F);
            if (Math.random() < 0.5) {
               if (world instanceof ServerLevel _level) {
                  LightningBolt entityToSpawn = (LightningBolt)EntityType.LIGHTNING_BOLT.create(_level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                  net.mcreator.bloxysbosses.compat.BMCompat.moveTo(entityToSpawn, Vec3.atBottomCenterOf(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ())));
                  entityToSpawn.setVisualOnly(true);
                  _level.addFreshEntity(entityToSpawn);
               }

               entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC)), 4.0F);
            }

            if (BloxysBossesModVariables.WorldVariables.get(world).technosstate == 44.0) {
               if (world instanceof ServerLevel _level) {
                  LightningBolt entityToSpawn = (LightningBolt)EntityType.LIGHTNING_BOLT.create(_level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                  net.mcreator.bloxysbosses.compat.BMCompat.moveTo(entityToSpawn, Vec3.atBottomCenterOf(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ())));
                  entityToSpawn.setVisualOnly(true);
                  _level.addFreshEntity(entityToSpawn);
               }

               entity.hurt(new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.GENERIC)), 3.0F);
            }
         } else if (sourceentity instanceof Player && entity instanceof TechnobladeGodlikeEntity) {
            if (!new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.ARROW), sourceentity)
                  .is(DamageTypes.ARROW)
               && !new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.ARROW), sourceentity)
                  .is(DamageTypes.TRIDENT)) {
               if (world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(entity.getX(), entity.getY(), entity.getZ()), 12.0, 12.0, 12.0), e -> true)
                     .isEmpty()
                  && Math.random() < 0.77) {
                  Entity _ent = entity;
                  _ent.teleportTo(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ());
                  if (_ent instanceof ServerPlayer _serverPlayer) {
                     _serverPlayer.connection.teleport(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ(), _ent.getYRot(), _ent.getXRot());
                  }
               }
            } else if (Math.random() < 0.7) {
               Entity _ent = entity;
               _ent.teleportTo(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ());
               if (_ent instanceof ServerPlayer _serverPlayer) {
                  _serverPlayer.connection.teleport(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ(), _ent.getYRot(), _ent.getXRot());
               }
            }
         }
      }
   }
}
