package net.mcreator.bloxysbosses.compat;

import java.util.function.Function;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/**
 * 26.1.2 兼容基类，替代 1.21.1 已被删除的 {@code net.minecraft.client.model.BasicEntityModel}。
 *
 * <p>Bloxy（及 Lionfish）的 {@code AdvancedEntityModel} 体系使用自己的 {@code BasicModelPart}
 * 骨架副本，完全不依赖 MC 的 {@code ModelPart}，因此这里的 root 允许为 {@code null}。
 * 实际渲染由 {@code AdvancedEntityModel} 子类自行实现，不依赖 MC 的
 * {@code Model.renderToBuffer}。</p>
 *
 * @param <T> 实体类型
 */
public class BMBasicEntityModel<T extends Entity> extends EntityModel<BMRenderState<T>> {

    public int textureWidth = 64;
    public int textureHeight = 32;

    /** 1.21.1 {@code EntityModel.riding} 的兼容字段（26.1.2 已移除） */
    public boolean riding;

    public BMBasicEntityModel() {
        super(null, RenderTypes::entityCutout);
    }

    public BMBasicEntityModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    public BMBasicEntityModel(ModelPart root, Function<Identifier, RenderType> renderType) {
        super(root, renderType);
    }

    @Override
    public void setupAnim(BMRenderState<T> state) {
    }
}
