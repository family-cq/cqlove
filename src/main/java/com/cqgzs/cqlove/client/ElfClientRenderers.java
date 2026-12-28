package com.cqgzs.cqlove.client;

import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.entity.ElfEntities;
import com.cqgzs.cqlove.entity.ElfEntity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * 精灵的占位客户端渲染器：真正的几何绘制由 {@link ClientElves} 在
 * {@code SubmitCustomGeometryEvent} 里统一提交，这里只负责让实体渲染调度器有对应渲染器
 * （保留默认的名字牌/拴绳提交逻辑）。
 */
@EventBusSubscriber(modid = PlatformMods.MODID, value = Dist.CLIENT)
public final class ElfClientRenderers {

    private ElfClientRenderers() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ElfEntities.ELF.get(), Dummy::new);
        event.registerEntityRenderer(ElfEntities.HELL_ELF.get(), Dummy::new);
        event.registerEntityRenderer(ElfEntities.END_ELF.get(), Dummy::new);
    }

    /** 占位渲染器：不提交任何模型几何（几何统一在 ClientElves 绘制） */
    public static final class Dummy extends EntityRenderer<ElfEntity, EntityRenderState> {
        public Dummy(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public EntityRenderState createRenderState() {
            return new EntityRenderState();
        }
    }
}
