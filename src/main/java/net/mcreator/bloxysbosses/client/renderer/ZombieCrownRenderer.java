package net.mcreator.bloxysbosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.bloxysbosses.client.model.Modelzombiecrowncurio;
import net.mcreator.bloxysbosses.init.BloxysBossesModLayerDefinitions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class ZombieCrownRenderer implements ICurioRenderer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("bloxys_bosses", "textures/entities/crowncurioust2x.png");
   private final Modelzombiecrowncurio model = new Modelzombiecrowncurio(
      Minecraft.getInstance().getEntityModels().bakeLayer(BloxysBossesModLayerDefinitions.ZOMBIE_CROWN)
   );

   public <T extends LivingEntity, M extends EntityModel<T>> void render(
      ItemStack stack,
      SlotContext slotContext,
      PoseStack matrixStack,
      RenderLayerParent<T, M> renderLayerParent,
      MultiBufferSource renderTypeBuffer,
      int light,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      LivingEntity entity = slotContext.entity();
      ICurioRenderer.translateIfSneaking(matrixStack, entity);
      this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
      this.model.setupAnim((T)entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      VertexConsumer vertexconsumer = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(TEXTURE), false, stack.hasFoil());
      this.model.renderToBuffer(matrixStack, vertexconsumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
   }
}
