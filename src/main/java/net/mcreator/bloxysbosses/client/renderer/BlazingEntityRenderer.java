package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMHierarchicalModel;

import net.mcreator.bloxysbosses.compat.BMBaseMobRenderer;

import net.mcreator.bloxysbosses.entity.BlazingEntityEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

public class BlazingEntityRenderer extends BMBaseMobRenderer<BlazingEntityEntity, BMHierarchicalModel<BlazingEntityEntity>> {
   public BlazingEntityRenderer(Context context) {
      super(context, new BMHierarchicalModel<>(context.bakeLayer(ModelLayers.BLAZE)), 0.5F);
   }

   public Identifier getEntityTexture(BlazingEntityEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/2vblazling.png");
   }
}
