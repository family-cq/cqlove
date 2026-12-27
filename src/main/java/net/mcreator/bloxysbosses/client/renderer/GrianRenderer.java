package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMHierarchicalModel;

import net.mcreator.bloxysbosses.compat.BMRenderState;

import net.mcreator.bloxysbosses.compat.BMLegacyRenderLayer;

import net.mcreator.bloxysbosses.compat.BMBaseHumanoidRenderer;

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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public class GrianRenderer extends BMBaseHumanoidRenderer<GrianEntity> {
   public GrianRenderer(Context context) {
      super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
      this.addLayer(
         createArmorLayer(this, context)
      );
      this.addLayer(
         new BMLegacyRenderLayer<GrianEntity, HumanoidModel<BMRenderState<GrianEntity>>>(this) {
            final Identifier LAYER_TEXTURE = Identifier.parse("bloxys_bosses:textures/entities/cobble.png");

            @Override
            protected net.minecraft.client.renderer.rendertype.RenderType layerRenderType() {
               return RenderTypes.entityCutout(this.LAYER_TEXTURE);
            }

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
                  VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderTypes.entityCutout(this.LAYER_TEXTURE));
                  EntityModel model = new Modellcube(Minecraft.getInstance().getEntityModels().bakeLayer(Modellcube.LAYER_LOCATION));
                  // copyPropertiesTo 已由 26.1.2 移除，姿态在下方 setupAnim 中直接设置
                                    ((BMHierarchicalModel)model).setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                  model.renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, -1);
               }
            }
         }
      );
      this.addLayer(
         new BMLegacyRenderLayer<GrianEntity, HumanoidModel<BMRenderState<GrianEntity>>>(this) {
            final Identifier LAYER_TEXTURE = Identifier.parse("bloxys_bosses:textures/entities/cobble.png");

            @Override
            protected net.minecraft.client.renderer.rendertype.RenderType layerRenderType() {
               return RenderTypes.entityCutout(this.LAYER_TEXTURE);
            }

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
                  VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderTypes.entityCutout(this.LAYER_TEXTURE));
                  EntityModel model = new Modelrcube(Minecraft.getInstance().getEntityModels().bakeLayer(Modelrcube.LAYER_LOCATION));
                  // copyPropertiesTo 已由 26.1.2 移除，姿态在下方 setupAnim 中直接设置
                                    ((BMHierarchicalModel)model).setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                  model.renderToBuffer(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, -1);
               }
            }
         }
      );
   }

   public Identifier getEntityTexture(GrianEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/2vgrian.png");
   }
}
