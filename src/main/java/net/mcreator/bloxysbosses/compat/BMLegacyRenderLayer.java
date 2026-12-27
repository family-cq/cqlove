package net.mcreator.bloxysbosses.compat;

import net.mcreator.bloxysbosses.compat.BMRenderState;
import net.mcreator.bloxysbosses.compat.BMSingleBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/**
 * 26.1.2 兼容基类：把Bloxy 1.21.1 的 {@code RenderLayer.render(...)} 同步渲染入口
 * 桥接到 26.1.2 的 {@code RenderLayer.submit(...)} 提交管线。
 *
 * <p>26.1.2 的 {@code RenderLayer<S, M>} 要求 {@code S extends EntityRenderState}，
 * 且唯一抽象方法是 {@code submit(PoseStack, SubmitNodeCollector, int, S, float, float)}。
 * Bloxy的渲染层仍然直接读取实体对象，因此这里统一使用
 * {@link BMRenderState}（持有 {@code public T entity}）作为 S，
 * 并在 {@code submit} 中通过 {@code submitCustomGeometry} 取得一个
 * {@link net.minecraft.client.renderer.MultiBufferSource}，回调旧式 {@code render}。</p>
 *
 * @param <T> 实体类型
 * @param <M> 父模型类型（其泛型须为 {@code BMRenderState<T>} 的父类型）
 */
public abstract class BMLegacyRenderLayer<T extends Entity, M extends EntityModel<? super BMRenderState<T>>>
   extends RenderLayer<BMRenderState<T>, M> {

   private static final Identifier FALLBACK_TEXTURE =
      Identifier.fromNamespaceAndPath("bloxys_bosses", "textures/entity/blank.png");

   protected BMLegacyRenderLayer(RenderLayerParent<BMRenderState<T>, M> renderer) {
      super(renderer);
   }

   /**
    * 该层提交几何时使用的渲染类型。默认 {@code entityCutout}（顶点格式与旧版一致），
    * 需要其它管线（如 eyes / energySwirl）的层可覆写本方法。
    */
   protected RenderType layerRenderType() {
      return RenderTypes.entityCutout(FALLBACK_TEXTURE);
   }

   @Override
   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                      BMRenderState<T> state, float yRot, float xRot) {
      T entity = state.entity;
      if (entity == null) {
         return;
      }
      collector.submitCustomGeometry(poseStack, this.layerRenderType(), (pose, consumer) -> {
         PoseStack legacyStack = new PoseStack();
         legacyStack.mulPose(pose.pose());
         this.render(legacyStack, new BMSingleBufferSource(consumer), lightCoords, entity,
            state.walkAnimationPos, state.walkAnimationSpeed, state.partialTick,
            state.ageInTicks, state.netHeadYaw, state.headPitch);
      });
   }

   /**
    * 旧式 1.21.1 同步渲染入口，由 {@link #submit} 桥接调用。
    * 默认空实现：只渲染物品模型、直接覆写 {@link #submit} 的层无需实现本方法。
    */
   public void render(PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn,
                      T entity, float limbSwing, float limbSwingAmount, float partialTicks,
                      float ageInTicks, float netHeadYaw, float headPitch) {
   }
}
