package net.mcreator.bloxysbosses.compat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/**
 * 26.1.2 兼容基类：把 1.21.1 的 {@code MobRenderer<E, M>} 桥接到
 * 26.1.2 的 {@code MobRenderer<E, S, M>}，并保留实体引用到 {@link BMRenderState#entity}。
 *
 * @param <T> 实体类型
 * @param <M> 模型类型（泛型须为 {@code BMRenderState<T>} 或其父类型）
 */
public abstract class BMBaseMobRenderer<T extends Mob, M extends EntityModel<? super BMRenderState<T>>>
        extends MobRenderer<T, BMRenderState<T>, M> {

    protected BMBaseMobRenderer(Context ctx, M model, float shadowRadius) {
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
}
