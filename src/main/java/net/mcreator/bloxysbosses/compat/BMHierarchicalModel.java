package net.mcreator.bloxysbosses.compat;

import java.util.function.Function;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;

/**
 * 26.1.2 兼容基类，替代 1.21.1 已被删除的 {@code net.minecraft.client.model.HierarchicalModel}。
 *
 * <p>26.1.2 的模型体系变化：</p>
 * <ul>
 *   <li>{@code HierarchicalModel} / {@code BasicEntityModel} 被删除；</li>
 *   <li>{@code EntityModel<T>} 的泛型参数由「实体」改为「渲染状态」；</li>
 *   <li>{@code setupAnim} 由 4 参数改为单参数（渲染状态）。</li>
 * </ul>
 *
 * <p>本类保留旧式模型最常用的两个能力：</p>
 * <ul>
 *   <li>{@link #animate} —— 按 1.21.1 的语义把关键帧动画应用到模型骨架上
 *       （{@code AnimationDefinition.bake(root).apply(state, ageInTicks, speed)}）；</li>
 *   <li>{@code setupAnim(BMRenderState)} —— 默认空实现，实际姿态由Bloxy渲染器
 *       直接调用各模型自己的多参数 {@code setupAnim} 完成。</li>
 * </ul>
 *
 * @param <T> 实体类型
 */
public class BMHierarchicalModel<T extends Entity> extends EntityModel<BMRenderState<T>> {

    /** 1.21.1 {@code EntityModel.riding} 的兼容字段（26.1.2 已移除） */
    public boolean riding;

    public BMHierarchicalModel() {
        super(null, RenderTypes::entityCutout);
    }

    public BMHierarchicalModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    public BMHierarchicalModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }

    /**
     * 26.1.2 渲染管线入口：把新管线的单参数 {@code setupAnim(state)} 桥接回
     * Bloxy 模型原有的 6 参数 {@code setupAnim(entity, ...)}，保证动画正常播放。
     */
    @Override
    public void setupAnim(BMRenderState<T> state) {
        if (state.entity != null) {
            this.setupAnim(state.entity, state.walkAnimationPos, state.walkAnimationSpeed,
                    state.ageInTicks, state.netHeadYaw, state.headPitch);
        }
    }

    /** 1.21.1 {@code EntityModel.setupAnim} 的等价签名，由具体模型覆写。 */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    /**
     * 1.21.1 {@code HierarchicalModel.animate} 的等价实现。
     *
     * @param animationState     动画状态（由实体提供）
     * @param animationDefinition 动画定义
     * @param ageInTicks         模型动画时间
     * @param speed              播放速度
     */
    public void animate(AnimationState animationState, AnimationDefinition animationDefinition, float ageInTicks, float speed) {
        if (animationState != null && animationState.isStarted() && animationDefinition != null) {
            animationDefinition.bake(this.root).apply(animationState, ageInTicks, speed);
        }
    }

    /** 1.21.1 {@code HierarchicalModel.animateWalk} 的等价实现。 */
    protected void animateWalk(AnimationDefinition animationDefinition, float limbSwing, float limbSwingAmount, float speed, float scale) {
        animationDefinition.bake(this.root).applyWalk(limbSwing, limbSwingAmount, speed, scale);
    }

    /** 1.21.1 {@code HierarchicalModel.applyStatic} 的等价实现。 */
    protected void applyStatic(AnimationDefinition animationDefinition) {
        animationDefinition.bake(this.root).applyStatic();
    }
}
