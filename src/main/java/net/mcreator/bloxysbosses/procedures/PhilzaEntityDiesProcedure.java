package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;

public class PhilzaEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world instanceof ServerLevel _level) {
         ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Items.TOTEM_OF_UNDYING));
         entityToSpawn.setPickUpDelay(4);
         entityToSpawn.setUnlimitedLifetime();
         _level.addFreshEntity(entityToSpawn);
      }

      if (world instanceof ServerLevel _level) {
         ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)BloxysBossesModItems.CHARM_OF_UNDYING.get()));
         entityToSpawn.setPickUpDelay(4);
         entityToSpawn.setUnlimitedLifetime();
         _level.addFreshEntity(entityToSpawn);
      }
   }
}
