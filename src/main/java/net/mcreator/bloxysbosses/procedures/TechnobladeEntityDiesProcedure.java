package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

public class TechnobladeEntityDiesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      BloxysBossesMod.queueServerWork(
         20,
         () -> {
            for (int index0 = 0; index0 < 15; index0++) {
               if (world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)BloxysBossesModItems.GOLDEN_PORKCHOP.get()));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            for (int index1 = 0; index1 < 8; index1++) {
               if (world instanceof ServerLevel _level) {
                  ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Items.COOKED_PORKCHOP));
                  entityToSpawn.setPickUpDelay(10);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
               entityToSpawn.setPickUpDelay(10);
               _level.addFreshEntity(entityToSpawn);
            }

            if (world instanceof ServerLevel _level) {
               ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack((ItemLike)BloxysBossesModItems.WITHERS_VEIN.get()));
               entityToSpawn.setPickUpDelay(10);
               _level.addFreshEntity(entityToSpawn);
            }

            if (!world.isClientSide() && world.getServer() != null) {
               world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technblade> Time to take on the Kingdom of God..."), false);
            }

            BloxysBossesMod.queueServerWork(
               40,
               () -> {
                  if (!world.isClientSide() && world.getServer() != null) {
                     world.getServer()
                        .getPlayerList()
                        .broadcastSystemMessage(Component.literal("<Technblade> I'll be back and I shall repay your injustice a thousand times over."), false);
                  }

                  BloxysBossesMod.queueServerWork(
                     40,
                     () -> {
                        if (!world.isClientSide() && world.getServer() != null) {
                           world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("Technoblade has offered you a duel.."), false);
                        }

                        BloxysBossesMod.queueServerWork(
                           45,
                           () -> {
                              for (int index2 = 0; index2 < 5; index2++) {
                                 if (world instanceof ServerLevel _levelx) {
                                    LightningBolt entityToSpawnx = (LightningBolt)EntityType.LIGHTNING_BOLT.create(_levelx, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                                    net.mcreator.bloxysbosses.compat.BMCompat.moveTo(entityToSpawnx, Vec3.atBottomCenterOf(BlockPos.containing(x + 2.0, y, z + 2.0)));
                                    entityToSpawnx.setVisualOnly(true);
                                    _levelx.addFreshEntity(entityToSpawnx);
                                 }
                              }

                              if (world instanceof ServerLevel _serverworld) {
                                 StructureTemplate template = _serverworld.getStructureManager()
                                    .getOrCreate(Identifier.fromNamespaceAndPath("bloxys_bosses", "heavenportalstructure"));
                                 if (template != null) {
                                    template.placeInWorld(
                                       _serverworld,
                                       BlockPos.containing(x, y, z),
                                       BlockPos.containing(x, y, z),
                                       new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false),
                                       _serverworld.getRandom(),
                                       3
                                    );
                                 }
                              }
                           }
                        );
                     }
                  );
               }
            );
         }
      );
   }
}
