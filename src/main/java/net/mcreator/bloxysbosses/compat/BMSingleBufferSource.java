package net.mcreator.bloxysbosses.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * 单缓冲适配器：把 {@link MultiBufferSource} 收敛到唯一的 {@link VertexConsumer}。
 *
 * <p>26.1.2 的渲染管线只提供单个 {@code VertexConsumer}（见
 * {@code SubmitNodeCollector.submitCustomGeometry}），而Bloxy 1.21.1 的渲染代码
 * 习惯用 {@code MultiBufferSource.getBuffer(renderType)} 按类型取缓冲。
 * 这里把两类调用统一到同一个 consumer 上 —— 前提是同一个渲染器只使用
 * 顶点格式相同的渲染类型（Bloxy的实体渲染基本都走 {@code NEW_ENTITY} 格式）。</p>
 */
public final class BMSingleBufferSource implements MultiBufferSource {

    private final VertexConsumer consumer;

    public BMSingleBufferSource(VertexConsumer consumer) {
        this.consumer = consumer;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return this.consumer;
    }
}
