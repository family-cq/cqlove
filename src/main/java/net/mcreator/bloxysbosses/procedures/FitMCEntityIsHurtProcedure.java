package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;

public class FitMCEntityIsHurtProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (Math.random() < 0.22) {
         if (world instanceof ServerLevel _level) {
            Entity entityToSpawn = EntityType.END_CRYSTAL.spawn(_level, BlockPos.containing(x, y, z - 2.0), EntitySpawnReason.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
            }
         }

         if (world instanceof ServerLevel _level) {
            Entity entityToSpawn = EntityType.END_CRYSTAL.spawn(_level, BlockPos.containing(x - 2.0, y, z), EntitySpawnReason.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
            }
         }

         if (world instanceof ServerLevel _level) {
            Entity entityToSpawn = EntityType.END_CRYSTAL.spawn(_level, BlockPos.containing(x, y, z + 2.0), EntitySpawnReason.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
            }
         }

         if (world instanceof ServerLevel _level) {
            Entity entityToSpawn = EntityType.END_CRYSTAL.spawn(_level, BlockPos.containing(x + 2.0, y, z), EntitySpawnReason.MOB_SUMMONED);
            if (entityToSpawn != null) {
               entityToSpawn.setDeltaMovement(0.0, 0.0, 0.0);
            }
         }

         BloxysBossesMod.queueServerWork(22, () -> {
            if (world instanceof Level _levelx && !_levelx.isClientSide()) {
               _levelx.explode(null, x, y, z, 2.0F, ExplosionInteraction.TNT);
            }
         });
      }
   }
}
