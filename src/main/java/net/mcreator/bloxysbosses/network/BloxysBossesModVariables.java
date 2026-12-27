package net.mcreator.bloxysbosses.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@EventBusSubscriber(modid = "bloxys_bosses")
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

   @EventBusSubscriber(modid = "bloxys_bosses")
   public static class EventBusVariableHandlers {
      @SubscribeEvent
      public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            MapVariables mapdata = MapVariables.get(player.level());
            WorldVariables worlddata = WorldVariables.get(player.level());
            if (mapdata != null) {
               PacketDistributor.sendToPlayer(player,
                  new SavedDataSyncMessage(0, 0.0, 0.0), new CustomPacketPayload[0]);
            }
            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player,
                  new SavedDataSyncMessage(1, worlddata.blooddimensionstates, worlddata.technosstate),
                  new CustomPacketPayload[0]);
            }
         }
      }

      @SubscribeEvent
      public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
         if (event.getEntity() instanceof ServerPlayer player) {
            WorldVariables worlddata = WorldVariables.get(player.level());
            if (worlddata != null) {
               PacketDistributor.sendToPlayer(player,
                  new SavedDataSyncMessage(1, worlddata.blooddimensionstates, worlddata.technosstate),
                  new CustomPacketPayload[0]);
            }
         }
      }
   }

   public static class MapVariables extends SavedData {
      public static final String DATA_NAME = "bloxys_bosses_mapvars";
      public static final Codec<MapVariables> CODEC = MapCodec.unitCodec(MapVariables::new);
      public static final SavedDataType<MapVariables> TYPE = new SavedDataType<>(
         Identifier.fromNamespaceAndPath("bloxys_bosses", "mapvars"), MapVariables::new, CODEC);
      static MapVariables clientSide = new MapVariables();

      public void read(CompoundTag nbt, Provider lookupProvider) {
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof Level && !world.isClientSide()) {
            PacketDistributor.sendToAllPlayers(
               new SavedDataSyncMessage(0, 0.0, 0.0), new CustomPacketPayload[0]);
         }
      }

      public static MapVariables get(LevelAccessor world) {
         return world instanceof ServerLevelAccessor serverLevelAcc
            ? serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD)
               .getDataStorage().computeIfAbsent(TYPE)
            : clientSide;
      }
   }

   public record SavedDataSyncMessage(int dataType, double blooddimensionstates, double technosstate) implements CustomPacketPayload {
      public static final Type<SavedDataSyncMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath("bloxys_bosses", "saved_data_sync"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SavedDataSyncMessage> STREAM_CODEC = StreamCodec.of(
         (buffer, message) -> {
            buffer.writeInt(message.dataType);
            buffer.writeDouble(message.blooddimensionstates);
            buffer.writeDouble(message.technosstate);
         }, buffer -> new SavedDataSyncMessage(buffer.readInt(), buffer.readDouble(), buffer.readDouble())
      );

      @Override
      public Type<SavedDataSyncMessage> type() {
         return TYPE;
      }

      public static void handleData(SavedDataSyncMessage message, IPayloadContext context) {
         if (context.flow() == PacketFlow.CLIENTBOUND) {
            context.enqueueWork(() -> {
               if (message.dataType == 0) {
                  MapVariables.clientSide.setDirty();
               } else {
                  WorldVariables.clientSide.blooddimensionstates = message.blooddimensionstates;
                  WorldVariables.clientSide.technosstate = message.technosstate;
               }
            }).exceptionally(e -> {
               context.connection().disconnect(Component.literal(e.getMessage()));
               return null;
            });
         }
      }
   }

   public static class WorldVariables extends SavedData {
      public static final String DATA_NAME = "bloxys_bosses_worldvars";
      public static final Codec<WorldVariables> CODEC = RecordCodecBuilder.create(inst -> inst.group(
         Codec.DOUBLE.fieldOf("blooddimensionstates").forGetter(v -> v.blooddimensionstates),
         Codec.DOUBLE.fieldOf("technosstate").forGetter(v -> v.technosstate)
      ).apply(inst, (blood, techno) -> {
         WorldVariables v = new WorldVariables();
         v.blooddimensionstates = blood;
         v.technosstate = techno;
         return v;
      }));
      public static final SavedDataType<WorldVariables> TYPE = new SavedDataType<>(
         Identifier.fromNamespaceAndPath("bloxys_bosses", "worldvars"), WorldVariables::new, CODEC);

      public double blooddimensionstates = 0.0;
      public double technosstate = 0.0;
      static WorldVariables clientSide = new WorldVariables();

      public void read(CompoundTag nbt, Provider lookupProvider) {
         this.blooddimensionstates = nbt.getDoubleOr("blooddimensionstates", 0.0);
         this.technosstate = nbt.getDoubleOr("technosstate", 0.0);
      }

      public CompoundTag save(CompoundTag nbt, Provider lookupProvider) {
         nbt.putDouble("blooddimensionstates", this.blooddimensionstates);
         nbt.putDouble("technosstate", this.technosstate);
         return nbt;
      }

      public void syncData(LevelAccessor world) {
         this.setDirty();
         if (world instanceof ServerLevel level) {
            PacketDistributor.sendToPlayersInDimension(level,
               new SavedDataSyncMessage(1, this.blooddimensionstates, this.technosstate),
               new CustomPacketPayload[0]);
         }
      }

      public static WorldVariables get(LevelAccessor world) {
         return world instanceof ServerLevel level
            ? level.getDataStorage().computeIfAbsent(TYPE)
            : clientSide;
      }
   }
}
