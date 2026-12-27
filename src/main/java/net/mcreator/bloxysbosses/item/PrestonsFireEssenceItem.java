package net.mcreator.bloxysbosses.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class PrestonsFireEssenceItem extends Item implements ICurioItem {
   public PrestonsFireEssenceItem() {
      super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.literal("§6When equipped:"));
      list.accept(Component.literal("§e- Negates 100% of ON-FIRE Damage"));
      list.accept(Component.literal("§e- Always Fire Aspect"));
   }
}
