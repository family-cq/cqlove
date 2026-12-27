package net.mcreator.bloxysbosses;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.mcreator.bloxysbosses.init.BloxysBossesModBlocks;
import net.mcreator.bloxysbosses.init.BloxysBossesModEntities;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.mcreator.bloxysbosses.init.BloxysBossesModPotions;
import net.mcreator.bloxysbosses.init.BloxysBossesModSounds;
import net.mcreator.bloxysbosses.init.BloxysBossesModTabs;
import net.mcreator.bloxysbosses.network.BloxysBossesModVariables;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.util.Tuple;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("bloxys_bosses")
public class BloxysBossesMod {
   public static final Logger LOGGER = LogManager.getLogger(BloxysBossesMod.class);
   public static final String MODID = "bloxys_bosses";
   private static boolean networkingRegistered = false;
   private static final Map<Type<?>, BloxysBossesMod.NetworkMessage<?>> MESSAGES = new HashMap<>();
   private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

   public BloxysBossesMod(IEventBus modEventBus) {
      NeoForge.EVENT_BUS.register(this);
      modEventBus.addListener(this::registerNetworking);
      BloxysBossesModSounds.REGISTRY.register(modEventBus);
      BloxysBossesModBlocks.REGISTRY.register(modEventBus);
      BloxysBossesModItems.REGISTRY.register(modEventBus);
      BloxysBossesModEntities.REGISTRY.register(modEventBus);
      BloxysBossesModTabs.REGISTRY.register(modEventBus);
      BloxysBossesModVariables.ATTACHMENT_TYPES.register(modEventBus);
      BloxysBossesModPotions.REGISTRY.register(modEventBus);
   }

   public static <T extends CustomPacketPayload> void addNetworkMessage(
      Type<T> id, StreamCodec<? super RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler
   ) {
      if (networkingRegistered) {
         throw new IllegalStateException("Cannot register new network messages after networking has been registered");
      }

      MESSAGES.put(id, new BloxysBossesMod.NetworkMessage(reader, handler));
   }

   private void registerNetworking(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("bloxys_bosses");
      MESSAGES.forEach((id, networkMessage) -> registerMessage(registrar, id, networkMessage));
      networkingRegistered = true;
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void registerMessage(PayloadRegistrar registrar, Type id, NetworkMessage networkMessage) {
      registrar.playBidirectional(id, networkMessage.reader(), networkMessage.handler(), networkMessage.handler());
   }

   public static void queueServerWork(int tick, Runnable action) {
      if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
         workQueue.add(new Tuple(action, tick));
      }
   }

   @SubscribeEvent
   public void tick(Post event) {
      List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
      workQueue.forEach(work -> {
         work.setB((Integer)work.getB() - 1);
         if ((Integer)work.getB() == 0) {
            actions.add((Tuple<Runnable, Integer>)work);
         }
      });
      actions.forEach(e -> ((Runnable)e.getA()).run());
      workQueue.removeAll(actions);
   }

   private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? super RegistryFriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
   }
}
