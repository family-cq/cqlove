package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class FitMCEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      BloxysBossesMod.queueServerWork(20, () -> {
         for (int index0 = 0; index0 < 6; index0++) {
            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Items.END_CRYSTAL));
               entityToSpawn.setPickUpDelay(10);
               entityToSpawn.setUnlimitedLifetime();
               _level.addFreshEntity(entityToSpawn);
            }

            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Blocks.OBSIDIAN));
               entityToSpawn.setPickUpDelay(10);
               entityToSpawn.setUnlimitedLifetime();
               _level.addFreshEntity(entityToSpawn);
            }
         }

         if (world instanceof ServerLevel _level) {
            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)BloxysBossesModItems.END_CRYSTAL_FRAGMENT.get()));
            entityToSpawn.setPickUpDelay(5);
            entityToSpawn.setUnlimitedLifetime();
            _level.addFreshEntity(entityToSpawn);
         }

         if (world instanceof ServerLevel _level) {
            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Items.TOTEM_OF_UNDYING));
            entityToSpawn.setPickUpDelay(5);
            entityToSpawn.setUnlimitedLifetime();
            _level.addFreshEntity(entityToSpawn);
         }
      });
   }
}
