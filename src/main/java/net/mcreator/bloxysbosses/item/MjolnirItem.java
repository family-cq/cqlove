package net.mcreator.bloxysbosses.item;

import net.mcreator.bloxysbosses.procedures.MjolnirLivingEntityIsHitWithToolProcedure;
import net.mcreator.bloxysbosses.procedures.MjolnirRightclickedProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class MjolnirItem extends AxeItem {
   private static final ToolMaterial TOOL_TIER = new ToolMaterial(
      BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3192, 6.0F, 0.0F, 16, ItemTags.DIAMOND_TOOL_MATERIALS
   );

   public MjolnirItem() {
      super(TOOL_TIER, 10.0F, -3.2F, new Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "mjolnir"))).fireResistant());
   }

   @Override
   public void hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      super.hurtEnemy(itemstack, entity, sourceentity);
      MjolnirLivingEntityIsHitWithToolProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
   }

   @Override
   public InteractionResult use(Level world, Player entity, InteractionHand hand) {
      InteractionResult ar = super.use(world, entity, hand);
      MjolnirRightclickedProcedure.execute(entity, entity.getItemInHand(hand));
      return ar;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.literal("§6When held:"));
      list.accept(Component.literal("§e- Negates 100% of Lightning Damage"));
      list.accept(Component.literal("§e- Right-Click to Smite Thunder"));
   }
}
