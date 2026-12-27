package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMBaseHumanoidRenderer;

import net.mcreator.bloxysbosses.entity.PrestonPlayzEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;

public class PrestonPlayzRenderer extends BMBaseHumanoidRenderer<PrestonPlayzEntity> {
   public PrestonPlayzRenderer(Context context) {
      super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         createArmorLayer(this, context)
      );
   }

   public Identifier getEntityTexture(PrestonPlayzEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/2vprestonplayz.png");
   }
}
