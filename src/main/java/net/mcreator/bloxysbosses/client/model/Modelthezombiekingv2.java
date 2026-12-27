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

public class Modelthezombiekingv2<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("bloxys_bosses", "modelthezombiekingv_2"), "main");
   public final ModelPart head;
   public final ModelPart headwear;
   public final ModelPart body;
   public final ModelPart left_arm;
   public final ModelPart right_arm;
   public final ModelPart left_leg;
   public final ModelPart right_leg;

   public Modelthezombiekingv2(ModelPart root) {
      this.head = root.getChild("head");
      this.headwear = root.getChild("headwear");
      this.body = root.getChild("body");
      this.left_arm = root.getChild("left_arm");
      this.right_arm = root.getChild("right_arm");
      this.left_leg = root.getChild("left_leg");
      this.right_leg = root.getChild("right_leg");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition head = partdefinition.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -15.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -25.0F, 0.0F)
      );
      PartDefinition headwear = partdefinition.addOrReplaceChild(
         "headwear",
         CubeListBuilder.create()
            .texOffs(0, 111)
            .addBox(-8.0F, -16.0F, -8.0F, 16.0F, 1.0F, 16.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, -4.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, 1.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, 3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, 5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, 3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, 1.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, -4.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, 5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-6.25F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-4.25F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-2.25F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-0.25F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(1.75F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(3.75F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(5.5F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, -8.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(3.75F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-6.25F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-4.25F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-2.25F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-0.25F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(1.75F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(-8.0F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(5.5F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F))
            .texOffs(28, 119)
            .addBox(7.0F, -17.0F, 7.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)),
         PartPose.offset(0.0F, -25.0F, 0.0F)
      );
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(32, 32).addBox(-8.0F, -12.0F, -4.0F, 16.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -12.0F, 0.0F)
      );
      PartDefinition left_arm = partdefinition.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(80, 32).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(12.0F, -24.0F, 0.0F)
      );
      PartDefinition right_arm = partdefinition.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(80, 32).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-12.0F, -24.0F, 0.0F)
      );
      PartDefinition left_leg = partdefinition.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 32).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(4.0F, 0.0F, 0.0F)
      );
      PartDefinition right_leg = partdefinition.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 24.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-4.0F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   public void renderToBuffer(
      PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
   ) {
      this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.headwear.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.left_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.right_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
      this.right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.head.xRot = headPitch / (180.0F / (float)Math.PI);
      this.headwear.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.headwear.xRot = headPitch / (180.0F / (float)Math.PI);
      this.right_arm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * limbSwingAmount;
      this.left_leg.xRot = Mth.cos(limbSwing * 1.0F) * -1.0F * limbSwingAmount;
      this.left_arm.xRot = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
      this.right_leg.xRot = Mth.cos(limbSwing * 1.0F) * 1.0F * limbSwingAmount;
   }
}
