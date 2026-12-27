package net.mcreator.bloxysbosses.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.bloxysbosses.client.model.Modelzombiecrowncurio;
import net.mcreator.bloxysbosses.init.BloxysBossesModLayerDefinitions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class ZombieCrownRenderer implements ICurioRenderer {
   private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("bloxys_bosses", "textures/entities/crowncurioust2x.png");
   private final Modelzombiecrowncurio<?> model = new Modelzombiecrowncurio<>(
      Minecraft.getInstance().getEntityModels().bakeLayer(BloxysBossesModLayerDefinitions.ZOMBIE_CROWN)
   );

   @Override
   public <S extends LivingEntityRenderState, M extends net.minecraft.client.model.EntityModel<? super S>> void render(
      ItemStack stack,
      SlotContext slotContext,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int light,
      S state,
      RenderLayerParent<S, M> parent,
      EntityRendererProvider.Context ctx,
      float limbSwing,
      float limbSwingAmount
   ) {
      ICurioRenderer.translateIfSneaking(poseStack, slotContext.entity());
      ICurioRenderer.renderModel(this.model, TEXTURE, poseStack, buffer, light, null);
   }
}
