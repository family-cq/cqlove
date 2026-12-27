package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.client.model.Modelcreeperkingv3;
import net.mcreator.bloxysbosses.entity.CreeperKingEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class CreeperKingRenderer extends MobRenderer<CreeperKingEntity, Modelcreeperkingv3<CreeperKingEntity>> {
   public CreeperKingRenderer(Context context) {
      super(context, new Modelcreeperkingv3(context.bakeLayer(Modelcreeperkingv3.LAYER_LOCATION)), 0.5F);
   }

   public ResourceLocation getTextureLocation(CreeperKingEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/v2creeperking.png");
   }
}
