package net.mcreator.bloxysbosses.network;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@EventBusSubscriber(bus = Bus.MOD)
public class BloxysBossesModVariables {
   public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(Keys.ATTACHMENT_TYPES, "bloxys_bosses");

   @SubscribeEvent
   public static void init(FMLCommonSetupEvent event) {
      BloxysBossesMod.addNetworkMessage(
         BloxysBossesModVariables.SavedDataSyncMessage.TYPE,
         BloxysBossesModVariables.SavedDataSyncMessage.STREAM_CODEC,
         BloxysBossesModVariables.SavedDataSyncMessage::handleData
      );
   }

   @EventBusSubscriber
   public static class EventBusVariableHandlers {
      @SubscribeEvent
      public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData mapdata = BloxysBossesModVariables.MapVariables.get(event.getEntity().level());
            SavedData worlddata = BloxysBossesModVariables.WorldVariables.get(event.getEntity().level());
            if (mapdata != null) {
               PacketDistributor.sendToPlayer(player, new BloxysBossesModVariables.SavedDataSyncMessage(0, mapdata), new CustomPacketPayload[0]);
            }

            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player, new BloxysBossesModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
            }
         }
      }

      @SubscribeEvent
      public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            SavedData worlddata = BloxysBossesModVariables.WorldVariables.get(event.getEntity().level());
            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player, new BloxysBossesModVariables.SavedDataSyncMessage(1, worlddata), new CustomPacketPayload[0]);
            }
         }
      }
   }

   public static class MapVariables extends SavedData {
      public static final String DATA_NAME = "bloxys_bosses_mapvars";
      static BloxysBossesModVariables.MapVariables clientSide = new BloxysBossesModVariables.MapVariables();

      public static BloxysBossesModVariables.MapVariables load(CompoundTag tag, Provider lookupProvider) {
         BloxysBossesModVariables.MapVariables data = new BloxysBossesModVariables.MapVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof Level && !world.isClientSide()) {
            PacketDistributor.sendToAllPlayers(new BloxysBossesModVariables.SavedDataSyncMessage(0, this), new CustomPacketPayload[0]);
         }
      }

      public static BloxysBossesModVariables.MapVariables get(LevelAccessor world) {
         return world instanceof ServerLevelAccessor serverLevelAcc
            ? (BloxysBossesModVariables.MapVariables)serverLevelAcc.getLevel()
               .getServer()
               .getLevel(Level.OVERWORLD)
               .getDataStorage()
               .computeIfAbsent(new Factory(BloxysBossesModVariables.MapVariables::new, BloxysBossesModVariables.MapVariables::load), "bloxys_bosses_mapvars")
            : clientSide;
      }
   }

   public record SavedDataSyncMessage(int dataType, SavedData data) implements CustomPacketPayload {
      public static final Type<BloxysBossesModVariables.SavedDataSyncMessage> TYPE = new Type(new ResourceLocation("bloxys_bosses", "saved_data_sync"));
      public static final StreamCodec<RegistryFriendlyByteBuf, BloxysBossesModVariables.SavedDataSyncMessage> STREAM_CODEC = StreamCodec.of(
         (buffer, message) -> {
            buffer.writeInt(message.dataType);
            if (message.data != null) {
               buffer.writeNbt(message.data.save(new CompoundTag(), buffer.registryAccess()));
            }
         }, buffer -> {
            int dataType = buffer.readInt();
            CompoundTag nbt = buffer.readNbt();
            SavedData data = null;
            if (nbt != null) {
               data = (SavedData)(dataType == 0 ? new BloxysBossesModVariables.MapVariables() : new BloxysBossesModVariables.WorldVariables());
               if (data instanceof BloxysBossesModVariables.MapVariables mapVariables) {
                  mapVariables.read(nbt, buffer.registryAccess());
               } else if (data instanceof BloxysBossesModVariables.WorldVariables worldVariables) {
                  worldVariables.read(nbt, buffer.registryAccess());
               }
            }

            return new BloxysBossesModVariables.SavedDataSyncMessage(dataType, data);
         }
      );

      public Type<BloxysBossesModVariables.SavedDataSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(BloxysBossesModVariables.SavedDataSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND && message.data != null) {
            context.enqueueWork(
                  () -> {
                     if (message.dataType == 0) {
                        BloxysBossesModVariables.MapVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     } else {
                        BloxysBossesModVariables.WorldVariables.clientSide
                           .read(message.data.save(new CompoundTag(), context.player().registryAccess()), context.player().registryAccess());
                     }
                  }
               )
               .exceptionally(e -> {
                  context.connection().disconnect(Component.literal(e.getMessage()));
                  return null;
               });
         }
      }
   }

   public static class WorldVariables extends SavedData {
      public static final String DATA_NAME = "bloxys_bosses_worldvars";
      public double blooddimensionstates = 0.0;
      public double technosstate = 0.0;
      static BloxysBossesModVariables.WorldVariables clientSide = new BloxysBossesModVariables.WorldVariables();

      public static BloxysBossesModVariables.WorldVariables load(CompoundTag tag, Provider lookupProvider) {
         BloxysBossesModVariables.WorldVariables data = new BloxysBossesModVariables.WorldVariables();
         data.read(tag, lookupProvider);
         return data;
      }

      public void read(CompoundTag nbt, Provider lookupProvider) {
         this.blooddimensionstates = nbt.getDouble("blooddimensionstates");
         this.technosstate = nbt.getDouble("technosstate");
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         nbt.putDouble("blooddimensionstates", this.blooddimensionstates);
         nbt.putDouble("technosstate", this.technosstate);
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof ServerLevel level) {
            PacketDistributor.sendToPlayersInDimension(level, new BloxysBossesModVariables.SavedDataSyncMessage(1, this), new CustomPacketPayload[0]);
         }
      }

      public static BloxysBossesModVariables.WorldVariables get(LevelAccessor world) {
         return world instanceof ServerLevel level
            ? (BloxysBossesModVariables.WorldVariables)level.getDataStorage()
               .computeIfAbsent(
                  new Factory(BloxysBossesModVariables.WorldVariables::new, BloxysBossesModVariables.WorldVariables::load), "bloxys_bosses_worldvars"
               )
            : clientSide;
      }
   }
}
