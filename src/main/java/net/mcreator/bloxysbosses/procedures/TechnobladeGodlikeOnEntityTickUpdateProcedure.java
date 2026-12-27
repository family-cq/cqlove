package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber(modid = "bloxys_bosses")
public class TechnobladeGodlikeOnEntityTickUpdateProcedure {
   @SubscribeEvent
   public static void onPlayerTick(Post event) {
      execute(event, event.getEntity());
   }

   public static void execute(Entity entity) {
      execute(null, entity);
   }

   private static void execute(@Nullable Event event, Entity entity) {
      if (entity != null) {
         if (entity.level().dimension() == ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm"))
            && entity.getY() < 24.0) {
            Entity _ent = entity;
            _ent.teleportTo(48.5, 67.0, 4.5);
            if (_ent instanceof ServerPlayer _serverPlayer) {
               _serverPlayer.connection.teleport(48.5, 67.0, 4.5, _ent.getYRot(), _ent.getXRot());
            }

            entity.fallDistance = 0.0F;
         }
      }
   }
}
