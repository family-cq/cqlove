package net.mcreator.bloxysbosses.init;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

@EventBusSubscriber(modid = "bloxys_bosses")
public class BloxysBossesModFuels {
   @SubscribeEvent
   public static void furnaceFuelBurnTimeEvent(FurnaceFuelBurnTimeEvent event) {
      ItemStack itemstack = event.getItemStack();
      if (itemstack.getItem() == BloxysBossesModItems.BLAZING_ROD.get()) {
         event.setBurnTime(8800);
      } else if (itemstack.getItem() == BloxysBossesModItems.BLAZING_POWDER.get()) {
         event.setBurnTime(8400);
      }
   }
}
