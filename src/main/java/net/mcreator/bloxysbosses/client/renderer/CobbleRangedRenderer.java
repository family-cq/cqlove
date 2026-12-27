package net.mcreator.bloxysbosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.mcreator.bloxysbosses.client.model.Modelcobbleranged;
import net.mcreator.bloxysbosses.compat.BMLegacyEntityRenderer;
import net.mcreator.bloxysbosses.entity.CobbleRangedEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class CobbleRangedRenderer extends BMLegacyEntityRenderer<CobbleRangedEntity> {
   private static final Identifier texture = Identifier.parse("bloxys_bosses:textures/entities/cobble.png");
   private final Modelcobbleranged<CobbleRangedEntity> model;

   public CobbleRangedRenderer(Context context) {
      super(context);
      this.model = new Modelcobbleranged<>(context.bakeLayer(Modelcobbleranged.LAYER_LOCATION));
   }

   @Override
   protected RenderType renderType() {
      return RenderTypes.entityCutout(texture);
   }

   @Override
   public void render(CobbleRangedEntity entityIn, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
      VertexConsumer vb = bufferIn.getBuffer(RenderTypes.entityCutout(texture));
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F + Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
      this.model.setupAnim(entityIn, 0.0F, 0.0F, entityIn.tickCount + partialTicks, 0.0F, 0.0F);
      this.model.renderToBuffer(poseStack, vb, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
      poseStack.popPose();
   }
}
