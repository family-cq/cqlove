package com.cqgzs.cqlove.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.network.TornadoPayload;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * 龙卷风渲染层：直接用 {@link SubmitCustomGeometryEvent} 提交几何，
 * 画 tornado.bbmodel 导出的 8 骨骼旋转龙卷风。风系青色 / 水系蓝色两套贴图。
 *
 * <p>服务端只发 TornadoPayload（位置/尺寸/类型），客户端零实体、零物品，
 * 顶点用相机相对坐标，不受视锥/区块加载影响（与 ClientWingsLayer / ClientArcs 同款）。</p>
 */
public final class ClientTornadoLayer {

    private static final Identifier TEX_WIND =
            Identifier.fromNamespaceAndPath(PlatformMods.MODID, "textures/fx/tornado_wind.png");
    private static final Identifier TEX_WATER =
            Identifier.fromNamespaceAndPath(PlatformMods.MODID, "textures/fx/tornado_water.png");

    private static final float PX = 1.0F / 16.0F;
    private static final float DEG = (float) (Math.PI / 180.0D);

    /** 一个活动龙卷风 */
    private static final class Tornado {
        final int id;
        final int type;
        Vec3 pos;             // 世界坐标（柱体中心）
        float width;
        float height;
        long bornTick;
        float phase;          // 动画相位（秒）

        Tornado(int id, int type, Vec3 pos, float width, float height, long bornTick) {
            this.id = id;
            this.type = type;
            this.pos = pos;
            this.width = width;
            this.height = height;
            this.bornTick = bornTick;
            this.phase = 0.0F;
        }
    }

    private static final Map<Integer, Tornado> ACTIVE = new HashMap<>();
    private static boolean logged;

    private ClientTornadoLayer() {
    }

    /** 处理服务端包 */
    public static void accept(TornadoPayload payload) {
        switch (payload.action()) {
            case TornadoPayload.ACTION_SPAWN -> {
                ACTIVE.put(payload.id(), new Tornado(
                        payload.id(), payload.kind(),
                        new Vec3(payload.x(), payload.y(), payload.z()),
                        payload.width(), payload.height(), levelTick()));
            }
            case TornadoPayload.ACTION_UPDATE -> {
                Tornado t = ACTIVE.get(payload.id());
                if (t != null) {
                    t.pos = new Vec3(payload.x(), payload.y(), payload.z());
                }
            }
            case TornadoPayload.ACTION_REMOVE -> ACTIVE.remove(payload.id());
            default -> {
            }
        }
    }

    private static long levelTick() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null ? mc.level.getGameTime() : 0L;
    }

    /** 客户端每 tick：推进旋转相位 */
    public static void tick() {
        if (ACTIVE.isEmpty()) {
            return;
        }
        for (Tornado t : ACTIVE.values()) {
            t.phase += 1.0F / 20.0F;
        }
    }

    /** 关卡提交阶段：画所有龙卷风 */
    public static void render(SubmitCustomGeometryEvent event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        TornadoAssets assets = TornadoAssets.get();
        if (assets.bones.isEmpty() || assets.cubes.isEmpty()) {
            return;
        }
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float phase = 0.0F; // 由 tick 推进，渲染帧不重复推进（动画是连续旋转，20Hz 足够平滑）

        for (Tornado t : ACTIVE.values()) {
            Identifier texture = t.type == TornadoPayload.KIND_WATER ? TEX_WATER : TEX_WIND;
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),
                    RenderTypes.entityCutout(texture), (pose, buffer) -> {
                        int drawn = drawTornado(pose, buffer, t, assets, cam);
                        if (!logged && drawn > 0) {
                            logged = true;
                            PlatformMods.LOGGER.info("[cqlove][tornado] 渲染层已绘制 {} 面", drawn);
                        }
                    });
        }
    }

    /** 画一个龙卷风（8 骨骼逐级旋转 + cube 几何），返回面数 */
    private static int drawTornado(PoseStack.Pose pose, VertexConsumer buffer, Tornado t,
                                   TornadoAssets assets, Vec3 cam) {
        Map<String, TornadoAssets.Bone> boneIndex = new HashMap<>();
        for (TornadoAssets.Bone bone : assets.bones) {
            boneIndex.put(bone.name(), bone);
        }
        Map<String, Matrix4x3f> worlds = new HashMap<>();

        // 柱体底部中心 = pos.y - height/2；模型坐标以底部为原点（funnel_0 pivot y≈3）
        float baseX = (float) (t.pos.x - cam.x);
        float baseY = (float) (t.pos.y - cam.y - t.height / 2.0F);
        float baseZ = (float) (t.pos.z - cam.z);
        // 宽高缩放：模型原生包围盒宽 19px、高 25px（px=1/16 格）。
        // ★sx/sy 是【纯倍数】，不能再含 PX —— 顶点处会乘一次 PX 把像素转成格，
        // 若这里再乘 PX 就多缩小 16 倍（之前模型几乎看不见就是这个原因）。
        float sx = t.width * 16.0F / 19.0F;   // 让实际宽 ≈ width 格
        float sy = t.height * 16.0F / 25.0F;  // 让实际高 ≈ height 格
        float sz = sx;

        int faces = 0;
        for (String name : TornadoAssets.BONE_NAMES) {
            TornadoAssets.Bone bone = boneIndex.get(name);
            List<TornadoAssets.Cube> cubes = assets.cubes.get(name);
            if (bone == null || cubes == null) {
                continue;
            }
            // 动画旋转：从 spin 动画采样（关键帧 0->4s，角度线性插值）
            // 4 秒后取模回到 0，保证持续循环旋转（否则 phase 超过 4s 会停在 2160°）
            float animT = assets.animLength > 0.0F ? t.phase % assets.animLength : t.phase;
            float ry = sampleRotationY(assets.anim.get(name), animT, assets.animLength);
            Quaternionf animRot = new Quaternionf().rotationY(ry * DEG);
            Quaternionf staticRot = new Quaternionf().rotationXYZ(
                    bone.rx() * DEG, bone.ry() * DEG, bone.rz() * DEG);

            // 所有骨骼的 pivot 都是 bbmodel 绝对坐标（相对模型底部），root 无变换。
            // cube 已相对自身 pivot 居中，所以直接用绝对 pivot 作为平移即可，
            // 不能再减父 pivot（root pivot 是名义中心 y=13，减了会让 funnel 沉到地下）。
            float bx = bone.px(), by = bone.py(), bz = bone.pz();
            if (bone.parent() == null) {
                bx = by = bz = 0.0F; // root 无 cube，归零即可
            }
            Matrix4x3f local = new Matrix4x3f();
            // ★pivot 平移必须与 cube 顶点用同一套缩放，否则 funnel 各层（pivot y=3/7/11/15/19）
            // 的高度间隔不跟着拉长，各层挤在一起 → 漏斗被压成直筒、云盘移位。
            local.translate(bx * PX * sx, by * PX * sy, bz * PX * sz);
            local.rotate(staticRot.mul(animRot));

            Matrix4x3f world;
            if (bone.parent() == null) {
                world = local;
            } else {
                Matrix4x3f parentWorld = worlds.get(bone.parent());
                world = parentWorld != null ? new Matrix4x3f(parentWorld).mul(local) : local;
            }
            worlds.put(name, world);

            for (TornadoAssets.Cube cube : cubes) {
                faces += drawCube(pose, buffer, cube, world, baseX, baseY, baseZ, sx, sy, sz);
            }
        }
        return faces;
    }

    /** 采样 Y 旋转（度）；通道缺失返回 0 */
    private static float sampleRotationY(@Nullable Map<String, List<TornadoAssets.Keyframe>> channels,
                                         float t, float length) {
        if (channels == null) {
            return 0.0F;
        }
        List<TornadoAssets.Keyframe> frames = channels.get("rotation");
        if (frames == null || frames.isEmpty()) {
            return 0.0F;
        }
        TornadoAssets.Keyframe first = frames.get(0);
        TornadoAssets.Keyframe last = frames.get(frames.size() - 1);
        if (t <= first.time()) {
            return first.y();
        }
        if (t >= last.time()) {
            return last.y();
        }
        for (int i = 0; i < frames.size() - 1; i++) {
            TornadoAssets.Keyframe a = frames.get(i);
            TornadoAssets.Keyframe b = frames.get(i + 1);
            if (t >= a.time() && t <= b.time()) {
                float span = b.time() - a.time();
                float f = span <= 1.0E-5F ? 0.0F : (t - a.time()) / span;
                return a.y() + (b.y() - a.y()) * f;
            }
        }
        return last.y();
    }

    /** 画一个 cube 的 6 面（正反双面），顶点相机相对坐标 */
    private static int drawCube(PoseStack.Pose pose, VertexConsumer buffer, TornadoAssets.Cube cube,
                                Matrix4x3f world, float bx, float by, float bz,
                                float sx, float sy, float sz) {
        float[] from = cube.from();
        float[] to = cube.to();
        Vector3f[] corners = new Vector3f[8];
        int idx = 0;
        for (int cx = 0; cx < 2; cx++) {
            for (int cy = 0; cy < 2; cy++) {
                for (int cz = 0; cz < 2; cz++) {
                    float x = (cx == 0 ? from[0] : to[0]) * PX * sx;
                    float y = (cy == 0 ? from[1] : to[1]) * PX * sy;
                    float z = (cz == 0 ? from[2] : to[2]) * PX * sz;
                    Vector3f v = world.transformPosition(new Vector3f(x, y, z));
                    corners[idx++] = v;
                }
            }
        }
        int drawn = 0;
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "north", 0, 2, 6, 4);
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "south", 1, 5, 7, 3);
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "east", 4, 6, 7, 5);
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "west", 0, 1, 3, 2);
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "up", 2, 3, 7, 6);
        drawn += quad(pose, buffer, corners, bx, by, bz, cube, "down", 0, 4, 5, 1);
        return drawn;
    }

    private static int quad(PoseStack.Pose pose, VertexConsumer buffer, Vector3f[] c,
                            float bx, float by, float bz, TornadoAssets.Cube cube,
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
        vert(buffer, pose, c[a], bx, by, bz, u0, v1);
        vert(buffer, pose, c[b], bx, by, bz, u1, v1);
        vert(buffer, pose, c[cp], bx, by, bz, u1, v0);
        vert(buffer, pose, c[d], bx, by, bz, u0, v0);
        vert(buffer, pose, c[d], bx, by, bz, u0, v0);
        vert(buffer, pose, c[cp], bx, by, bz, u1, v0);
        vert(buffer, pose, c[b], bx, by, bz, u1, v1);
        vert(buffer, pose, c[a], bx, by, bz, u0, v1);
        return 2;
    }

    private static void vert(VertexConsumer buffer, PoseStack.Pose pose, Vector3f corner,
                             float bx, float by, float bz, float u, float v) {
        buffer.addVertex(pose, bx + corner.x, by + corner.y, bz + corner.z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }

    /** 换世界清空 */
    public static void clear() {
        ACTIVE.clear();
    }
}
