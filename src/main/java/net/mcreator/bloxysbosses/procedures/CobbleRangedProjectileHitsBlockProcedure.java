package net.mcreator.bloxysbosses.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class CobbleRangedProjectileHitsBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world.isEmptyBlock(BlockPos.containing(x, y + 1.0, z))) {
         world.setBlock(BlockPos.containing(x, y + 1.0, z), Blocks.COBBLESTONE.defaultBlockState(), 3);
      }
   }
}
