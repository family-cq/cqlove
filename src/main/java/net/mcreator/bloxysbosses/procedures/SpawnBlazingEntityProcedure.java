package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class SpawnBlazingEntityProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world.getBlockState(BlockPos.containing(x, y - 1.0, z)).getBlock() == Blocks.NETHERRACK && world instanceof ServerLevel _level) {
         Entity entityToSpawn = ((EntityType)BloxysBossesModEntities.BLAZING_ENTITY.get())
            .spawn(_level, BlockPos.containing(x, y + 3.0, z), EntitySpawnReason.MOB_SUMMONED);
         if (entityToSpawn != null) {
            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
         }
      }
   }
}
