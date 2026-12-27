package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class ThorEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      if (sourceentity != null) {
         for (int index0 = 0; index0 < 4; index0++) {
            if (world instanceof ServerLevel _level) {
               LightningBolt entityToSpawn = (LightningBolt)EntityType.LIGHTNING_BOLT.create(_level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
               net.mcreator.bloxysbosses.compat.BMCompat.moveTo(entityToSpawn, Vec3.atBottomCenterOf(BlockPos.containing(x, y, z)));
               entityToSpawn.setVisualOnly(true);
               _level.addFreshEntity(entityToSpawn);
            }
         }

         BloxysBossesMod.queueServerWork(
            40,
            () -> {
               if (world instanceof ServerLevel _levelx) {
                  ItemEntity entityToSpawnx = new ItemEntity(
                     _levelx, sourceentity.getX(), sourceentity.getY(), sourceentity.getZ(), new ItemStack((ItemLike)BloxysBossesModItems.MJOLNIR.get())
                  );
                  entityToSpawnx.setPickUpDelay(10);
                  entityToSpawnx.setUnlimitedLifetime();
                  _levelx.addFreshEntity(entityToSpawnx);
               }
            }
         );
      }
   }
}
