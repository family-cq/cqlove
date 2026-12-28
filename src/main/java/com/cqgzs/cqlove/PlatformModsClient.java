package com.cqgzs.cqlove;

import com.cqgzs.cqlove.client.TitleMenuCustomizer;
import com.cqgzs.cqlove.client.WindowIconSetter;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = PlatformMods.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = PlatformMods.MODID, value = Dist.CLIENT)
public class PlatformModsClient {
    public PlatformModsClient(ModContainer container) {



        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(TitleMenuCustomizer::onScreenInit);
        // 客户端每渲染帧驱动一次：Xaero 是每帧写 1 个区块，按帧计数才能准确判断“地图写完了”
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderFrameEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientMapState.onFrame());
        // 退出世界时把临时提升的视距还原，避免影响玩家后续游戏
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> {
            com.cqgzs.cqlove.client.ClientMapState.reset();
            com.cqgzs.cqlove.client.MagicClientData.clear();
            com.cqgzs.cqlove.client.MagicClientFx.clear();
            // 虚拟特效实体是本客户端自己建的，退出世界必须整体收掉
            com.cqgzs.cqlove.client.ClientVisualFx.clear();
            // 电弧列表同理：换维度/退服不清理的话，旧世界的雷会残留到新世界
            com.cqgzs.cqlove.client.ClientArcs.clear();
            // 风之翼渲染层状态：退出世界清空
            com.cqgzs.cqlove.client.ClientWingsLayer.clear();
            // 龙卷风特效（风系/水系）：退出世界清空
            com.cqgzs.cqlove.client.ClientTornadoLayer.clear();
            // 精灵模型资源缓存
            com.cqgzs.cqlove.client.ElfAssets.clear();
            com.cqgzs.cqlove.client.ClientElves.clear();
        });
        // 电弧：每 tick 推进寿命 + 每 2 tick 重新抖一次形状（纯客户端列表，不建实体）
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientArcs.tick());
        // 开发期自检（仅 CQLOVE_ARC_TEST 环境变量存在时启用）：进世界自动放测试电弧
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn e) ->
                com.cqgzs.cqlove.client.ClientArcs.armAutoTest());
        // 开发期自检：翅膀改为渲染层后，用 CQLOVE_WINGS_TEST 给本地玩家挂翅膀标志以便截图验证
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn e) -> {
            if (System.getenv("CQLOVE_WINGS_TEST") != null
                    && net.minecraft.client.Minecraft.getInstance().player != null) {
                com.cqgzs.cqlove.client.MagicClientFx.accept(
                        new com.cqgzs.cqlove.network.MagicFxPayload(
                                net.minecraft.client.Minecraft.getInstance().player.getUUID(), 1));
            }
        });
        // 电弧：关卡提交阶段直接提交几何。不经过实体表，绕开「实体所在区块段必须在视锥里」的硬关卡
        NeoForge.EVENT_BUS.addListener(com.cqgzs.cqlove.client.ClientArcs::render);
        // 临时调试：F9 在视线前方 10 格放一条本地测试电弧（不经服务端、不经网络），
        // 用来单独确认「渲染管线能不能画出电弧」，排障完可整段删掉
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.InputEvent.Key e) -> {
            if (e.getAction() == org.lwjgl.glfw.GLFW.GLFW_PRESS
                    && e.getKey() == org.lwjgl.glfw.GLFW.GLFW_KEY_F9) {
                com.cqgzs.cqlove.client.ClientArcs.debugTestBolt();
            }
        });
        // 虚拟特效实体：每 tick 清理过期项（服务端 remove 包丢失 / 中途退服的兜底）
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientVisualFx.tick());
        // 风之翼：每 tick 推进动画相位（奔跑/加速时 2 倍速）—— 渲染层方案
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientWingsLayer.tick());
        // 风之翼：关卡提交阶段直接提交几何（绕开实体渲染的所有坑）
        NeoForge.EVENT_BUS.addListener(com.cqgzs.cqlove.client.ClientWingsLayer::render);
        // 龙卷风（风系旋风/水系洪卷）：每 tick 推进旋转 + 关卡提交阶段画几何
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientTornadoLayer.tick());
        NeoForge.EVENT_BUS.addListener(com.cqgzs.cqlove.client.ClientTornadoLayer::render);
        // 精灵生物（小精灵/地狱精灵/末地精灵）：关卡提交阶段直接提交自建骨骼模型几何
        // 精灵动画相位：每 tick 按真实位移推进走路、按攻击事件倒计时攻击
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.ClientElves.tick());
        NeoForge.EVENT_BUS.addListener(com.cqgzs.cqlove.client.ClientElves::render);
        // 魔法世界：每 tick 处理 Z/X/C/V 技能按键与冷却倒计时
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) ->
                com.cqgzs.cqlove.client.MagicKeybinds.onClientTick());
        // 摄魄控心：Alt 状态 + 鼠标「按下沿」。单次快速点击也会漏掉 tick 轮询，必须走输入事件
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.InputEvent.Key e) ->
                com.cqgzs.cqlove.client.MindControlInput.onKey(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre e) ->
                com.cqgzs.cqlove.client.MindControlInput.onMouseButton(e));
        // 拘灵遣将：Alt + 右键吸收 / 左键放出（与摄魄控心同一套输入事件，服务端按各自的技能状态分流）
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.InputEvent.Key e) ->
                com.cqgzs.cqlove.client.CurseControlInput.onKey(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre e) ->
                com.cqgzs.cqlove.client.CurseControlInput.onMouseButton(e));
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        PlatformMods.LOGGER.info("HELLO FROM CLIENT SETUP");
        PlatformMods.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        // 窗口/任务栏图标必须在窗口创建后、主线程上设置
        event.enqueueWork(WindowIconSetter::apply);
    }

    /**
     * 给所有玩家皮肤（宽臂/细臂）挂上魔法跟随特效层：
     * 翅膀和法阵直接画在玩家模型上（像披风一样贴身），不再有实体追位置的延迟。
     */
    @SubscribeEvent
    static void onAddLayers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.world.entity.player.PlayerModelType skin : event.getSkins()) {
            net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> renderer =
                    event.getPlayerRenderer(skin);
            if (renderer != null) {
                renderer.addLayer(new com.cqgzs.cqlove.client.PlayerFxLayer(renderer));
            }
        }
    }

    /**
     * 注册电弧自建渲染管线（着色器与原版 LIGHTNING 相同，但关闭背面剔除）。
     * 管线必须注册才会被预编译，否则第一次画的时候会拿不到着色器。
     */
    @SubscribeEvent
    static void onRegisterPipelines(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent event) {
        event.registerPipeline(com.cqgzs.cqlove.client.ClientArcs.ARC_PIPELINE);
    }

    /**
     * 渲染状态扩展：把每个玩家的特效开关位（MagicClientFx 缓存）与超阶施法圆环写进 AvatarRenderState，
     * PlayerFxLayer 渲染时直接读，不需要在渲染线程回查实体。
     */
    @SubscribeEvent
    static void onRegisterRenderStateModifiers(
            net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier() {
            @Override
            public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity>
            void accept(T avatar, net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
                state.setRenderData(com.cqgzs.cqlove.client.MagicClientFx.FLAGS_KEY,
                        com.cqgzs.cqlove.client.MagicClientFx.flagsOf(avatar.getUUID()));
                // 圆环跟着超阶技能持续时间走：没有/已过期时传 null，setRenderData 会把键移除（避免渲染状态复用留脏数据）
                state.setRenderData(com.cqgzs.cqlove.client.MagicClientFx.CAST_RING_KEY,
                        com.cqgzs.cqlove.client.MagicClientFx.castRingOf(avatar.getUUID()));
                // 心灵系圆圈：同样贴身绘制，按样式分别缓存，客户端本地倒计时
                state.setRenderData(com.cqgzs.cqlove.client.MagicClientFx.CIRCLES_KEY,
                        com.cqgzs.cqlove.client.MagicClientFx.circlesOf(avatar.getUUID()));
            }
        });
    }
}
