package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.mcreator.bloxysbosses.network.BloxysBossesModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class BloodGodsRealmPlayerEntersDimensionProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (BloxysBossesModVariables.WorldVariables.get(world).blooddimensionstates == 0.0) {
            if (world instanceof ServerLevel _serverworld) {
               StructureTemplate template = _serverworld.getStructureManager().getOrCreate(Identifier.fromNamespaceAndPath("bloxys_bosses", "technobladescastle"));
               if (template != null) {
                  template.placeInWorld(
                     _serverworld,
                     new BlockPos(0, 32, 0),
                     new BlockPos(0, 32, 0),
                     new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false),
                     _serverworld.getRandom(),
                     3
                  );
               }
            }

            world.setBlock(new BlockPos(96, 95, 96), Blocks.AIR.defaultBlockState(), 3);
            if (world instanceof ServerLevel _level) {
               Entity entityToSpawn = ((EntityType)BloxysBossesModEntities.TECHNOBLADE_GODLIKE.get())
                  .spawn(_level, new BlockPos(48, 69, 48), EntitySpawnReason.MOB_SUMMONED);
               if (entityToSpawn != null) {
                  entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
               }
            }

            Entity _ent = entity;
            _ent.teleportTo(48.5, 67.0, 4.5);
            if (_ent instanceof ServerPlayer _serverPlayer) {
               _serverPlayer.connection.teleport(48.5, 67.0, 4.5, _ent.getYRot(), _ent.getXRot());
            }

            for (int index0 = 0; index0 < 4; index0++) {
               BloxysBossesMod.queueServerWork(10, () -> {
                  Entity _entx = entity;
                  _entx.teleportTo(48.5, 67.0, 4.5);
                  if (_entx instanceof ServerPlayer _serverPlayerx) {
                     _serverPlayerx.connection.teleport(48.5, 67.0, 4.5, _entx.getYRot(), _entx.getXRot());
                  }

                  entity.fallDistance = 0.0F;
               });
               BloxysBossesModVariables.WorldVariables.get(world).blooddimensionstates = 1.0;
               BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
            }
         } else if (BloxysBossesModVariables.WorldVariables.get(world).blooddimensionstates == 1.0) {
            Entity _ent = entity;
            _ent.teleportTo(48.5, 67.0, 4.5);
            if (_ent instanceof ServerPlayer _serverPlayer) {
               _serverPlayer.connection.teleport(48.5, 67.0, 4.5, _ent.getYRot(), _ent.getXRot());
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "teleport @e[type=bloxys_bosses:technoblade_godlike] 48.5 69 48.50"
                  );
            }
         }
      }
   }
}
