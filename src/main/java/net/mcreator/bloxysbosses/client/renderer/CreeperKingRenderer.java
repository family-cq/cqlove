package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMHierarchicalModel;

import net.mcreator.bloxysbosses.compat.BMBaseMobRenderer;

import net.mcreator.bloxysbosses.client.model.Modelcreeperkingv3;
import net.mcreator.bloxysbosses.entity.CreeperKingEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

public class CreeperKingRenderer extends BMBaseMobRenderer<CreeperKingEntity, BMHierarchicalModel<CreeperKingEntity>> {
   public CreeperKingRenderer(Context context) {
      super(context, new BMHierarchicalModel<>(context.bakeLayer(Modelcreeperkingv3.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getEntityTexture(CreeperKingEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/v2creeperking.png");
   }
}
