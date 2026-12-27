package net.mcreator.bloxysbosses.compat;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * 26.1.2 兼容基类，替代 1.21.1 的「同步 {@code render(...)}」实体渲染器。
 *
 * <p>26.1.2 删除了旧的同步渲染路径：{@code EntityRenderDispatcher} 只剩
 * {@code extractEntity(E, float)} → {@code submit(S, ...)}，渲染器必须实现
 * {@code createRenderState} / {@code extractRenderState} / {@code submit}。</p>
 *
 * <p>本类把这两者桥接起来，让Bloxy原有的 {@code render(entity, yaw, partialTick, poseStack, buffer, light)}
 * 保持可用：</p>
 * <ol>
 *   <li>{@code extractRenderState} 把实体引用与常用姿态数据填进渲染状态；</li>
 *   <li>{@code submit} 通过 {@code submitCustomGeometry} 拿到一个 {@code VertexConsumer}，
 *       用 {@code PoseStack.mulPose(Matrix4fc)} 把管线的 {@code Pose} 桥接回旧式 {@code PoseStack}，
 *       再以 {@link BMSingleBufferSource} 适配旧式的 {@code MultiBufferSource}。</li>
 * </ol>
 *
 * @param <T> 实体类型
 */
public abstract class BMLegacyEntityRenderer<T extends Entity> extends EntityRenderer<T, net.mcreator.bloxysbosses.compat.BMRenderState<T>> {

    protected final net.minecraft.client.renderer.entity.EntityRenderDispatcher entityRenderDispatcher;

    protected BMLegacyEntityRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.entityRenderDispatcher = ctx.getEntityRenderDispatcher();
    }

    @Override
    public net.mcreator.bloxysbosses.compat.BMRenderState<T> createRenderState() {
        return new net.mcreator.bloxysbosses.compat.BMRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, net.mcreator.bloxysbosses.compat.BMRenderState<T> state, float partialTick) {
        state.entity = entity;
        state.partialTick = partialTick;
        state.yRot = entity.getYRot();
        state.xRot = entity.getXRot();
        state.netHeadYaw = entity.getYRot();
        state.headPitch = entity.getXRot();
        if (entity instanceof LivingEntity living) {
            state.walkAnimationPos = living.walkAnimation.position(partialTick);
            state.walkAnimationSpeed = living.walkAnimation.speed(partialTick);
        }
    }

    /**
     * 该渲染器使用的主渲染类型（用于向 26.1.2 的提交管线声明几何格式）。
     *
     * <p>返回 {@code null} 表示本渲染器不走「自定义几何」通道，
     * 而是通过 {@link #renderItem} 等钩子自行提交（例如只渲染一个物品模型的投射物）。</p>
     */
    protected abstract RenderType renderType();

    /**
     * 需要用 26.1.2 新管线提交额外内容时的钩子（默认什么都不做）。
     *
     * @param state      渲染状态（含实体引用）
     * @param poseStack  姿态栈
     * @param collector  提交收集器
     */
    protected void renderItem(net.mcreator.bloxysbosses.compat.BMRenderState<T> state,
                              PoseStack poseStack, SubmitNodeCollector collector) {
    }

    /**
     * Bloxy 1.21.1 风格的同步渲染入口，由 {@link #submit} 调用。
     *
     * <p>默认空实现：只走 {@link #renderItem} 钩子的渲染器（例如仅渲染一个物品模型的投射物）
     * 无需覆写本方法。</p>
     *
     * @param entity      实体
     * @param yaw         实体偏航角
     * @param partialTick 插值进度
     * @param poseStack   姿态栈
     * @param buffer      缓冲（已适配为单类型）
     * @param packedLight 光照
     */
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    }

    @Override
    public void submit(net.mcreator.bloxysbosses.compat.BMRenderState<T> state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState cameraState) {
        RenderType type = this.renderType();
        if (type != null && state.entity != null) {
            collector.submitCustomGeometry(poseStack, type, (pose, consumer) -> {
                PoseStack legacyStack = new PoseStack();
                legacyStack.mulPose(pose.pose());
                this.render(state.entity, state.yRot, state.partialTick, legacyStack,
                        new BMSingleBufferSource(consumer), state.lightCoords);
            });
        }
        this.renderItem(state, poseStack, collector);
    }
}
