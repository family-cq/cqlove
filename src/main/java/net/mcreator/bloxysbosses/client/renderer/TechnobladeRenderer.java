package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.entity.TechnobladeEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class TechnobladeRenderer extends HumanoidMobRenderer<TechnobladeEntity, HumanoidModel<TechnobladeEntity>> {
   public TechnobladeRenderer(Context context) {
      super(context, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         new HumanoidArmorLayer(
            this,
            new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            context.getModelManager()
         )
      );
   }

   public ResourceLocation getTextureLocation(TechnobladeEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/2vtechnoblade.png");
   }
}
