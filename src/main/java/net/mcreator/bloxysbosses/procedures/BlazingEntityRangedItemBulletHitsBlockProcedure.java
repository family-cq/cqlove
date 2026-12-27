package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.entity.Entity;

public class BlazingEntityRangedItemBulletHitsBlockProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.igniteForSeconds(8);
      }
   }
}
