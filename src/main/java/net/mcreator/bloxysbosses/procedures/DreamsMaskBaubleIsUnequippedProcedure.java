package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = "bloxys_bosses")
public class DreamsMaskBaubleIsUnequippedProcedure {
   @SubscribeEvent
   public static void onBlockBreaking(BreakSpeed event) {
      if (!event.getPosition().isEmpty()) {
         execute(event, event.getEntity(), event.getNewSpeed());
      }
   }

   public static void execute(Entity entity, double breakSpeed) {
      execute(null, entity, breakSpeed);
   }

   private static void execute(@Nullable Event event, Entity entity, double breakSpeed) {
      if (entity != null) {
         if (entity instanceof LivingEntity lv
            && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.DREAMS_MASK.get())).orElse(false)
            && event instanceof BreakSpeed _speed) {
            _speed.setNewSpeed((float)(breakSpeed * 2.0));
         }
      }
   }
}
