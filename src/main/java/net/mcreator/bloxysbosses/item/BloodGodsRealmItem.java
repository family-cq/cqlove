package net.mcreator.bloxysbosses.item;

import net.mcreator.bloxysbosses.block.BloodGodsRealmPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BloodGodsRealmItem extends Item {
   public BloodGodsRealmItem() {
      super(new Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "blood_gods_realm"))).rarity(Rarity.COMMON).durability(64));
   }

   public InteractionResult useOn(UseOnContext context) {
      Player entity = context.getPlayer();
      BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
      ItemStack itemstack = context.getItemInHand();
      Level world = context.getLevel();
      if (!entity.mayUseItemAt(pos, context.getClickedFace(), itemstack)) {
         return InteractionResult.FAIL;
      }

      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      boolean success = false;
      if (world.isEmptyBlock(pos)) {
         BloodGodsRealmPortalBlock.portalSpawn(world, pos);
         itemstack.hurtAndBreak(1, entity, context.getHand());
         success = true;
      }

      return success ? InteractionResult.SUCCESS : InteractionResult.FAIL;
   }
}
