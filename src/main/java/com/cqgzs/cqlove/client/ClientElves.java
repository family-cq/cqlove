package com.cqgzs.cqlove.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.entity.ElfEntity;
import com.cqgzs.cqlove.entity.ElfKind;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * 精灵的客户端渲染：参考 {@link ClientWingsLayer} 直接用 {@link SubmitCustomGeometryEvent}
 * 提交自建几何，不依赖原版 ModelPart / EntityRenderer 管线。
 *
 * <p>每只精灵按数据驱动的骨骼层级（与 Blockbench 预览脚本同一套数学）：
 * cube 顶点先绕各骨骼 pivot 依次旋转（自身 → 父 → 祖父 → root），再整体乘 1/16 转成格，
 * 最后绕 Y 轴按实体朝向旋转并平移到实体位置（相对相机坐标输出）。</p>
 *
 * <p>动画选择：死亡时播 death（1.0 秒前扑倒地，停在末尾）；挥舞时播 attack（时长与挥动动画对齐 1.2 秒）；
 * 移动/飞行时播 walk；静止时播 idle。关键帧线性插值。</p>
 */
public final class ClientElves {

    private static final float PX = 1.0F / 16.0F;
    private static final float DEG = (float) (Math.PI / 180.0D);

    /** 各面四个角（顺序：左上、右上、右下、左下），索引 = cx*4 + cy*2 + cz */
    private static final int[][][] FACE_CORNERS = {
            // north (-Z)
            {{2, 6, 4, 0}, {0, 0, -1}},
            // south (+Z)
            {{7, 3, 1, 5}, {0, 0, 1}},
            // up (+Y)
            {{2, 6, 7, 3}, {0, 1, 0}},
            // down (-Y)
            {{0, 4, 5, 1}, {0, -1, 0}},
            // east (+X)
            {{6, 7, 5, 4}, {1, 0, 0}},
            // west (-X)
            {{3, 2, 0, 1}, {-1, 0, 0}},
    };
    private static final String[] FACE_NAMES = {"north", "south", "up", "down", "east", "west"};

    /** 每只精灵的客户端动画状态（不依赖原版 walkAnimation / attackAnim，26.1.2 已不可靠） */
    private static final class State {
        @Nullable Vec3 lastPos;
        /** walk 动画累计相位（秒），按真实位移推进 */
        float walkPhase;
        /** idle 动画累计相位（秒） */
        float idlePhase;
        /** 是否处于移动状态 */
        boolean moving;
        /** 死亡倒地时锁定的身体偏航（度），保证倒地动画期间尸体绝不转向 */
        boolean deathYawSet;
        float deathYaw;
    }
    private static final Map<UUID, State> STATES = new HashMap<>();

    private static boolean logged;

    private ClientElves() {
    }

    /**
     * 客户端每 tick 推进每只精灵的动画相位与状态。
     *
     * <p>走路由「客户端相邻两 tick 的真实水平位移」驱动，攻击由服务端广播的
     * {@link ElfEntity#ATTACK_ANIM_EVENT} 置 {@link ElfEntity#attackAnimTicks} 驱动。</p>
     */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            STATES.clear();
            return;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof ElfEntity elf)) {
                continue;
            }
            State st = STATES.computeIfAbsent(elf.getUUID(), k -> new State());
            Vec3 pos = elf.position();
            double dist = 0.0D;
            if (st.lastPos != null) {
                double dx = pos.x - st.lastPos.x;
                double dz = pos.z - st.lastPos.z;
                dist = Math.sqrt(dx * dx + dz * dz);
            }
            st.lastPos = pos;
            if (elf.isDeadOrDying()) {
                // 死亡：停止走动状态，首次进入死亡时锁定当前身体偏航（之后不再跟随实体转向）
                st.moving = false;
                if (!st.deathYawSet) {
                    st.deathYaw = Mth.rotLerp(1.0F, elf.yBodyRotO, elf.yBodyRot);
                    st.deathYawSet = true;
                }
            } else {
                st.deathYawSet = false;
                st.moving = dist > 0.004D || (!elf.onGround() && elf.getDeltaMovement().horizontalDistanceSqr() > 0.0004D);
            }
            // 走 1 格约推进 0.9 秒步态（walk 动画 1.2 秒一个循环 ≈ 1.3 格）
            if (dist > 0.004D) {
                st.walkPhase += Math.min(dist, 0.6D) * 0.9F;
            }
            st.idlePhase += 1.0F / 20.0F;
            // 攻击动画倒计时（24 tick = 1.2 秒，与 attack 动画长度一致）
            if (elf.attackAnimTicks > 0) {
                elf.attackAnimTicks--;
            }
        }
        // 清理已移除的实体状态
        STATES.entrySet().removeIf(entry -> level.getEntity(entry.getKey()) == null);
    }

    /** 退出世界清空 */
    public static void clear() {
        STATES.clear();
        logged = false;
    }

    /** 关卡提交阶段：把所有精灵画出来 */
    public static void render(SubmitCustomGeometryEvent event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        List<ElfEntity> all = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof ElfEntity elf && !elf.isInvisible()) {
                all.add(elf);
            }
        }
        if (all.isEmpty()) {
            return;
        }
        float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
        for (ElfKind kind : ElfKind.values()) {
            List<ElfEntity> list = new ArrayList<>();
            for (ElfEntity elf : all) {
                if (elf.kind() == kind) {
                    list.add(elf);
                }
            }
            if (list.isEmpty()) {
                continue;
            }
            ElfAssets.Model model = ElfAssets.get(kind);
            if (model == null) {
                continue;
            }
            List<ElfEntity> drawList = list;
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),
                    RenderTypes.entityCutout(model.texture), (pose, buffer) -> {
                        for (ElfEntity elf : drawList) {
                            drawElf(pose, buffer, elf, model, partialTick, cam, level);
                        }
                        if (!logged) {
                            logged = true;
                            PlatformMods.LOGGER.info("[cqlove][elf] 渲染层已开始绘制精灵（{} 只）", drawList.size());
                        }
                    });
        }
    }

    private static void drawElf(com.mojang.blaze3d.vertex.PoseStack.Pose pose, VertexConsumer buffer,
                                ElfEntity elf, ElfAssets.Model model, float partialTick,
                                Vec3 cam, ClientLevel level) {
        // 1) 选择动画与本地时间（优先级：death > attack > walk > idle）
        State st = STATES.get(elf.getUUID());
        ElfAssets.Anim anim;
        float time;
        if (elf.isDeadOrDying() && model.anims.containsKey("death")) {
            // 死亡倒地：deathTime 0..20 tick <-> 1.0s 动画，播完停在末尾（趴地姿势）
            anim = model.anims.get("death");
            time = Mth.clamp((elf.deathTime + partialTick) / 20.0F, 0.0F, anim.length);
        } else if (elf.attackAnimTicks > 0 && model.anims.containsKey("attack")) {
            anim = model.anims.get("attack");
            // 24 tick 从 0 播到末尾 1.2 秒
            time = Mth.clamp((24 - elf.attackAnimTicks + partialTick) / 20.0F, 0.0F, anim.length);
        } else if (st != null && st.moving && model.anims.containsKey("walk")) {
            anim = model.anims.get("walk");
            time = (st.walkPhase + partialTick / 20.0F) % anim.length;
        } else {
            anim = model.anims.get("idle");
            if (anim == null) {
                return;
            }
            float phase = (st == null ? (elf.tickCount + partialTick) / 20.0F
                    : st.idlePhase + partialTick / 20.0F) + (elf.getId() & 31) * 0.37F;
            time = anim.loop ? phase % anim.length : Math.min(phase, anim.length);
        }

        // 2) 骨骼世界矩阵（模型空间，单位 px）：M = M_parent * T(origin) * R(rot) * T(-origin)
        // 死亡后使用锁定的偏航角，避免倒地期间尸体继续转向
        float renderYaw = (elf.isDeadOrDying() && st != null && st.deathYawSet)
                ? st.deathYaw : bodyYaw(elf, partialTick);
        Quaternionf yawQ = new Quaternionf().rotationY((float) Math.toRadians(180.0D - renderYaw));
        Matrix4x3f yawM = new Matrix4x3f().rotate(yawQ);
        float[] rootAnimPos = sample(anim, "root", "position", time, 0.0F);
        Vector3f rootOffset = new Vector3f(rootAnimPos[0], rootAnimPos[1], rootAnimPos[2]);

        Matrix4x3f[] worlds = new Matrix4x3f[model.bones.size()];
        for (int i = 0; i < model.bones.size(); i++) {
            ElfAssets.Bone bone = model.bones.get(i);
            float[] origin = bone.origin();
            float[] animRot = sample(anim, bone.name(), "rotation", time, 0.0F);
            float[] animScl = sample(anim, bone.name(), "scale", time, 1.0F);
            if (animScl[0] == 0.0F && animScl[1] == 0.0F && animScl[2] == 0.0F) {
                animScl = new float[] {1.0F, 1.0F, 1.0F};
            }
            float rx = bone.rotation()[0] + animRot[0];
            float ry = bone.rotation()[1] + animRot[1];
            float rz = bone.rotation()[2] + animRot[2];

            Matrix4x3f local = new Matrix4x3f();
            local.translation(origin[0], origin[1], origin[2]);
            local.rotate(new Quaternionf().rotationXYZ(rx * DEG, ry * DEG, rz * DEG));
            local.scale(animScl[0], animScl[1], animScl[2]);
            local.translate(-origin[0], -origin[1], -origin[2]);

            Matrix4x3f parent = bone.parent() == null ? null : worldOf(model, worlds, bone.parent());
            if (parent == null) {
                worlds[i] = local;
            } else {
                worlds[i] = new Matrix4x3f(parent).mul(local);
            }
        }

        // 3) 锚点：帧插值后的实体位置相对相机
        Vec3 renderPos = elf.getPosition(partialTick);
        float ox = (float) (renderPos.x - cam.x);
        float oy = (float) (renderPos.y - cam.y);
        float oz = (float) (renderPos.z - cam.z);

        // 光照（按实体所在方块）
        BlockPos lightPos = BlockPos.containing(renderPos.x, renderPos.y + 0.8D, renderPos.z);
        int packedLight = LightCoordsUtil.pack(
                level.getBrightness(LightLayer.BLOCK, lightPos),
                level.getBrightness(LightLayer.SKY, lightPos));

        // 4) 逐骨骼画 cube
        for (int i = 0; i < model.bones.size(); i++) {
            ElfAssets.Bone bone = model.bones.get(i);
            List<ElfAssets.Cube> cubes = model.cubes.get(bone.name());
            if (cubes == null || cubes.isEmpty() || worlds[i] == null) {
                continue;
            }
            Matrix4x3f world = worlds[i];
            for (ElfAssets.Cube cube : cubes) {
                float[] from = cube.from();
                float[] to = cube.to();
                Vector3f[] corners = new Vector3f[8];
                for (int cx = 0; cx < 2; cx++) {
                    for (int cy = 0; cy < 2; cy++) {
                        for (int cz = 0; cz < 2; cz++) {
                            float x = cx == 0 ? from[0] : to[0];
                            float y = cy == 0 ? from[1] : to[1];
                            float z = cz == 0 ? from[2] : to[2];
                            Vector3f v = world.transformPosition(new Vector3f(x, y, z));
                            v.add(rootOffset).mul(PX).rotate(yawQ);
                            corners[cx * 4 + cy * 2 + cz] = v;
                        }
                    }
                }
                for (int f = 0; f < FACE_NAMES.length; f++) {
                    float[] uv = cube.uvs().get(FACE_NAMES[f]);
                    if (uv == null || uv.length < 4) {
                        continue;
                    }
                    int[] ids = FACE_CORNERS[f][0];
                    int[] fn = FACE_CORNERS[f][1];
                    // 面法线：用骨骼旋转矩阵变换（取原点与原点+法线两点之差）
                    Vector3f n = world.transformPosition(new Vector3f(fn[0], fn[1], fn[2]));
                    n.sub(world.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F))).normalize().rotate(yawQ);

                    float u0 = uv[0] / model.texW;
                    float v0 = uv[1] / model.texH;
                    float u1 = uv[2] / model.texW;
                    float v1 = uv[3] / model.texH;
                    float[] us = {u0, u1, u1, u0};
                    float[] vs = {v0, v0, v1, v1};
                    for (int k = 0; k < 4; k++) {
                        Vector3f corner = corners[ids[k]];
                        buffer.addVertex(pose, ox + corner.x, oy + corner.y, oz + corner.z)
                                .setColor(255, 255, 255, 255)
                                .setUv(us[k], vs[k])
                                .setOverlay(OverlayTexture.NO_OVERLAY)
                                .setLight(packedLight)
                                .setNormal(pose, n.x, n.y, n.z);
                    }
                }
            }
        }
    }

    private static @Nullable Matrix4x3f worldOf(ElfAssets.Model model, Matrix4x3f[] worlds, String boneName) {
        for (int i = 0; i < model.bones.size(); i++) {
            if (model.bones.get(i).name().equals(boneName)) {
                return worlds[i];
            }
        }
        return null;
    }

    private static float bodyYaw(ElfEntity elf, float partialTick) {
        return Mth.rotLerp(partialTick, elf.yBodyRotO, elf.yBodyRot);
    }

    private static float[] sample(ElfAssets.Anim anim, String boneName, String channel,
                                  float time, float defaultValue) {
        float[] result = {defaultValue, defaultValue, defaultValue};
        var boneChannels = anim.bones.get(boneName);
        if (boneChannels == null) {
            return result;
        }
        List<ElfAssets.Keyframe> frames = boneChannels.get(channel);
        if (frames == null || frames.isEmpty()) {
            return result;
        }
        ElfAssets.Keyframe first = frames.get(0);
        ElfAssets.Keyframe last = frames.get(frames.size() - 1);
        if (time <= first.time()) {
            return new float[] {first.x(), first.y(), first.z()};
        }
        if (time >= last.time()) {
            return new float[] {last.x(), last.y(), last.z()};
        }
        for (int i = 0; i < frames.size() - 1; i++) {
            ElfAssets.Keyframe a = frames.get(i);
            ElfAssets.Keyframe b = frames.get(i + 1);
            if (time >= a.time() && time <= b.time()) {
                float span = b.time() - a.time();
                float t = span <= 1.0E-5F ? 0.0F : (time - a.time()) / span;
                return new float[] {
                        a.x() + (b.x() - a.x()) * t,
                        a.y() + (b.y() - a.y()) * t,
                        a.z() + (b.z() - a.z()) * t};
            }
        }
        return new float[] {last.x(), last.y(), last.z()};
    }
}
