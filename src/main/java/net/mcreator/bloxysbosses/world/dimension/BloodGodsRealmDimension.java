package net.mcreator.bloxysbosses.world.dimension;

import net.mcreator.bloxysbosses.procedures.BloodGodsRealmPlayerEntersDimensionProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;

/**
 * 26.1.2 已删除 {@code DimensionSpecialEffects} / {@code RegisterDimensionSpecialEffectsEvent}，
 * 维度视觉（天空盒、雾色等）改由 dimension_type JSON 的 {@code skybox} 与 {@code attributes} 描述。
 */
@EventBusSubscriber(modid = "bloxys_bosses")
public class BloodGodsRealmDimension {
   @SubscribeEvent
   public static void onPlayerChangedDimensionEvent(PlayerChangedDimensionEvent event) {
      Entity entity = event.getEntity();
      Level world = entity.level();
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      if (event.getTo() == ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm"))) {
         BloodGodsRealmPlayerEntersDimensionProcedure.execute(world, x, y, z, entity);
      }
   }
}
