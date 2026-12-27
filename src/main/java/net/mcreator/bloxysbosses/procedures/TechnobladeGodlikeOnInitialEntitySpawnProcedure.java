package net.mcreator.bloxysbosses.procedures;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class TechnobladeGodlikeOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world instanceof ServerLevel _level) {
         _level.getServer()
            .getCommands()
            .performPrefixedCommand(
               new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                  .withSuppressedOutput(),
               "attribute @e[type=bloxys_bosses:technoblade_godlike,limit=1] minecraft:generic.movement_speed base set 0.33"
            );
      }

      if (world instanceof ServerLevel _level) {
         _level.getServer()
            .getCommands()
            .performPrefixedCommand(
               new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                  .withSuppressedOutput(),
               "attribute @e[type=bloxys_bosses:technoblade_godlike,limit=1] minecraft:generic.flying_speed base set 2.2"
            );
      }

      if (world instanceof ServerLevel _level) {
         _level.getServer()
            .getCommands()
            .performPrefixedCommand(
               new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                  .withSuppressedOutput(),
               "attribute @e[type=bloxys_bosses:technoblade_godlike,limit=1] forge:entity_gravity base set 0"
            );
      }
   }
}
