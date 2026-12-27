package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

public class PrestonPlayzOnInitialEntitySpawnProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         net.mcreator.bloxysbosses.compat.BMCompat.enchant(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY, Enchantments.FIRE_ASPECT, 2);
      }
   }
}
