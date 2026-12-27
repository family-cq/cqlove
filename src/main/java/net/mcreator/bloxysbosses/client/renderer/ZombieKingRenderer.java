package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.client.model.Modelkingzombie;
import net.mcreator.bloxysbosses.entity.ZombieKingEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class ZombieKingRenderer extends MobRenderer<ZombieKingEntity, Modelkingzombie<ZombieKingEntity>> {
   public ZombieKingRenderer(Context context) {
      super(context, new Modelkingzombie(context.bakeLayer(Modelkingzombie.LAYER_LOCATION)), 0.5F);
   }

   public ResourceLocation getTextureLocation(ZombieKingEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/kingzombie.png");
   }
}
