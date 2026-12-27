package net.mcreator.bloxysbosses.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus = Bus.MOD)
public class BloxysBossesModTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "bloxys_bosses");

   @SubscribeEvent
   public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
      if (tabData.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
         tabData.accept(((Block)BloxysBossesModBlocks.BLAZE_ROD_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.TECHNOBLADE_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.DREAM_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.CREEPER_KING_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.PRESTONPLAYZ_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.GRIAN_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.PHILZA_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.FIT_MC_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.THOR_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.ZOMBIE_KING_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.CLOUD_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.HEAVEN_BRICKS.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.HEAVEN_PILLARS.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.BLOOD_CLOUD_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.BLOOD_HEAVEN_BRICKS.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.BLOOD_HEAVEN_PILLARS.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.HEAVEN_PORTAL_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.HEAVEN_BLOCK_PORTAL.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.BLAZING_BLOCK.get()).asItem());
         tabData.accept(((Block)BloxysBossesModBlocks.TRAVELING_ENDERMAN_BLOCK.get()).asItem());
      } else if (tabData.getTabKey() == CreativeModeTabs.COMBAT) {
         tabData.accept((ItemLike)BloxysBossesModItems.MJOLNIR.get());
      } else if (tabData.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
         tabData.accept((ItemLike)BloxysBossesModItems.BLAZING_ENTITY_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.BLAZING_POWDER.get());
         tabData.accept((ItemLike)BloxysBossesModItems.TRAVELING_ENDERMAN_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.ZOMBIE_KING_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.TECHNOBLADE_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.DREAM_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.CREEPER_KING_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.GRIAN_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.PRESTON_PLAYZ_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.PHILZA_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.FIT_MC_SPAWN_EGG.get());
         tabData.accept((ItemLike)BloxysBossesModItems.THOR_SPAWN_EGG.get());
      } else if (tabData.getTabKey() == CreativeModeTabs.INGREDIENTS) {
         tabData.accept((ItemLike)BloxysBossesModItems.BLAZING_ROD.get());
      } else if (tabData.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
         tabData.accept((ItemLike)BloxysBossesModItems.GOLDEN_PORKCHOP.get());
      } else if (tabData.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
         tabData.accept((ItemLike)BloxysBossesModItems.ENDER_RUNE.get());
         tabData.accept((ItemLike)BloxysBossesModItems.ZOMBIE_CROWN.get());
         tabData.accept((ItemLike)BloxysBossesModItems.CREEPER_RING.get());
         tabData.accept((ItemLike)BloxysBossesModItems.WITHERS_VEIN.get());
         tabData.accept((ItemLike)BloxysBossesModItems.DREAMS_MASK.get());
         tabData.accept((ItemLike)BloxysBossesModItems.GRIANS_FEATHER.get());
         tabData.accept((ItemLike)BloxysBossesModItems.PRESTONS_FIRE_ESSENCE.get());
         tabData.accept((ItemLike)BloxysBossesModItems.CHARM_OF_UNDYING.get());
         tabData.accept((ItemLike)BloxysBossesModItems.END_CRYSTAL_FRAGMENT.get());
      }
   }
}
