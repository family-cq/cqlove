package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMRenderState;

import net.mcreator.bloxysbosses.compat.BMLegacyRenderLayer;

import net.mcreator.bloxysbosses.compat.BMBaseHumanoidRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.bloxysbosses.entity.TechnobladeGodlikeEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class TechnobladeGodlikeRenderer extends BMBaseHumanoidRenderer<TechnobladeGodlikeEntity> {
   public TechnobladeGodlikeRenderer(Context context) {
      super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         createArmorLayer(this, context)
      );
      this.addLayer(
         new BMLegacyRenderLayer<TechnobladeGodlikeEntity, HumanoidModel<BMRenderState<TechnobladeGodlikeEntity>>>(this) {
            final Identifier LAYER_TEXTURE = Identifier.parse("bloxys_bosses:textures/entities/2vtechnogod_e.png");

            @Override
            protected net.minecraft.client.renderer.rendertype.RenderType layerRenderType() {
               return RenderTypes.eyes(this.LAYER_TEXTURE);
            }

            public void render(
               PoseStack poseStack,
               MultiBufferSource bufferSource,
               int light,
               TechnobladeGodlikeEntity entity,
               float limbSwing,
               float limbSwingAmount,
               float partialTicks,
               float ageInTicks,
               float netHeadYaw,
               float headPitch
            ) {
               VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderTypes.eyes(this.LAYER_TEXTURE));
               ((HumanoidModel)this.getParentModel())
                  .renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, -1);
            }
         }
      );
   }

   public Identifier getEntityTexture(TechnobladeGodlikeEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/2vtechnogod.png");
   }
}
