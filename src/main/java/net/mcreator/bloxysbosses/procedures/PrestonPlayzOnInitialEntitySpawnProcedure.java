package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

public class PrestonPlayzOnInitialEntitySpawnProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         (entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).enchant(Enchantments.FIRE_ASPECT, 2);
      }
   }
}
