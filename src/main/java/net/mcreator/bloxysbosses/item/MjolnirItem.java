package net.mcreator.bloxysbosses.item;

import java.util.List;
import net.mcreator.bloxysbosses.procedures.MjolnirLivingEntityIsHitWithToolProcedure;
import net.mcreator.bloxysbosses.procedures.MjolnirRightclickedProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class MjolnirItem extends AxeItem {
   private static final Tier TOOL_TIER = new Tier() {
      public int getUses() {
         return 3192;
      }

      public float getSpeed() {
         return 6.0F;
      }

      public float getAttackDamageBonus() {
         return 0.0F;
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
      }

      public int getEnchantmentValue() {
         return 16;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(
            new ItemStack[]{
               new ItemStack(Items.IRON_INGOT),
               new ItemStack(Items.GOLD_INGOT),
               new ItemStack(Items.NETHERITE_INGOT),
               new ItemStack(Items.DIAMOND),
               new ItemStack(Items.LAPIS_LAZULI),
               new ItemStack(Items.RAW_IRON),
               new ItemStack(Items.RAW_COPPER),
               new ItemStack(Items.COPPER_INGOT),
               new ItemStack(Items.REDSTONE),
               new ItemStack(Items.RAW_GOLD),
               new ItemStack(Items.GOLD_NUGGET),
               new ItemStack(Items.NETHERITE_SCRAP),
               new ItemStack(Items.EMERALD),
               new ItemStack(Items.NETHER_STAR)
            }
         );
      }
   };

   public MjolnirItem() {
      super(TOOL_TIER, new Properties().attributes(DiggerItem.createAttributes(TOOL_TIER, 10.0F, -3.2F)).fireResistant());
   }

   public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
      MjolnirLivingEntityIsHitWithToolProcedure.execute(entity.level(), entity.getX(), entity.getY(), entity.getZ(), entity);
      return retval;
   }

   public InteractionResult use(Level world, Player entity, InteractionHand hand) {
      InteractionResult<ItemStack> ar = super.use(world, entity, hand);
      MjolnirRightclickedProcedure.execute(entity, (ItemStack)ar.getObject());
      return ar;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, display, list, flag);
      list.accept(Component.literal("§6When held:"));
      list.accept(Component.literal("§e- Negates 100% of Lightning Damage"));
      list.accept(Component.literal("§e- Right-Click to Smite Thunder"));
   }
}
