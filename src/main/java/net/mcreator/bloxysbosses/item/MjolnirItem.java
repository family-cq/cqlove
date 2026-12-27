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

public class MjolnirItem extends AxeItem implements com.cqgzs.cqlove.item.MagicPowerItem, com.cqgzs.cqlove.item.ElementalWeaponItem {
   /** 魔力值（魔法攻击力）：走 cqlove 统一手持魔力值 API，与法杖同口径计入魔法伤害 */
   public static final int MAGIC_POWER = 11;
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
   public int magicPower() {
      return MAGIC_POWER;
   }

   /** 左手近战 / 右键雷锤投射物的伤害都转为雷元素魔法伤害（见 ElementalWeaponMagic） */
   @Override
   public com.cqgzs.cqlove.magic.MagicElement attackElement() {
      return com.cqgzs.cqlove.magic.MagicElement.THUNDER;
   }

   @Override
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.translatable("tooltip.bloxys_bosses.when_held").withStyle(net.minecraft.ChatFormatting.GOLD));
      list.accept(Component.literal("魔力值 +" + MAGIC_POWER).withStyle(net.minecraft.ChatFormatting.AQUA));
      list.accept(Component.translatable("tooltip.bloxys_bosses.mjolnir.line1").withStyle(net.minecraft.ChatFormatting.YELLOW));
      list.accept(Component.translatable("tooltip.bloxys_bosses.mjolnir.line2").withStyle(net.minecraft.ChatFormatting.YELLOW));
      list.accept(Component.translatable("tooltip.bloxys_bosses.mjolnir.line3").withStyle(net.minecraft.ChatFormatting.YELLOW));
   }
}
