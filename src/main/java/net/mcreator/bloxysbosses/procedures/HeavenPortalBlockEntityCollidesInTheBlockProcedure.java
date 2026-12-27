package net.mcreator.bloxysbosses.procedures;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class HeavenPortalBlockEntityCollidesInTheBlockProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (entity.level().dimension() == ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm"))) {
            if (entity instanceof ServerPlayer _player && !_player.level().isClientSide()) {
               ResourceKey<Level> destinationType = Level.OVERWORLD;
               if (_player.level().dimension() == destinationType) {
                  return;
               }

               ServerLevel nextLevel = _player.level().getServer().getLevel(destinationType);
               if (nextLevel != null) {
                  _player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0F));
                  _player.teleportTo(nextLevel, _player.getX(), _player.getY(), _player.getZ(), java.util.Set.of(), _player.getYRot(), _player.getXRot(), true);
                  _player.connection.send(new ClientboundPlayerAbilitiesPacket(_player.getAbilities()));

                  for (MobEffectInstance _effectinstance : _player.getActiveEffects()) {
                     _player.connection.send(new ClientboundUpdateMobEffectPacket(_player.getId(), _effectinstance, false));
                  }

                  _player.connection.send(new ClientboundLevelEventPacket(1032, BlockPos.ZERO, 0, false));
               }
            }

            for (int index0 = 0; index0 < 2; index0++) {
               Entity _ent = entity;
               _ent.teleportTo(
                  entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                     ? (
                        _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                           ? _player.getRespawnConfig().respawnData().pos().getX()
                           : _player.level().getLevelData().getRespawnData().pos().getX()
                     )
                     : 0.0,
                  entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                     ? (
                        _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                           ? _player.getRespawnConfig().respawnData().pos().getY()
                           : _player.level().getLevelData().getRespawnData().pos().getY()
                     )
                     : 0.0,
                  entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                     ? (
                        _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                           ? _player.getRespawnConfig().respawnData().pos().getZ()
                           : _player.level().getLevelData().getRespawnData().pos().getZ()
                     )
                     : 0.0
               );
               if (_ent instanceof ServerPlayer _serverPlayer) {
                  _serverPlayer.connection
                     .teleport(
                        entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                           ? (
                              _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                                 ? _player.getRespawnConfig().respawnData().pos().getX()
                                 : _player.level().getLevelData().getRespawnData().pos().getX()
                           )
                           : 0.0,
                        entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                           ? (
                              _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                                 ? _player.getRespawnConfig().respawnData().pos().getY()
                                 : _player.level().getLevelData().getRespawnData().pos().getY()
                           )
                           : 0.0,
                        entity instanceof ServerPlayer _player && !_player.level().isClientSide()
                           ? (
                              _player.getRespawnConfig().respawnData().dimension().equals(_player.level().dimension()) && _player.getRespawnConfig().respawnData().pos() != null
                                 ? _player.getRespawnConfig().respawnData().pos().getZ()
                                 : _player.level().getLevelData().getRespawnData().pos().getZ()
                           )
                           : 0.0,
                        _ent.getYRot(),
                        _ent.getXRot()
                     );
               }
            }
         } else {
            Entity _ent = entity;
            if (!_ent.level().isClientSide() && _ent.level().getServer() != null) {
               _ent.level().getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(
                        CommandSource.NULL,
                        _ent.position(),
                        _ent.getRotationVector(),
                        _ent.level() instanceof ServerLevel ? (ServerLevel)_ent.level() : null, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS,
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
}
