package net.mcreator.bloxysbosses.item;

import java.util.List;
import net.mcreator.bloxysbosses.procedures.EndCrystalFragmentWhileBaubleIsEquippedTickProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class EndCrystalFragmentItem extends Item implements ICurioItem {
   public EndCrystalFragmentItem() {
      super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, list, flag);
      list.add(Component.literal("§6When equipped:"));
      list.add(Component.literal("§e- Negates 100% of Elytra Kinetic Energy damage"));
      list.add(Component.literal("§e- End Crystals heal you like the Ender Dragon"));
   }

   public void curioTick(SlotContext slotContext, ItemStack stack) {
      EndCrystalFragmentWhileBaubleIsEquippedTickProcedure.execute(
         slotContext.entity().level(), slotContext.entity().getX(), slotContext.entity().getY(), slotContext.entity().getZ(), slotContext.entity()
      );
   }
}
