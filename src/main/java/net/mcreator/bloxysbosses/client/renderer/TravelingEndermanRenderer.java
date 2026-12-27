package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMLegacyRenderLayer;

import net.mcreator.bloxysbosses.compat.BMHierarchicalModel;

import net.mcreator.bloxysbosses.compat.BMBaseMobRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.bloxysbosses.client.model.Modeltravelingendermanv2;
import net.mcreator.bloxysbosses.entity.TravelingEndermanEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class TravelingEndermanRenderer extends BMBaseMobRenderer<TravelingEndermanEntity, BMHierarchicalModel<TravelingEndermanEntity>> {
   public TravelingEndermanRenderer(Context context) {
      super(context, new Modeltravelingendermanv2<>(context.bakeLayer(Modeltravelingendermanv2.LAYER_LOCATION)), 0.5F);
      this.addLayer(
         new BMLegacyRenderLayer<TravelingEndermanEntity, BMHierarchicalModel<TravelingEndermanEntity>>(this) {
            final Identifier LAYER_TEXTURE = Identifier.parse("bloxys_bosses:textures/entities/travelingenderman_eyes.png");

            @Override
            protected net.minecraft.client.renderer.rendertype.RenderType layerRenderType() {
               return RenderTypes.eyes(this.LAYER_TEXTURE);
            }

            public void render(
               PoseStack poseStack,
               MultiBufferSource bufferSource,
               int light,
               TravelingEndermanEntity entity,
               float limbSwing,
               float limbSwingAmount,
               float partialTicks,
               float ageInTicks,
               float netHeadYaw,
               float headPitch
            ) {
               VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderTypes.eyes(this.LAYER_TEXTURE));
               ((BMHierarchicalModel)this.getParentModel())
                  .renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, -1);
            }
         }
      );
   }

   public Identifier getEntityTexture(TravelingEndermanEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/2vtravelingenderman.png");
   }
}
