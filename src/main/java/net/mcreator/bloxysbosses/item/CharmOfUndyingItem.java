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

public class CharmOfUndyingItem extends Item implements ICurioItem {
   public CharmOfUndyingItem() {
      super(new Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "charm_of_undying"))).stacksTo(1).fireResistant().rarity(Rarity.EPIC));
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.literal("§6When equipped:"));
      list.accept(Component.literal("§e- When Totem of Undying is used"));
      list.accept(Component.literal("§e - Resistance for 22s"));
      list.accept(Component.literal("§e - Invincibility for 12s"));
      list.accept(Component.literal("§e - Strength II for 12s"));
      list.accept(Component.literal("§e - Fully Healed"));
   }
}
