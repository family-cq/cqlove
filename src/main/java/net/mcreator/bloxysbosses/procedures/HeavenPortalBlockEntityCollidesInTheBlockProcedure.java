package net.mcreator.bloxysbosses.procedures;

import java.util.Set;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;

public class HeavenPortalBlockEntityCollidesInTheBlockProcedure {
   public static void execute(Entity entity) {
      if (entity == null) {
         return;
      }

      if (entity.level().dimension() == ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm"))) {
         // 血神领域内走进天堂传送门 → 返回主世界（重生点未设置时回主世界世界出生点）
         if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
            ServerLevel overworld = player.level().getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) {
               // 26.1.2: getRespawnConfig() 在玩家未设置重生点（没睡过床）时为 null，需判空并回退到世界出生点
               LevelData.RespawnData target = null;
               ServerPlayer.RespawnConfig respawnConfig = player.getRespawnConfig();
               if (respawnConfig != null && respawnConfig.respawnData() != null) {
                  LevelData.RespawnData rd = respawnConfig.respawnData();
                  GlobalPos gp = rd.globalPos();
                  if (gp != null && Level.OVERWORLD.equals(rd.dimension()) && rd.pos() != null) {
                     target = rd;
                  }
               }
               if (target == null) {
                  target = overworld.getRespawnData();
               }

               BlockPos pos = target.pos();
               double x = pos.getX() + 0.5;
               double y = pos.getY();
               double z = pos.getZ() + 0.5;

               player.setPortalCooldown();
               player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0F));
               player.teleportTo(overworld, x, y, z, Set.of(), player.getYRot(), player.getXRot(), true);
               player.connection.send(new ClientboundPlayerAbilitiesPacket(player.getAbilities()));

               for (MobEffectInstance effectinstance : player.getActiveEffects()) {
                  player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effectinstance, false));
               }

               player.connection.send(new ClientboundLevelEventPacket(1032, BlockPos.ZERO, 0, false));
            }
         }
      } else {
         // 其它维度（含主世界）走进天堂传送门 → 传送到血神领域
         Entity _ent = entity;
         if (!_ent.level().isClientSide() && _ent.level().getServer() != null) {
            _ent.level().getServer()
               .getCommands()
               .performPrefixedCommand(
                  new CommandSourceStack(
                     CommandSource.NULL,
                     _ent.position(),
                     _ent.getRotationVector(),
                     _ent.level() instanceof ServerLevel serverLevel ? serverLevel : null,
                     net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS,
                     _ent.getName().getString(),
                     _ent.getDisplayName(),
                     _ent.level().getServer(),
                     _ent
                  ),
                  "execute in bloxys_bosses:blood_gods_realm run tp @s 48.50 69.00 4.50 0 0"
               );
         }
      }
   }
}
