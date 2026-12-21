package com.cqgzs.cqlove.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import com.cqgzs.cqlove.PlatformMods;

/**
 * 风之翼渲染层：直接用 {@link SubmitCustomGeometryEvent} 提交翅膀几何到主目标，
 * 不建任何 ItemDisplay 实体 —— 绕开实体视锥剔除、Transformation 分解、item model 上下文等全部坑。
 *
 * <p>数学与 {@code preview_wings.py}（视觉验证正确的 Blockbench 预览）完全一致：
 * 每根骨骼 world = 父world · T(pivot - 父pivot + animPos) · R(静态·动画) · S，
 * root 的 base 归零，cube 顶点相对自身 pivot（导出时已转换），再叠玩家背后锚点与朝向。</p>
 *
 * <p>顶点用相机相对坐标输出（与 ClientArcs 相同），不受区块段加载影响。</p>
 */
public final class ClientWingsLayer {

    private static final Identifier WINGS_TEXTURE =
            Identifier.fromNamespaceAndPath(PlatformMods.MODID, "textures/item/wings.png");

    private static final float PX = 1.0F / 16.0F;
    private static final float DEG = (float) (Math.PI / 180.0D);
    private static final float SCALE = 1.0F;
    /** 翼展方向（本地 X）拉长倍数：用户要求翅膀渲染长度翻倍 */
    private static final float SPAN_SCALE = 2.0F;
    /** 左右两翼根部向外分开的距离（格）：左翼 -X、右翼 +X（本地方向），避免两翼挤在脊柱同一点 */
    private static final float SPREAD = 0.12F;

    /**
     * 翅膀挂在玩家背后的偏移（模型本地坐标，格）：+Y 胸口。
     * ANCHOR_Z 与 yawQ 配套：rotY(180-θ)·(0,y,+z) == rotY(-θ)·(0,y,-z)，
     * 两者一起改才能让翅膀朝向转 180°（修扇动穿模）而挂载世界位置不变。
     */
    private static final float ANCHOR_X = 0.0F;
    private static final float ANCHOR_Y = 1.18F;
    private static final float ANCHOR_Z = -0.34F;

    /** 高速移动阈值（格/tick 的平方）：疾跑 0.32、加速技能更高 */
    private static final double FAST_SPEED_SQR = 0.26D * 0.26D;

    /** 每个玩家的动画相位（秒）与上次位置 */
    private static final class State {
        float phase;
        @Nullable Vec3 lastPos;
        boolean fast;
    }
    private static final Map<UUID, State> STATES = new HashMap<>();

    private static boolean logged;

    private ClientWingsLayer() {
    }

    /** 客户端每 tick：推进动画相位（奔跑/加速时 2 倍速） */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            STATES.clear();
            return;
        }
        for (Player player : level.players()) {
            UUID id = player.getUUID();
            boolean wanted = (MagicClientFx.flagsOf(id) & MagicClientFx.WIND_WINGS) != 0
                    && !player.isSpectator() && !player.isInvisible();
            if (!wanted) {
                STATES.remove(id);
                continue;
            }
            State st = STATES.computeIfAbsent(id, k -> new State());
            Vec3 pos = player.position();
            boolean fast = false;
            if (st.lastPos != null) {
                double dx = pos.x - st.lastPos.x;
                double dz = pos.z - st.lastPos.z;
                fast = dx * dx + dz * dz > FAST_SPEED_SQR;
            }
            if (player == mc.player && player.isSprinting()) {
                fast = true;
            }
            st.lastPos = pos;
            st.fast = fast;
            st.phase += (1.0F / 20.0F) * (fast ? 2.0F : 1.0F);
        }
    }

    /** 关卡提交阶段：把所有玩家的翅膀画出来 */
    public static void render(SubmitCustomGeometryEvent event) {
        if (STATES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        WingAssets assets = WingAssets.get();
        WingAssets.Anim anim = assets.flap();
        if (anim == null || anim.bones.isEmpty() || assets.cubes.isEmpty()) {
            return;
        }
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        // ★必须用帧插值 partialTick 取玩家位置/朝向：player.getX() 是每 tick 的逻辑位置，
        // 与每帧插值的相机不同步，走/跑时翅膀会抖动、闪烁、甚至瞬移到身体另一侧。
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),
                RenderTypes.entityCutout(WINGS_TEXTURE), (pose, buffer) -> {
                    int drawn = 0;
                    for (Player player : level.players()) {
                        State st = STATES.get(player.getUUID());
                        if (st == null) {
                            continue;
                        }
                        // 相位也按 partialTick 平滑：phase 每 tick 推进一次，
                        // 渲染每帧补上帧内部分，避免 20Hz 跳帧造成的闪烁
                        float renderPhase = st.phase
                                + (partialTick / 20.0F) * (st.fast ? 2.0F : 1.0F);
                        float t = anim.loop && anim.length > 0.0F
                                ? renderPhase % anim.length
                                : Math.min(renderPhase, Math.max(anim.length, 0.001F));
                        // 插值后的玩家位置与【身体朝向】。★必须用 yBodyRot 而非 getYRot()：
                        // getYRot() 是视角/头部朝向，转身瞬间就变；玩家模型用的是 yBodyRot（身体平滑跟随），
                        // 用错会让翅膀在转身时跑到肩膀前面去。
                        Vec3 renderPos = player.getPosition(partialTick);
                        float renderYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
                        drawn += drawWings(pose, buffer, player, st, assets, anim, t, cam,
                                renderPos, renderYaw);
                    }
                    if (!logged && drawn > 0) {
                        logged = true;
                        PlatformMods.LOGGER.info("[cqlove][wings] 渲染层已绘制 {} 个面", drawn);
                    }
                });
    }

    /** 计算骨骼世界矩阵并画一个玩家的全部 cube，返回画出的面数 */
    private static int drawWings(PoseStack.Pose pose, VertexConsumer buffer, Player player,
                                 State st, WingAssets assets, WingAssets.Anim anim,
                                 float t, Vec3 cam, Vec3 renderPos, float renderYaw) {
        // 朝向：用帧插值后的 yaw。实机验证需 -yaw（原 180-yaw 会让翅膀反向 180°、扇动穿模）
        Quaternionf yawQ = new Quaternionf().rotationY(
                (float) Math.toRadians(-renderYaw));

        Map<String, WingAssets.Bone> boneIndex = new HashMap<>();
        for (WingAssets.Bone bone : assets.bones) {
            boneIndex.put(bone.name(), bone);
        }
        Map<String, Matrix4x3f> worlds = new HashMap<>();
        Vector3f anchorWorld = new Vector3f(ANCHOR_X, ANCHOR_Y, ANCHOR_Z).rotate(yawQ);
        // 世界空间的「玩家左右」方向（模型本地 +X 经 yawQ 旋转）；左翼 -X、右翼 +X
        Vector3f rightDir = new Vector3f(1.0F, 0.0F, 0.0F).rotate(yawQ);

        int faces = 0;
        for (int i = 0; i < WingAssets.BONE_NAMES.size(); i++) {
            String name = WingAssets.BONE_NAMES.get(i);
            WingAssets.Bone bone = boneIndex.get(name);
            List<WingAssets.Cube> cubes = assets.cubes.get(name);
            if (bone == null || cubes == null) {
                continue;
            }
            Map<String, List<WingAssets.Keyframe>> channels = anim.bones.get(name);

            Vector3f rot = sample(channels, "rotation", t);
            Vector3f animPos = sample(channels, "position", t);
            Vector3f scl = sampleScale(channels, "scale", t);

            float baseX = bone.px(), baseY = bone.py(), baseZ = bone.pz();
            if (bone.parent() == null) {
                baseX = baseY = baseZ = 0.0F;
            } else {
                WingAssets.Bone parent = boneIndex.get(bone.parent());
                if (parent != null) {
                    baseX -= parent.px();
                    baseY -= parent.py();
                    baseZ -= parent.pz();
                }
            }

            Matrix4x3f local = new Matrix4x3f();
            local.translate((baseX + animPos.x) * PX * SCALE,
                    (baseY + animPos.y) * PX * SCALE,
                    (baseZ + animPos.z) * PX * SCALE);
            // JOML rotationXYZ = 先 Z 后 X（四元数右乘），与 Blockbench 预览脚本一致
            Quaternionf staticRot = new Quaternionf().rotationXYZ(
                    bone.rx() * DEG, bone.ry() * DEG, bone.rz() * DEG);
            Quaternionf animRot = new Quaternionf().rotationXYZ(
                    rot.x * DEG, rot.y * DEG, rot.z * DEG);
            local.rotate(staticRot.mul(animRot));
            local.scale(scl.x, scl.y, scl.z);

            Matrix4x3f world;
            if (bone.parent() == null) {
                world = new Matrix4x3f().rotate(yawQ).mul(local);
            } else {
                Matrix4x3f parentWorld = worlds.get(bone.parent());
                world = parentWorld != null ? new Matrix4x3f(parentWorld).mul(local) : local;
            }
            worlds.put(name, world);

            // 左右分开：左翼沿 -X、右翼沿 +X 各挪一点；root（中间连接块）不动
            Vector3f spread = new Vector3f();
            if (name.endsWith("_left")) {
                spread.set(rightDir).mul(-SPREAD);
            } else if (name.endsWith("_right")) {
                spread.set(rightDir).mul(SPREAD);
            }
            for (WingAssets.Cube cube : cubes) {
                faces += drawCube(pose, buffer, cube, world, renderPos, anchorWorld, cam, spread);
            }
        }
        return faces;
    }

    /** 画一个 cube 的 6 个面（顶点为相机相对坐标） */
    private static int drawCube(PoseStack.Pose pose, VertexConsumer buffer, WingAssets.Cube cube,
                                Matrix4x3f world, Vec3 renderPos, Vector3f anchorWorld,
                                Vec3 cam, Vector3f spread) {
        float[] from = cube.from();
        float[] to = cube.to();
        // 8 个角的世界偏移（相对玩家脚底），root 的 cube 再加锚点
        Vector3f[] corners = new Vector3f[8];
        int idx = 0;
        for (int cx = 0; cx < 2; cx++) {
            for (int cy = 0; cy < 2; cy++) {
                for (int cz = 0; cz < 2; cz++) {
                    // 翼展方向（本地 X）额外拉长；Y/Z 保持原比例
                    float x = (cx == 0 ? from[0] : to[0]) * PX * SCALE * SPAN_SCALE;
                    float y = (cy == 0 ? from[1] : to[1]) * PX * SCALE;
                    float z = (cz == 0 ? from[2] : to[2]) * PX * SCALE;
                    // 用完整矩阵变换（含平移）：Matrix4x3f.transform 会加上矩阵的平移部分
                    Vector3f v = world.transformPosition(new Vector3f(x, y, z));
                    corners[idx++] = v;
                }
            }
        }
        // 玩家脚底（帧插值）相对相机的位置 + 世界偏移 + 锚点 + 左右分开偏移
        float ox = (float) (renderPos.x - cam.x) + anchorWorld.x + spread.x;
        float oy = (float) (renderPos.y - cam.y) + anchorWorld.y + spread.y;
        float oz = (float) (renderPos.z - cam.z) + anchorWorld.z + spread.z;

        int drawn = 0;
        // 角索引编码：cx*4 + cy*2 + cz（cx,cy,cz ∈ {0,1}）
        //   0=(0,0,0) 1=(0,0,1) 2=(0,1,0) 3=(0,1,1)
        //   4=(1,0,0) 5=(1,0,1) 6=(1,1,0) 7=(1,1,1)
        // north = z- 面(z=0): 0,2,6,4 / south = z+ 面(z=1): 1,5,7,3
        // west  = x- 面(x=0): 0,1,3,2 / east  = x+ 面(x=1): 4,6,7,5
        // down  = y- 面(y=0): 0,4,5,1 / up    = y+ 面(y=1): 2,3,7,6
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "north", 0, 2, 6, 4);
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "south", 1, 5, 7, 3);
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "east", 4, 6, 7, 5);
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "west", 0, 1, 3, 2);
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "up", 2, 3, 7, 6);
        drawn += quad(pose, buffer, corners, ox, oy, oz, cube, "down", 0, 4, 5, 1);
        return drawn;
    }

    /** 提交一个面（正反两面都画，避免剔除），返回 2（正反各一） */
    private static int quad(PoseStack.Pose pose, VertexConsumer buffer, Vector3f[] c,
                            float ox, float oy, float oz, WingAssets.Cube cube,
                            String face, int a, int b, int cp, int d) {
        float[] uv = cube.uvs().get(face);
        if (uv == null) {
            uv = cube.uvs().get("north");
        }
        if (uv == null) {
            return 0;
        }
        float u0 = uv[0] / 16.0F, v0 = uv[1] / 16.0F;
        float u1 = uv[2] / 16.0F, v1 = uv[3] / 16.0F;
        // 正面
        vert(buffer, pose, c[a], ox, oy, oz, u0, v1);
        vert(buffer, pose, c[b], ox, oy, oz, u1, v1);
        vert(buffer, pose, c[cp], ox, oy, oz, u1, v0);
        vert(buffer, pose, c[d], ox, oy, oz, u0, v0);
        // 背面（反向）
        vert(buffer, pose, c[d], ox, oy, oz, u0, v0);
        vert(buffer, pose, c[cp], ox, oy, oz, u1, v0);
        vert(buffer, pose, c[b], ox, oy, oz, u1, v1);
        vert(buffer, pose, c[a], ox, oy, oz, u0, v1);
        return 2;
    }

    private static void vert(VertexConsumer buffer, PoseStack.Pose pose, Vector3f corner,
                             float ox, float oy, float oz, float u, float v) {
        buffer.addVertex(pose, ox + corner.x, oy + corner.y, oz + corner.z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    // ------------------------------------------------------------------
    // 动画采样（与 ClientGhostFx 相同）
    // ------------------------------------------------------------------

    private static Vector3f sample(@Nullable Map<String, List<WingAssets.Keyframe>> channels,
                                   String channel, float t) {
        if (channels == null) {
            return new Vector3f();
        }
        List<WingAssets.Keyframe> frames = channels.get(channel);
        if (frames == null || frames.isEmpty()) {
            return new Vector3f();
        }
        WingAssets.Keyframe first = frames.get(0);
        WingAssets.Keyframe last = frames.get(frames.size() - 1);
        if (t <= first.time()) {
            return vecOf(first);
        }
        if (t >= last.time()) {
            return vecOf(last);
        }
        for (int i = 0; i < frames.size() - 1; i++) {
            WingAssets.Keyframe a = frames.get(i);
            WingAssets.Keyframe b = frames.get(i + 1);
            if (t >= a.time() && t <= b.time()) {
                float span = b.time() - a.time();
                float f = span <= 1.0E-5F ? 0.0F : (t - a.time()) / span;
                return new Vector3f(
                        a.x() + (b.x() - a.x()) * f,
                        a.y() + (b.y() - a.y()) * f,
                        a.z() + (b.z() - a.z()) * f);
            }
        }
        return vecOf(last);
    }

    private static Vector3f sampleScale(@Nullable Map<String, List<WingAssets.Keyframe>> channels,
                                        String channel, float t) {
        if (channels == null || !channels.containsKey(channel)) {
            return new Vector3f(1.0F, 1.0F, 1.0F);
        }
        Vector3f result = sample(channels, channel, t);
        if (result.equals(new Vector3f())) {
            return new Vector3f(1.0F, 1.0F, 1.0F);
        }
        return result;
    }

    private static Vector3f vecOf(WingAssets.Keyframe frame) {
        return new Vector3f(frame.x(), frame.y(), frame.z());
    }

    /** 退出世界清空 */
    public static void clear() {
        STATES.clear();
    }
}
