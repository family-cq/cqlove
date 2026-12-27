package net.mcreator.bloxysbosses.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class GriansFeatherItem extends Item implements ICurioItem {
   public GriansFeatherItem() {
      super(new Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "grians_feather"))).stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   }

   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.translatable("tooltip.bloxys_bosses.slot_charm").withStyle(net.minecraft.ChatFormatting.BLUE));
      list.accept(Component.translatable("tooltip.bloxys_bosses.when_equipped").withStyle(net.minecraft.ChatFormatting.GOLD));
      list.accept(Component.translatable("tooltip.bloxys_bosses.grians_feather.line1").withStyle(net.minecraft.ChatFormatting.YELLOW));
   }
}
