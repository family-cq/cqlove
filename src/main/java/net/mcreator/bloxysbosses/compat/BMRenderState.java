package net.mcreator.bloxysbosses.compat;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Bloxy（Cataclysm）实体渲染状态 —— 26.1.2 兼容层。
 *
 * <p>26.1.2 把实体渲染改成 render-state + submit 管线：渲染器不再直接拿到实体，
 * 而是在 {@code extractRenderState} 阶段把需要的数据拷贝到 RenderState。
 * 但Bloxy的模型与渲染层大量依赖「实体对象」本身（动画状态、装备、特殊字段），
 * 因此这里保留一个实体引用，让旧式模型代码可以照常工作。</p>
 *
 * <p>继承 {@link HumanoidRenderState}（它是 {@code LivingEntityRenderState} 的子类），
 * 以便同时用于 {@code MobRenderer}、{@code HumanoidMobRenderer} 与
 * {@code HumanoidArmorLayer}（后者要求 {@code HumanoidRenderState}）。</p>
 *
 * @param <T> 实体类型
 */
public class BMRenderState<T extends Entity> extends HumanoidRenderState {

    /** 渲染用的实体引用（旧式模型直接读取它的字段） */
    public T entity;

    /** 头部朝向（弧度） */
    public float netHeadYaw;

    /** 头部俯仰（弧度） */
    public float headPitch;
}
