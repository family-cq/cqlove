package net.mcreator.bloxysbosses.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class Modelcreeperkingv3<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("bloxys_bosses", "modelcreeperkingv_3"), "main");
   public final ModelPart head;
   public final ModelPart body;
   public final ModelPart leg1;
   public final ModelPart leg2;
   public final ModelPart leg3;
   public final ModelPart leg4;
   public final ModelPart headwear;

   public Modelcreeperkingv3(ModelPart root) {
      this.head = root.getChild("head");
      this.body = root.getChild("body");
      this.leg1 = root.getChild("leg1");
      this.leg2 = root.getChild("leg2");
      this.leg3 = root.getChild("leg3");
      this.leg4 = root.getChild("leg4");
      this.headwear = root.getChild("headwear");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition head = partdefinition.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      PartDefinition leg1 = partdefinition.addOrReplaceChild(
         "leg1",
         CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(2.0F, 18.0F, 4.0F)
      );
      PartDefinition leg2 = partdefinition.addOrReplaceChild(
         "leg2",
         CubeListBuilder.create().texOffs(0, 16).addBox(2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-2.0F, 18.0F, 4.0F)
      );
      PartDefinition leg3 = partdefinition.addOrReplaceChild(
         "leg3",
         CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(2.0F, 18.0F, -4.0F)
      );
      PartDefinition leg4 = partdefinition.addOrReplaceChild(
         "leg4",
         CubeListBuilder.create().texOffs(0, 16).addBox(2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-2.0F, 18.0F, -4.0F)
      );
      PartDefinition headwear = partdefinition.addOrReplaceChild(
         "headwear",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-4.0F, -10.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-4.0F, -10.0F, -2.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-4.0F, -10.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-4.0F, -10.0F, 1.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-4.0F, -10.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(3.0F, -10.0F, 1.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(3.0F, -10.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(3.0F, -10.0F, -2.25F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(3.0F, -10.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(1.25F, -10.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-0.5F, -10.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-2.25F, -10.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-2.25F, -10.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(-0.5F, -10.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(1.25F, -10.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(47, 3)
            .addBox(3.0F, -10.0F, 3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)),
         PartPose.offset(0.0F, 6.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   public void renderToBuffer(
      PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
   ) {
      this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.leg1.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.leg2.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.leg3.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.leg4.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.headwear.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.head.xRot = headPitch / (180.0F / (float)Math.PI);
      this.leg1.xRot = Mth.cos(limbSwing * 1.0F) * 1.0F * limbSwingAmount;
      this.headwear.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.headwear.xRot = headPitch / (180.0F / (float)Math.PI);
      this.leg4.xRot = Mth.cos(limbSwing * 1.0F) * -1.0F * limbSwingAmount;
      this.leg2.xRot = Mth.cos(limbSwing * 1.0F) * -1.0F * limbSwingAmount;
      this.leg3.xRot = Mth.cos(limbSwing * 1.0F) * 1.0F * limbSwingAmount;
   }
}
