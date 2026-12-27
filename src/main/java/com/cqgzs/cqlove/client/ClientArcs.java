package com.cqgzs.cqlove.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4fc;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.network.ArcPayload;

/**
 * 客户端电弧特效：收到 {@link ArcPayload} 后自己长折线、自己抖动、自己画。
 *
 * <p><b>为什么不再用实体渲染</b>：原版 {@code LevelRenderer.extractVisibleEntities} 里有一条硬关卡——
 * 实体所在的 16³ 区块段必须「已编译且在视锥内」（{@code isSectionCompiledAndVisible}），否则整个实体被跳过，
 * 连渲染器都不会被调用。雷电是横跨 40 多格的长条，实体原点只能二选一：
 * 放落点上空（抬头才渲染，平视就整条消失）或放地面（几何再往上画）。
 * 两种情况都会出现「看不到闪电」，而且不报任何错。</p>
 *
 * <p>所以改成在 {@link SubmitCustomGeometryEvent}（每帧关卡提交阶段，NeoForge 提供）里直接提交几何：
 * 不进实体表、不进 tick 表、不过视锥关卡、不需要注册 EntityType / EntityRenderer，
 * 一条雷一次 {@code submitCustomGeometry} 画完，几何顶点用「相机相对坐标」输出，天然不受段可见性影响。</p>
 *
 * <p>形状依旧是程序化长出来的（中点位移细分 + 递归分叉 + 每 2 tick 换种子抖动），
 * 亮度依旧是「冷紫外晕 + 纯白细芯」两层加法混合。</p>
 */
public final class ClientArcs {

    /** 同时在场的电弧上限：狂舞一次 15 条，加上地面扩散环也不会超过这个数，超出就丢最老的 */
    private static final int MAX_BOLTS = 160;

    /** 抖动间隔（tick）：1 太快像频闪，3 会明显看出「一张图」，2 最接近电弧的视觉残留 */
    private static final int JITTER_TICKS = 2;

    /**
     * 自建渲染管线：着色器/混合与原版 {@code RenderPipelines.LIGHTNING} 完全一致
     * （POSITION_COLOR + 加法混合 + 雾），唯一区别是 {@code withCull(false)}。
     *
     * <p><b>为什么要自己建</b>：原版 LIGHTNING 管线没关背面剔除（{@code RenderPipeline.build()}
     * 里 {@code cull.orElse(true)}），所以原版 {@code LightningBoltRenderer} 才会把每个面画 4 遍
     * （4 种绕向排列）来绕剔除。我们只在视线一侧画一条带子，整条雷的绕向是同一侧 ——
     * 只要相机转到另一边，所有四边形全是背面，被剔除得一根都不剩。
     * 关掉剔除后一个面画一次就够，还省一半顶点。</p>
     */
    public static final RenderPipeline ARC_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(net.minecraft.resources.Identifier.fromNamespaceAndPath("cqlove", "pipeline/arc"))
            .withVertexShader("core/rendertype_lightning")
            .withFragmentShader("core/rendertype_lightning")
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(false)
            .build();

    /** 外晕宽度是芯线的几倍 */
    private static final float GLOW_WIDTH = 3.0F;
    /** 外晕颜色：偏冷的蓝紫，贴近现实长间隙放电的色温 */
    private static final float GLOW_R = 0.58F;
    private static final float GLOW_G = 0.74F;
    private static final float GLOW_B = 1.00F;
    /** 外晕不透明度（基准值，实际按 {@link #GLOW_LAYERS} 分层叠出渐变） */
    private static final float GLOW_ALPHA = 0.32F;
    /**
     * 外晕分层截面：{宽度倍率, 亮度倍率}，从最外层到最内层。
     *
     * <p>单层等宽等透明度的带子截面没有任何衰减，看起来是一块边缘硬直的「玻璃板/方块」。
     * 改成由外向内逐层变窄变亮的 4 层带子，加法混合下自动叠成
     * 「边缘几乎透明 → 越靠中芯越亮」的柔和横向渐变，截面近似高斯衰减。</p>
     */
    private static final float[][] GLOW_LAYERS = {
            {1.00F, 0.22F},
            {0.74F, 0.26F},
            {0.50F, 0.30F},
            {0.28F, 0.24F},
    };
    /** 内芯不透明度 */
    private static final float CORE_ALPHA = 0.95F;
    /** 距离补偿：14 格内不加宽，之后线性放大最多 2.4 倍（保证远处还看得见一条线） */
    private static final float DIST_REF = 14.0F;
    private static final float DIST_MAX = 0.3F;
    /** 芯线最小半宽：短电弧（1~2 格）按原始粗细画出来不到一个像素，给个下限 */
    private static final float MIN_CORE = 0.022F;

    private static final float[] NO_SEGMENTS = new float[0];

    private static final List<Bolt> BOLTS = new ArrayList<>();

    /**
     * 自建渲染类型：管线用 {@link #ARC_PIPELINE}（着色器/加法混合与原版一致，但不剔除背面），
     * 输出目标保持默认的<b>主目标</b>。
     *
     * <p>不能用 {@code RenderTypes.lightning()} 有两个原因：</p>
     * <ol>
     *   <li>它的管线开着背面剔除（见 {@link #ARC_PIPELINE} 的注释），我们的带子会被整条剔除；</li>
     *   <li>它的 RenderSetup 写死了 {@code OutputTarget.WEATHER_TARGET}：开「极佳/精美」画质时会
     *       真去画天气缓冲，而天气缓冲是先画雨再整体合成的，我们在特性阶段画进去的内容会被覆盖掉。</li>
     * </ol>
     */
    private static RenderType arcType;

    /** 只打一次日志：用来确认「包收到了 / 提交了 / 真的画了」三个环节，不刷屏 */
    private static boolean loggedReceive;
    private static boolean loggedRender;
    private static boolean loggedDraw;

    /** 自动自检倒计时（tick）：只在设置了环境变量 CQLOVE_ARC_TEST 时启用，见 {@link #armAutoTest()} */
    private static int autoTestDelay = -1;
    /** 自检截图倒计时（tick）：电弧出现后等几帧再截，确保它已经画进主缓冲 */
    private static int autoShotDelay = -1;
    /** 自检截图序号：每次换文件名，不会被覆盖 */
    private static int shotIndex;

    /**
     * 开发期自检：进世界 3 秒后开始，每 3 秒在镜头前放一组测试电弧（需要环境变量 {@code CQLOVE_ARC_TEST}）。
     * 用来在不手按 F9 的情况下验证渲染链路，正常游玩不会触发。
     */
    public static void armAutoTest() {
        autoTestDelay = System.getenv("CQLOVE_ARC_TEST") != null ? 60 : -1;
    }

    private ClientArcs() {
    }

    /** 电弧渲染类型（懒初始化：RenderSetup 依赖客户端已启动） */
    private static RenderType arcType() {
        if (arcType == null) {
            arcType = RenderType.create("cqlove_arc",
                    RenderSetup.builder(ARC_PIPELINE).createRenderSetup());
        }
        return arcType;
    }

    /** 客户端：收到一条电弧描述包 */
    public static void accept(ArcPayload payload) {
        if (!loggedReceive) {
            loggedReceive = true;
            PlatformMods.LOGGER.info("[cqlove][arc] 收到第一条电弧包 ({}, {}, {}) -> ({}, {}, {}) 粗 {} 分叉 {} 寿命 {}",
                    payload.x0(), payload.y0(), payload.z0(),
                    payload.x1(), payload.y1(), payload.z1(),
                    payload.thickness(), payload.branches(), payload.lifeTicks());
        }
        spawn(new Vec3(payload.x0(), payload.y0(), payload.z0()),
                new Vec3(payload.x1(), payload.y1(), payload.z1()),
                payload.thickness(), payload.branches(), payload.lifeTicks(), payload.seed(),
                payload.followEntityId());
    }

    /**
     * 往列表里加一条电弧（收包和本地测试共用）。
     * 立刻生成一次几何，不等下一 tick，避免「雷已经劈完了才出现」。
     */
    public static void spawn(Vec3 from, Vec3 to, float thickness, int branches, int lifeTicks, long seed) {
        spawn(from, to, thickness, branches, lifeTicks, seed, 0);
    }

    /**
     * @param followEntityId 0 表示 {@code from/to} 是世界绝对坐标；非 0 时表示 {@code from/to}
     *                       是相对该实体脚底坐标的偏移量，渲染时每帧用实体插值位置重新定位。
     */
    public static void spawn(Vec3 from, Vec3 to, float thickness, int branches, int lifeTicks, long seed,
                             int followEntityId) {
        if (from.distanceToSqr(to) < 1.0E-4D) {
            return;
        }
        Bolt bolt = new Bolt(from, to, thickness, branches, lifeTicks, seed, followEntityId);
        bolt.rebuild();
        BOLTS.add(bolt);
        halo(bolt);
        while (BOLTS.size() > MAX_BOLTS) {
            BOLTS.remove(0);
        }
    }

    /**
     * 跟随电弧的锚点：取实体当前帧的插值位置（脚底坐标）。
     * 用插值而不是 tick 末尾的静态坐标，快速移动时雷环与玩家画面位置严格对齐，不会滞后一帧。
     */
    private static Vec3 resolveAnchor(int entityId, float partialTick, Vec3 fallback) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            Entity entity = mc.level.getEntity(entityId);
            if (entity != null) {
                return entity.getPosition(partialTick);
            }
        }
        return fallback;
    }

    /**
     * 首帧沿主线撒一排电火花。
     *
     * <p>两个作用：① 电弧周围有游离光点，观感更像放电；② 万一几何带子在某种画质/驱动下没画出来，
     * 这一排火花至少说明「包到了、位置对」，不会出现「屏幕上什么都没有」的误判。</p>
     */
    private static void halo(Bolt bolt) {
        net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        float[] s = bolt.segs;
        Vec3 origin = bolt.worldOrigin(1.0F);
        for (int i = 0; i + 6 < s.length; i += 21) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    origin.x + s[i], origin.y + s[i + 1], origin.z + s[i + 2],
                    0.0D, 0.0D, 0.0D);
        }
    }

    /**
     * 临时调试用（F9）：不经过服务端、不经过网络，直接在镜头正前方 4 格放一组粗电弧。
     *
     * <p>用途是把「渲染管线能不能画出电弧」和「技能/发包是否正常」彻底分开：
     * 按 F9 看得到 → 渲染没问题，剩下的只是技能侧参数；看不到 → 渲染管线本身有问题。</p>
     *
     * <p>位置刻意贴脸（4 格、齐眼高、上下各留几格），既不在地形里也不可能偏出视野；
     * 粗细 0.12（外晕约 1 格宽）、寿命 6 秒，正常绝对不会漏看。</p>
     */
    public static void debugTestBolt() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        Vec3 eye = mc.player.getEyePosition();
        Vec3 base = eye.add(mc.player.getLookAngle().scale(4.0D));
        long seed = mc.level.getRandom().nextLong();
        // 主雷：6 格高、粗、多分叉；两条旁雷错开一点，形成「一束」
        spawn(base.add(0.0D, 6.0D, 0.0D), base.add(0.0D, -1.0D, 0.0D), 0.12F, 10, 120, seed);
        spawn(base.add(1.3D, 5.0D, 0.8D), base.add(1.3D, 0.0D, 0.8D), 0.07F, 6, 120, seed * 31L + 7L);
        spawn(base.add(-1.3D, 5.0D, -0.8D), base.add(-1.3D, 0.0D, -0.8D), 0.07F, 6, 120, seed * 17L + 3L);
        PlatformMods.LOGGER.info("[cqlove][arc] 本地测试电弧已生成于 {}（相机 {}）", base, eye);
    }

    /**
     * 自检截图：把主渲染目标直接存到 {@code run/client/screenshots/} 下。
     * 只在环境变量 {@code CQLOVE_ARC_TEST} 的自检流程里调用，用来「不看屏幕也能确认画出来了」。
     */
    private static void snapshot() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        try {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "arc_selftest_" + (shotIndex++) + ".png",
                    mc.getMainRenderTarget(), 1, c -> {
                    });
            PlatformMods.LOGGER.info("[cqlove][arc] 自检截图已发起（第 {} 张）", shotIndex);
        } catch (Throwable t) {
            PlatformMods.LOGGER.warn("[cqlove][arc] 自检截图失败", t);
        }
    }

    /** 客户端每 tick：推进寿命，每 2 tick 重新抖一次形状 */
    public static void tick() {
        if (autoTestDelay > 0) {
            autoTestDelay--;
            if (autoTestDelay == 0) {
                debugTestBolt();
                autoShotDelay = 8;
                autoTestDelay = 60;
            }
        }
        if (autoShotDelay > 0) {
            autoShotDelay--;
            if (autoShotDelay == 0) {
                snapshot();
            }
        }
        for (int i = BOLTS.size() - 1; i >= 0; i--) {
            Bolt bolt = BOLTS.get(i);
            bolt.age++;
            if (bolt.age > bolt.life) {
                BOLTS.remove(i);
                continue;
            }
            if (bolt.age % JITTER_TICKS == 0) {
                bolt.rebuild();
            }
        }
    }

    /** 退出世界 / 切维度：全部清掉 */
    public static void clear() {
        BOLTS.clear();
    }

    // ------------------------------------------------------------------
    // 渲染
    // ------------------------------------------------------------------

    /** 关卡提交阶段：把所有电弧一次性提交成自定义几何（顶点为相机相对坐标） */
    public static void render(SubmitCustomGeometryEvent event) {
        if (BOLTS.isEmpty()) {
            return;
        }
        Bolt[] bolts = BOLTS.toArray(new Bolt[0]);
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        if (!loggedRender) {
            loggedRender = true;
            Bolt first = bolts[0];
            PlatformMods.LOGGER.info("[cqlove][arc] 电弧已进入提交阶段：本次 {} 条，首条距相机 {} 格、{} 段",
                    bolts.length,
                    String.format("%.2f", Math.sqrt(first.from.distanceToSqr(cam))),
                    first.segs.length / 7);
        }
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), arcType(),
                (pose, buffer) -> {
                    Matrix4fc matrix = pose.pose();
                    int drawn = 0;
                    for (Bolt bolt : bolts) {
                        drawn += drawBolt(matrix, buffer, bolt, cam, partialTick);
                    }
                    // 真正执行到这一步才说明「提交的几何被渲染器拿去画了」，只打一次
                    if (!loggedDraw) {
                        loggedDraw = true;
                        PlatformMods.LOGGER.info("[cqlove][arc] 电弧几何已绘制：{} 条 / {} 段 / 输出目标 {}",
                                bolts.length, drawn, arcType().outputTarget());
                    }
                });
    }

    /** 画一条雷，返回实际画出的段数（仅用于调试日志） */
    private static int drawBolt(Matrix4fc matrix, VertexConsumer buffer, Bolt bolt, Vec3 cam, float partialTick) {
        float[] segments = bolt.segs;
        if (segments.length == 0) {
            return 0;
        }
        float alpha = bolt.fade();
        if (alpha <= 0.02F) {
            return 0;
        }
        // 原点相对相机：poseStack 是相机空间，顶点直接按「世界坐标 - 相机坐标」输出
        // 跟随模式：from 存的是相对实体脚底的偏移，这里每帧叠加实体插值位置
        Vec3 origin = bolt.worldOrigin(partialTick);
        float ox = (float) (origin.x - cam.x);
        float oy = (float) (origin.y - cam.y);
        float oz = (float) (origin.z - cam.z);
        float dist = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
        float distScale = Math.min(DIST_MAX, Math.max(1.0F, dist / DIST_REF));
        float core = Math.max(bolt.thickness, MIN_CORE);

        // 先画外晕（宽、暗、多层渐变截面），再画内芯（窄、白）：加法混合下顺序不影响结果
        drawGlow(matrix, buffer, segments, ox, oy, oz,
                core * GLOW_WIDTH * distScale,
                GLOW_R, GLOW_G, GLOW_B, alpha * GLOW_ALPHA);
        drawLayer(matrix, buffer, segments, ox, oy, oz,
                core * distScale,
                1.0F, 1.0F, 1.0F, alpha * CORE_ALPHA);
        return segments.length / 7;
    }

    /**
     * 画多层渐变外晕：按 {@link #GLOW_LAYERS} 由外向内逐层变窄变亮，
     * 加法混合下叠出柔和的横向衰减，替代单层带子的硬边缘。
     */
    private static void drawGlow(Matrix4fc matrix, VertexConsumer buffer, float[] segments,
                                 float originX, float originY, float originZ,
                                 float width, float r, float g, float b, float alpha) {
        for (float[] layer : GLOW_LAYERS) {
            drawLayer(matrix, buffer, segments, originX, originY, originZ,
                    width * layer[0], r, g, b, alpha * layer[1]);
        }
    }

    /**
     * 把整条雷的每一段都画成一条面向相机的带子。
     *
     * @param coreWidth 芯线半宽（格），段内再乘上该段自己的层级倍率
     */
    private static void drawLayer(Matrix4fc matrix, VertexConsumer buffer, float[] segments,
                                  float originX, float originY, float originZ,
                                  float coreWidth, float r, float g, float b, float alpha) {
        for (int i = 0; i + 6 < segments.length; i += 7) {
            float px = originX + segments[i];
            float py = originY + segments[i + 1];
            float pz = originZ + segments[i + 2];
            float qx = originX + segments[i + 3];
            float qy = originY + segments[i + 4];
            float qz = originZ + segments[i + 5];
            float halfWidth = coreWidth * segments[i + 6];

            float dx = qx - px;
            float dy = qy - py;
            float dz = qz - pz;
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 1.0E-5F) {
                continue;
            }
            dx /= len;
            dy /= len;
            dz /= len;

            // 段中点到相机的方向（相机就在相机空间原点）
            float mx = (px + qx) * 0.5F;
            float my = (py + qy) * 0.5F;
            float mz = (pz + qz) * 0.5F;
            float cx = -mx;
            float cy = -my;
            float cz = -mz;
            float cl = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
            if (cl < 1.0E-4F) {
                continue;
            }
            cx /= cl;
            cy /= cl;
            cz /= cl;

            // 侧向量 = 线段方向 × 视线方向
            float sx = dy * cz - dz * cy;
            float sy = dz * cx - dx * cz;
            float sz = dx * cy - dy * cx;
            float sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-4F) {
                // 视线几乎与线段平行（顺着雷往下看），退化时换一个垂直方向
                sx = -dz;
                sy = 0.0F;
                sz = dx;
                sl = (float) Math.sqrt(sx * sx + sz * sz);
                if (sl < 1.0E-4F) {
                    sx = 1.0F;
                    sy = 0.0F;
                    sz = 0.0F;
                    sl = 1.0F;
                }
            }
            sx = sx / sl * halfWidth;
            sy = sy / sl * halfWidth;
            sz = sz / sl * halfWidth;

            quad(matrix, buffer, px - sx, py - sy, pz - sz,
                    qx - sx, qy - sy, qz - sz,
                    qx + sx, qy + sy, qz + sz,
                    px + sx, py + sy, pz + sz, r, g, b, alpha);
        }
    }

    private static void quad(Matrix4fc matrix, VertexConsumer buffer,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float r, float g, float b, float alpha) {
        buffer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, alpha);
        buffer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, alpha);
    }

    // ------------------------------------------------------------------
    // 一条电弧的数据与几何生成
    // ------------------------------------------------------------------

    /** 一条电弧：世界坐标起点/终点 + 本地存储的折线 + 寿命 */
    private static final class Bolt {

        private final Vec3 from;
        private final Vec3 to;
        private final float thickness;
        private final int branches;
        private final int life;
        private final long seed;
        /** 0 = 静态世界坐标；非 0 = 跟随该实体，from/to 为相对实体脚底的偏移 */
        private final int followEntityId;
        /** 实体暂时取不到时的兜底锚点（生成时实体所在位置） */
        private final Vec3 anchorFallback;
        private int age;
        /** 每段 7 个 float：起点 xyz、终点 xyz、宽度倍率；坐标相对 {@link #from} */
        private float[] segs = NO_SEGMENTS;

        private Bolt(Vec3 from, Vec3 to, float thickness, int branches, int life, long seed, int followEntityId) {
            this.from = from;
            this.to = to;
            this.thickness = Math.max(0.008F, thickness);
            // 分叉散发减半：技能侧传入的分叉数直接砍半，实机观感「分叉太多」
            this.branches = Math.max(0, branches) / 2;
            this.life = Math.max(2, life);
            this.seed = seed;
            this.followEntityId = followEntityId;
            Vec3 initial = followEntityId == 0 ? null : resolveAnchor(followEntityId, 1.0F, null);
            this.anchorFallback = initial == null ? Vec3.ZERO : initial;
        }

        /** 这一帧电弧起点的世界坐标（跟随模式会叠加实体插值位置） */
        private Vec3 worldOrigin(float partialTick) {
            if (this.followEntityId == 0) {
                return this.from;
            }
            Vec3 anchor = resolveAnchor(this.followEntityId, partialTick, this.anchorFallback);
            return anchor.add(this.from);
        }

        /**
         * 整体淡出曲线：前 35% 保持全亮（雷落下那一下最刺眼），
         * 之后按平方衰减，尾巴收得干净，不会「啪一下消失」。
         */
        private float fade() {
            float t = (float) this.age / Math.max(1, this.life);
            if (t < 0.35F) {
                return 1.0F;
            }
            float k = (t - 0.35F) / 0.65F;
            return Math.max(0.0F, 1.0F - k * k);
        }

        private void rebuild() {
            // 同一个 (seed, age/2) 一定能长出同一条雷；age 递增就换形状 → 抖动
            Random rnd = new Random(this.seed * 0x9E3779B97F4A7C15L + this.age / JITTER_TICKS);
            Vec3 end = this.to.subtract(this.from);
            double len = end.length();
            if (len < 0.05D) {
                this.segs = NO_SEGMENTS;
                return;
            }

            // 段数随长度走：短雷 8 段，40 格的天雷 32 段（每段约 1.2 格，折角才自然）
            int depth = clamp((int) Math.round(Math.log(len) / Math.log(2.0D)), 3, 5);
            ArrayList<Float> out = new ArrayList<>(512);

            ArrayList<Vec3> main = subdivide(Vec3.ZERO, end, rnd, depth);
            collect(main, 1.0F, out);

            // 分叉：从中段开始，避开最靠近两端的部分（端点的分叉看着很假）
            int first = Math.max(1, main.size() / 6);
            int last = main.size() - 2;
            int grown = 0;
            for (int i = first; i < last && grown < this.branches; i++) {
                // 靠下的位置更容易分叉，像真实雷先从云里炸开再往下收
                if (rnd.nextDouble() > 0.45D) {
                    continue;
                }
                grown++;
                growBranch(main.get(i), main.get(i + 1).subtract(main.get(i)), 1.0F, rnd, out, 1, len);
            }

            float[] flat = new float[out.size()];
            for (int i = 0; i < flat.length; i++) {
                flat[i] = out.get(i);
            }
            this.segs = flat;
        }
    }

    /**
     * 中点位移细分：每轮把每段劈成两半，中点在「垂直于该段」的平面内随机偏移，
     * 偏移幅度每轮衰减（0.55），所以整体走向不会被破坏，只是越来越「毛」。
     */
    private static ArrayList<Vec3> subdivide(Vec3 a, Vec3 b, Random rnd, int rounds) {
        ArrayList<Vec3> points = new ArrayList<>();
        points.add(a);
        points.add(b);
        double amp = a.distanceTo(b) * 0.10D;
        for (int r = 0; r < rounds; r++) {
            ArrayList<Vec3> next = new ArrayList<>(points.size() * 2 - 1);
            next.add(points.get(0));
            for (int i = 0; i < points.size() - 1; i++) {
                Vec3 p = points.get(i);
                Vec3 q = points.get(i + 1);
                Vec3 dir = q.subtract(p);
                double segLen = dir.length();
                if (segLen > 1.0E-5D) {
                    Vec3 mid = p.add(q).scale(0.5D);
                    Vec3 offset = perpendicular(dir.scale(1.0D / segLen), rnd)
                            .scale((rnd.nextDouble() * 2.0D - 1.0D) * amp);
                    next.add(mid.add(offset));
                } else {
                    next.add(p);
                }
                next.add(q);
            }
            points = next;
            amp *= 0.55D;
        }
        return points;
    }

    /** 从主线的某一段长出一条分叉；depth<2 时还可能再分一次 */
    private static void growBranch(Vec3 start, Vec3 dir, float scale, Random rnd,
                                   ArrayList<Float> out, int depth, double totalLen) {
        Vec3 base = dir.length() > 1.0E-5D ? dir.normalize() : new Vec3(0.0D, -1.0D, 0.0D);
        Vec3 branchDir = deflect(base, rnd);
        // 分叉整体朝下坠，像被重力拽走
        branchDir = branchDir.add(0.0D, -(0.30D + rnd.nextDouble() * 0.45D), 0.0D).normalize();

        double remain = Math.min(totalLen * 0.30D, 9.0D);
        double len = remain * (0.25D + rnd.nextDouble() * 0.55D) * (depth == 1 ? 1.0D : 0.55D);
        // 短雷（附雷/前摇电弧只有 1~3 格）上按比例算出来的分叉会短到看不见，
        // 给个 0.5 格下限，同时不超过主线的一半，免得分叉比雷本身还长
        len = Math.min(Math.max(len, 0.5D), totalLen * 0.5D);
        if (len < 0.2D) {
            return;
        }
        Vec3 end = start.add(branchDir.scale(len));
        int rounds = depth == 1 ? 3 : 2;
        ArrayList<Vec3> pts = subdivide(start, end, rnd, rounds);
        collect(pts, scale, out);

        if (depth < 2 && rnd.nextDouble() < 0.40D && pts.size() > 4) {
            int mid = pts.size() / 2;
            growBranch(pts.get(mid), pts.get(mid + 1).subtract(pts.get(mid)),
                    scale * 0.55F, rnd, out, depth + 1, totalLen);
        }
    }

    /**
     * 把折线写进扁平数组，每段 7 个数：起点 xyz、终点 xyz、这一段的宽度倍率。
     * 宽度随层级衰减（分叉比主线细），渲染层直接按段取，不用再分支判断。
     */
    private static void collect(ArrayList<Vec3> points, float width, ArrayList<Float> out) {
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3 p = points.get(i);
            Vec3 q = points.get(i + 1);
            out.add((float) p.x);
            out.add((float) p.y);
            out.add((float) p.z);
            out.add((float) q.x);
            out.add((float) q.y);
            out.add((float) q.z);
            out.add(width);
        }
    }

    /** 垂直于 dir 的平面内的随机单位向量 */
    private static Vec3 perpendicular(Vec3 dir, Random rnd) {
        Vec3 helper = Math.abs(dir.y) < 0.9D ? new Vec3(0.0D, 1.0D, 0.0D) : new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 u = dir.cross(helper);
        if (u.length() < 1.0E-5D) {
            u = dir.cross(new Vec3(0.0D, 0.0D, 1.0D));
        }
        u = u.normalize();
        Vec3 v = dir.cross(u).normalize();
        double ang = rnd.nextDouble() * Math.PI * 2.0D;
        return u.scale(Math.cos(ang)).add(v.scale(Math.sin(ang)));
    }

    /** 把向量绕轴旋转（罗德里格斯公式） */
    private static Vec3 deflect(Vec3 v, Random rnd) {
        Vec3 axis = perpendicular(v, rnd);
        // 20° ~ 55°：太小看不出分叉，太大会折回去
        double angle = Math.toRadians(20.0D + rnd.nextDouble() * 35.0D);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        Vec3 cross = axis.cross(v);
        double dot = axis.dot(v);
        return new Vec3(
                v.x * cos + cross.x * sin + axis.x * dot * (1.0D - cos),
                v.y * cos + cross.y * sin + axis.y * dot * (1.0D - cos),
                v.z * cos + cross.z * sin + axis.z * dot * (1.0D - cos)).normalize();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
