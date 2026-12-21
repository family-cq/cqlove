package com.cqgzs.cqlove.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.cqgzs.cqlove.mixin.DisplayClientMixin;

import com.mojang.math.Transformation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 招魂术幽灵的客户端骨骼动画驱动。
 *
 * <p>服务端每只幽灵用同一个 {@code group} 广播 8 个骨骼面片（head / eyes / mouth / tail1..5），
 * 这里按组聚合，每客户端 tick：</p>
 * <ol>
 *   <li>根据位置变化推断幽灵朝向（面向移动方向）；</li>
 *   <li>根据「attackUntilTick / 是否在移动」选 idle / move / attack 动画；</li>
 *   <li>采样关键帧（线性插值），逐骨骼计算世界变换（父骨骼 head 会带着 eyes / mouth 转），</li>
 *   <li>分解成 平移+旋转+缩放 写进骨骼 Display 的 transformation（mixin invoker）。</li>
 * </ol>
 *
 * <p>坐标换算：bedrock 1px = 1/16 格；动画 position 是 px、rotation 是角度、scale 是倍数。</p>
 */
public final class ClientGhostFx {

    private static final float PX = 1.0F / 16.0F;
    private static final float DEG = (float) (Math.PI / 180.0D);

    /** ItemDisplay 渲染层会额外绕 Y 转 180°，写进 rightRotation 抵消（见 animate 注释） */
    private static final Quaternionf FLIP_Y = new Quaternionf().rotationY((float) Math.PI);

    /** 同组骨骼的聚合体：骨骼名 -> Display 实体 */
    private static final class Group {
        final Map<String, Entity> bones = new HashMap<>();
        @Nullable Vec3 lastPos;
        float yaw;
        /** 当前渲染的动画（attack 有持续期，播完回 idle/move） */
        int animState = GhostAssets.STATE_IDLE;
        long stateStartTick;
        long attackUntilTick;
    }

    private record BoneRef(int group, String boneName) {
    }

    private static final Map<Integer, Group> GROUPS = new HashMap<>();
    /** 面片 fxId -> (组 id, 骨骼名)（remove 包时反查） */
    private static final Map<Integer, BoneRef> FX_TO_GROUP = new HashMap<>();

    private ClientGhostFx() {
    }

    /** 骨骼面片生成 / 重建（keepalive 重发也会走这里） */
    public static void track(int fxId, int group, String boneName, int state, Entity entity) {
        if (group <= 0 || entity == null || boneName == null) {
            return;
        }
        Group found = GROUPS.get(group);
        Group target = found != null ? found : new Group();
        if (found == null) {
            GROUPS.put(group, target);
        }
        target.bones.put(boneName, entity);
        FX_TO_GROUP.put(fxId, new BoneRef(group, boneName));
        if (state == GhostAssets.STATE_ATTACK) {
            target.attackUntilTick = nowTick() + 28L;
        }
    }

    /** 服务端广播了新的动画状态（攻击时触发） */
    public static void updateState(int fxId, int state) {
        BoneRef ref = FX_TO_GROUP.get(fxId);
        if (ref == null || state != GhostAssets.STATE_ATTACK) {
            return;
        }
        Group target = GROUPS.get(ref.group());
        if (target != null) {
            target.attackUntilTick = nowTick() + 28L;
        }
    }

    /** 某个骨骼面片被移除 */
    public static void untrack(int fxId) {
        BoneRef ref = FX_TO_GROUP.remove(fxId);
        if (ref == null) {
            return;
        }
        Group target = GROUPS.get(ref.group());
        if (target != null) {
            target.bones.remove(ref.boneName());
            if (target.bones.isEmpty()) {
                GROUPS.remove(ref.group());
            }
        }
    }

    /** 换世界清空 */
    public static void clear() {
        GROUPS.clear();
        FX_TO_GROUP.clear();
    }

    private static long nowTick() {
        net.minecraft.client.multiplayer.ClientLevel level =
                net.minecraft.client.Minecraft.getInstance().level;
        return level != null ? level.getGameTime() : 0L;
    }

    // ------------------------------------------------------------------
    // 每 tick 动画
    // ------------------------------------------------------------------

    /** 由 {@link ClientVisualFx#tick} 每 client tick 调用 */
    public static void tick(long now) {
        if (GROUPS.isEmpty()) {
            return;
        }
        GhostAssets assets = GhostAssets.get();
        var iterator = GROUPS.entrySet().iterator();
        while (iterator.hasNext()) {
            Group group = iterator.next().getValue();
            group.bones.values().removeIf(Entity::isRemoved);
            if (group.bones.isEmpty()) {
                iterator.remove();
                continue;
            }
            animate(assets, group, now);
        }
    }

    private static void animate(GhostAssets assets, Group group, long now) {
        Entity anyBone = group.bones.values().iterator().next();
        Vec3 pos = anyBone.position();

        // 1) 朝向：面向移动方向（模型正面是 -z）
        if (group.lastPos != null) {
            double dx = pos.x - group.lastPos.x;
            double dz = pos.z - group.lastPos.z;
            if (dx * dx + dz * dz > 1.0E-7D) {
                float targetYaw = (float) Math.atan2(-dx, -dz);
                float diff = net.minecraft.util.Mth.wrapDegrees(
                        (float) Math.toDegrees(targetYaw) - (float) Math.toDegrees(group.yaw));
                group.yaw += (float) Math.toRadians(diff) * 0.35F;
            }
        }
        boolean moved = group.lastPos != null && group.lastPos.distanceToSqr(pos) > 1.0E-5D;
        group.lastPos = pos;

        // 2) 选动画：attack 播完自动回 idle / move
        int animState = now < group.attackUntilTick ? GhostAssets.STATE_ATTACK
                : (moved ? GhostAssets.STATE_MOVE : GhostAssets.STATE_IDLE);
        if (animState != group.animState) {
            group.animState = animState;
            group.stateStartTick = now;
        }
        GhostAssets.Anim anim = assets.anim(group.animState);
        if (anim == null || anim.bones.isEmpty()) {
            return;
        }
        float seconds = (now - group.stateStartTick) / 20.0F;
        float t = anim.loop && anim.length > 0.0F
                ? seconds % anim.length
                : Math.min(seconds, Math.max(anim.length, 0.001F));

        // 3) 逐骨骼计算世界变换（骨骼数组按拓扑序：head 在 eyes/mouth 前）
        //    注意：ItemDisplayRenderer 渲染时会 mulPose(Y 180°)，但那一层只翻转
        //    立方体自身的顶点（相对各自 pivot），不改变 pivot 的世界位置；
        //    而我们的每个立方体都以 pivot 为中心、左右前后对称，翻转后形状不变。
        //    所以这里不能因为那 180° 再给 yaw 加 π —— 加了会把所有 pivot 一起
        //    绕实体原点转 180°，眼睛和嘴会跑到后脑勺。
        Quaternionf yawQ = new Quaternionf().rotationY(group.yaw);
        Map<String, GhostAssets.Bone> boneIndex = new HashMap<>();
        for (GhostAssets.Bone candidate : assets.bones) {
            boneIndex.put(candidate.name(), candidate);
        }
        Map<String, Matrix4x3f> worlds = new HashMap<>();
        for (GhostAssets.Bone bone : assets.bones) {
            Entity display = group.bones.get(bone.name());
            if (!(display instanceof net.minecraft.world.entity.Display)) {
                continue;
            }
            Map<String, List<GhostAssets.Keyframe>> channels =
                    anim.bones.get(bone.name());

            Vector3f rot = sample(channels, "rotation", t);        // 角度
            Vector3f animPos = sample(channels, "position", t);    // px
            Vector3f scale = sampleScale(channels, "scale", t);    // 倍数

            // local = T(pivot - 父 pivot + animPos) * R * S
            // 模型 elements 已以自身 pivot 为原点；子骨骼必须相对「父 pivot」定位，
            // 否则会把父 pivot 的位移再叠加一次（眼睛会被顶到头顶上方）。
            float baseX = bone.px();
            float baseY = bone.py();
            float baseZ = bone.pz();
            if (bone.parent() != null) {
                GhostAssets.Bone parentBone = boneIndex.get(bone.parent());
                if (parentBone != null) {
                    baseX -= parentBone.px();
                    baseY -= parentBone.py();
                    baseZ -= parentBone.pz();
                }
            }
            Matrix4x3f local = new Matrix4x3f();
            local.translate((baseX + animPos.x) * PX,
                    (baseY + animPos.y) * PX,
                    (baseZ + animPos.z) * PX);
            local.rotate(new Quaternionf().rotationXYZ(rot.x * DEG, rot.y * DEG, rot.z * DEG));
            local.scale(scale.x, scale.y, scale.z);

            Matrix4x3f world;
            if (bone.parent() == null) {
                world = new Matrix4x3f().rotate(yawQ).mul(local);
            } else {
                Matrix4x3f parentWorld = worlds.get(bone.parent());
                world = parentWorld != null
                        ? new Matrix4x3f(parentWorld).mul(local) : local;
            }
            worlds.put(bone.name(), world);

            // 4) 分解 平移/旋转/缩放 写入 Display
            Vector3f translation = new Vector3f();
            world.getTranslation(translation);
            Quaternionf rotation = new Quaternionf();
            world.getNormalizedRotation(rotation);
            Vector3f scaleOut = new Vector3f();
            world.getScale(scaleOut);
            // ItemDisplayRenderer.submitInner 会 mulPose(Y 180°) 作用在模型顶点上，
            // 等于把每个立方体的六面贴图翻转（north/south 对调、脸朝后）。
            // Transformation = T·L·S·R，把同一个 180° 放进 rightRotation 就落在顶点
            // 之前，正好与那一层抵消；pivot 位置由 T 决定，不受影响。
            ((DisplayClientMixin) display).cqlove$setTransformation(
                    new Transformation(translation, rotation, scaleOut, FLIP_Y));
        }
    }

    /** 线性插值采样；通道不存在时回零向量 */
    private static Vector3f sample(@Nullable Map<String, List<GhostAssets.Keyframe>> channels,
                                   String channel, float t) {
        if (channels == null) {
            return new Vector3f();
        }
        List<GhostAssets.Keyframe> frames = channels.get(channel);
        if (frames == null || frames.isEmpty()) {
            return new Vector3f();
        }
        GhostAssets.Keyframe first = frames.get(0);
        GhostAssets.Keyframe last = frames.get(frames.size() - 1);
        if (t <= first.time()) {
            return vecOf(first);
        }
        if (t >= last.time()) {
            return vecOf(last);
        }
        for (int i = 0; i < frames.size() - 1; i++) {
            GhostAssets.Keyframe a = frames.get(i);
            GhostAssets.Keyframe b = frames.get(i + 1);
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

    /** scale 通道缺省为 1（rotation/position 缺省为 0） */
    private static Vector3f sampleScale(@Nullable Map<String, List<GhostAssets.Keyframe>> channels,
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

    private static Vector3f vecOf(GhostAssets.Keyframe frame) {
        return new Vector3f(frame.x(), frame.y(), frame.z());
    }
}
