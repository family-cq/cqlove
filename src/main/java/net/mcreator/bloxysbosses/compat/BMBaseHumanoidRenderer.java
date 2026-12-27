package net.mcreator.bloxysbosses.compat;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/**
 * 26.1.2 兼容基类：把 1.21.1 的 {@code HumanoidMobRenderer<E, HumanoidModel<E>>} 桥接到
 * 26.1.2 的 render-state 管线，并保留实体引用到 {@link BMRenderState#entity}。
 *
 * @param <T> 实体类型
 */
public abstract class BMBaseHumanoidRenderer<T extends Mob>
        extends HumanoidMobRenderer<T, BMRenderState<T>, HumanoidModel<BMRenderState<T>>> {

    protected BMBaseHumanoidRenderer(Context ctx, HumanoidModel<BMRenderState<T>> model, float shadowRadius) {
        super(ctx, model, shadowRadius);
    }

    @Override
    public BMRenderState<T> createRenderState() {
        return new BMRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, BMRenderState<T> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        // 头部朝向：相对身体（26.1.2 LivingEntityRenderer 已在 super.extractRenderState 计算好 yRot/xRot）
        state.netHeadYaw = state.yRot;
        state.headPitch = state.xRot;
    }

    @Override
    public Identifier getTextureLocation(BMRenderState<T> state) {
        return state.entity == null ? null : this.getEntityTexture(state.entity);
    }

    /** 1.21.1 {@code getTextureLocation(E)} 的等价入口。 */
    protected abstract Identifier getEntityTexture(T entity);

    /**
     * 构造 26.1.2 版本的 {@link HumanoidArmorLayer}，替代 1.21.1 的
     * {@code new HumanoidArmorLayer(this, inner, outer, context.getModelManager())}。
     */
    protected static <S extends BMRenderState<?>, M extends HumanoidModel<S>>
    HumanoidArmorLayer<S, M, HumanoidModel<S>> createArmorLayer(RenderLayerParent<S, M> parent, Context ctx) {
        ArmorModelSet<HumanoidModel<S>> armor = ArmorModelSet.bake(
                ModelLayers.PLAYER_ARMOR, ctx.getModelSet(), HumanoidModel::new);
        return new HumanoidArmorLayer<>(parent, armor, armor, ctx.getEquipmentRenderer());
    }
}
