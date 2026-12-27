package net.mcreator.bloxysbosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.bloxysbosses.client.model.Modeltravelingendermanv2;
import net.mcreator.bloxysbosses.entity.TravelingEndermanEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class TravelingEndermanRenderer extends MobRenderer<TravelingEndermanEntity, Modeltravelingendermanv2<TravelingEndermanEntity>> {
   public TravelingEndermanRenderer(Context context) {
      super(context, new Modeltravelingendermanv2(context.bakeLayer(Modeltravelingendermanv2.LAYER_LOCATION)), 0.5F);
      this.addLayer(
         new RenderLayer<TravelingEndermanEntity, Modeltravelingendermanv2<TravelingEndermanEntity>>(this) {
            final ResourceLocation LAYER_TEXTURE = new ResourceLocation("bloxys_bosses:textures/entities/travelingenderman_eyes.png");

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
               VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.eyes(this.LAYER_TEXTURE));
               ((Modeltravelingendermanv2)this.getParentModel())
                  .renderToBuffer(poseStack, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      );
   }

   public ResourceLocation getTextureLocation(TravelingEndermanEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/2vtravelingenderman.png");
   }
}
