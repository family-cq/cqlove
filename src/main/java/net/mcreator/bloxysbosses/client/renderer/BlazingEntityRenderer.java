package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.entity.BlazingEntityEntity;
import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BlazingEntityRenderer extends MobRenderer<BlazingEntityEntity, BlazeModel<BlazingEntityEntity>> {
   public BlazingEntityRenderer(Context context) {
      super(context, new BlazeModel(context.bakeLayer(ModelLayers.BLAZE)), 0.5F);
   }

   public ResourceLocation getTextureLocation(BlazingEntityEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/2vblazling.png");
   }
}
