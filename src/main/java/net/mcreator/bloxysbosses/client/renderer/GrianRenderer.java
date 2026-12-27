package net.mcreator.bloxysbosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.bloxysbosses.client.model.Modellcube;
import net.mcreator.bloxysbosses.client.model.Modelrcube;
import net.mcreator.bloxysbosses.entity.GrianEntity;
import net.mcreator.bloxysbosses.procedures.GrianDisplayCondition2Procedure;
import net.mcreator.bloxysbosses.procedures.GrianDisplayConditionProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class GrianRenderer extends HumanoidMobRenderer<GrianEntity, HumanoidModel<GrianEntity>> {
   public GrianRenderer(Context context) {
      super(context, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         new HumanoidArmorLayer(
            this,
            new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            context.getModelManager()
         )
      );
      this.addLayer(
         new RenderLayer<GrianEntity, HumanoidModel<GrianEntity>>(this) {
            final ResourceLocation LAYER_TEXTURE = new ResourceLocation("bloxys_bosses:textures/entities/cobble.png");

            public void render(
               PoseStack poseStack,
               MultiBufferSource bufferSource,
               int light,
               GrianEntity entity,
               float limbSwing,
               float limbSwingAmount,
               float partialTicks,
               float ageInTicks,
               float netHeadYaw,
               float headPitch
            ) {
               Level world = entity.level();
               double x = entity.getX();
               double y = entity.getY();
               double z = entity.getZ();
               if (GrianDisplayCondition2Procedure.execute(entity)) {
                  VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.LAYER_TEXTURE));
                  EntityModel model = new Modellcube(Minecraft.getInstance().getEntityModels().bakeLayer(Modellcube.LAYER_LOCATION));
                  ((HumanoidModel)this.getParentModel()).copyPropertiesTo(model);
                  model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
                  model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                  model.renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
               }
            }
         }
      );
      this.addLayer(
         new RenderLayer<GrianEntity, HumanoidModel<GrianEntity>>(this) {
            final ResourceLocation LAYER_TEXTURE = new ResourceLocation("bloxys_bosses:textures/entities/cobble.png");

            public void render(
               PoseStack poseStack,
               MultiBufferSource bufferSource,
               int light,
               GrianEntity entity,
               float limbSwing,
               float limbSwingAmount,
               float partialTicks,
               float ageInTicks,
               float netHeadYaw,
               float headPitch
            ) {
               Level world = entity.level();
               double x = entity.getX();
               double y = entity.getY();
               double z = entity.getZ();
               if (GrianDisplayConditionProcedure.execute(entity)) {
                  VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.LAYER_TEXTURE));
                  EntityModel model = new Modelrcube(Minecraft.getInstance().getEntityModels().bakeLayer(Modelrcube.LAYER_LOCATION));
                  ((HumanoidModel)this.getParentModel()).copyPropertiesTo(model);
                  model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
                  model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                  model.renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
               }
            }
         }
      );
   }

   public ResourceLocation getTextureLocation(GrianEntity entity) {
      return new ResourceLocation("bloxys_bosses:textures/entities/2vgrian.png");
   }
}
