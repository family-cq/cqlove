package com.cqgzs.cqlove.client;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import org.jspecify.annotations.Nullable;

/**
 * 招魂术幽灵的骨骼与动画资源（Blockbench 导出转换而来）：
 * <ul>
 *   <li>{@code assets/cqlove/ghost/youling_bones.json} —— 骨骼层级 + pivot；</li>
 *   <li>{@code assets/cqlove/ghost/youling_animation.json} —— idle / move / attack 三段动画。</li>
 * </ul>
 *
 * <p>坐标约定：pivot / position 都是 bedrock 像素（1px = 1/16 格），rotation 是角度制；
 * 由 {@link ClientGhostFx} 每 tick 采样插值并驱动骨骼 Display 变换。</p>
 */
public final class GhostAssets {

    public static final int STATE_IDLE = 0;
    public static final int STATE_MOVE = 1;
    public static final int STATE_ATTACK = 2;

    /** 一根骨骼：名字 / 父骨骼（可空）/ 模型空间 pivot（px） */
    public record Bone(String name, @Nullable String parent, float px, float py, float pz) {
    }

    /** 一个关键帧：时间（秒）+ 数值 */
    public record Keyframe(float time, float x, float y, float z) {
    }

    /** 一段动画：时长（秒）/ 是否循环 / 骨骼名 -> 通道 -> 关键帧序列 */
    public static final class Anim {
        final float length;
        final boolean loop;
        final Map<String, Map<String, List<Keyframe>>> bones;

        Anim(float length, boolean loop, Map<String, Map<String, List<Keyframe>>> bones) {
            this.length = length;
            this.loop = loop;
            this.bones = bones;
        }
    }

    private static volatile @Nullable GhostAssets instance;

    /** 懒加载（首次渲染幽灵时才读资源；失败返回空骨架，不至于崩客户端） */
    public static GhostAssets get() {
        GhostAssets assets = instance;
        if (assets == null) {
            synchronized (GhostAssets.class) {
                if (instance == null) {
                    instance = load();
                }
                assets = instance;
            }
        }
        return assets;
    }

    public final List<Bone> bones = new ArrayList<>();
    private final Anim[] anims = new Anim[3];

    private GhostAssets() {
    }

    public @Nullable Anim anim(int state) {
        return state >= 0 && state < anims.length ? anims[state] : null;
    }

    // ------------------------------------------------------------------
    // 解析
    // ------------------------------------------------------------------

    private static GhostAssets load() {
        GhostAssets assets = new GhostAssets();
        try {
            parseBones(assets);
            parseAnims(assets);
        } catch (Exception exception) {
            // 资源缺失 / 格式错：留空骨架，游戏继续跑（只是幽灵没有模型动画）
            GhostAssets.LOGGER_BUDDY.accept("ghost assets load failed: " + exception);
        }
        return assets;
    }

    private static final java.util.function.Consumer<String> LOGGER_BUDDY =
            message -> System.out.println("[cqlove] " + message);

    private static void parseBones(GhostAssets assets) throws Exception {
        JsonObject json = readJson("ghost/youling_bones.json");
        for (JsonElement element : json.getAsJsonArray("bones")) {
            JsonObject bone = element.getAsJsonObject();
            String parent = bone.has("parent") && !bone.get("parent").isJsonNull()
                    ? bone.get("parent").getAsString() : null;
            float[] pivot = floats(bone.get("pivot"));
            assets.bones.add(new Bone(bone.get("name").getAsString(), parent,
                    pivot[0], pivot[1], pivot[2]));
        }
    }

    private static void parseAnims(GhostAssets assets) throws Exception {
        JsonObject json = readJson("ghost/youling_animation.json")
                .getAsJsonObject("animations");
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            String name = entry.getKey();
            int state;
            if (name.contains(".idle")) {
                state = STATE_IDLE;
            } else if (name.contains(".move")) {
                state = STATE_MOVE;
            } else if (name.contains(".attack")) {
                state = STATE_ATTACK;
            } else {
                continue;
            }
            JsonObject anim = entry.getValue().getAsJsonObject();
            float length = anim.has("animation_length")
                    ? anim.get("animation_length").getAsFloat() : 0.0F;
            boolean loop = anim.has("loop") && anim.get("loop").getAsBoolean();
            Map<String, Map<String, List<Keyframe>>> bones = new HashMap<>();
            if (anim.has("bones")) {
                for (Map.Entry<String, JsonElement> boneEntry :
                        anim.getAsJsonObject("bones").entrySet()) {
                    Map<String, List<Keyframe>> channels = new HashMap<>();
                    for (Map.Entry<String, JsonElement> channelEntry :
                            boneEntry.getValue().getAsJsonObject().entrySet()) {
                        channels.put(channelEntry.getKey(),
                                parseChannel(channelEntry.getValue().getAsJsonObject()));
                    }
                    bones.put(boneEntry.getKey(), channels);
                }
            }
            assets.anims[state] = new Anim(length, loop, bones);
        }
    }

    /** 通道：{"0.0": {"post": {"vector": [x,y,z]}}, ...} / {"0.0": [x,y,z]} 两种格式都兼容 */
    private static List<Keyframe> parseChannel(JsonObject channel) {
        List<Keyframe> frames = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : channel.entrySet()) {
            float time;
            try {
                time = Float.parseFloat(entry.getKey());
            } catch (NumberFormatException exception) {
                continue;
            }
            float[] vector = parseVector(entry.getValue());
            frames.add(new Keyframe(time, vector[0], vector[1], vector[2]));
        }
        frames.sort((a, b) -> Float.compare(a.time(), b.time()));
        return frames;
    }

    private static float[] parseVector(JsonElement element) {
        if (element.isJsonArray()) {
            return floats(element);
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("post")) {
            return parseVector(object.get("post"));
        }
        if (object.has("pre")) {
            return parseVector(object.get("pre"));
        }
        if (object.has("vector")) {
            return floats(object.get("vector"));
        }
        return new float[] {0.0F, 0.0F, 0.0F};
    }

    private static float[] floats(JsonElement element) {
        com.google.gson.JsonArray array = element.getAsJsonArray();
        float[] result = new float[array.size()];
        for (int i = 0; i < array.size(); i++) {
            result[i] = array.get(i).getAsFloat();
        }
        return result;
    }

    private static JsonObject readJson(String path) throws Exception {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        Resource resource = resources
                .getResource(Identifier.fromNamespaceAndPath("cqlove", path))
                .orElseThrow(() -> new IllegalStateException("missing resource: " + path));
        try (InputStreamReader reader =
                     new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
