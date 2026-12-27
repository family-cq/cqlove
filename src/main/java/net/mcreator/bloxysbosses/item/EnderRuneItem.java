package net.mcreator.bloxysbosses.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.EnderMan;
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

public class EnderRuneItem extends Item implements ICurioItem {
   public EnderRuneItem() {
      super(new Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "ender_rune"))).stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   }

   public boolean isEnderMask(SlotContext slotContext, EnderMan enderMan, ItemStack stack) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.literal("§6When equipped:"));
      list.accept(Component.literal("§e- Negates 50% of Magic Damage"));
      list.accept(Component.literal("§e- Look at Endermen without angering them"));
   }
}
