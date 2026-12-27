package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;

public class BlazingEntityEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      for (int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 4, 6); index0++) {
         if (world instanceof ServerLevel _level) {
            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)BloxysBossesModItems.BLAZING_ROD.get()));
            entityToSpawn.setPickUpDelay(10);
            entityToSpawn.setUnlimitedLifetime();
            _level.addFreshEntity(entityToSpawn);
         }
      }
   }
}
