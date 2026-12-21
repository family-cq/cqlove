package com.cqgzs.cqlove.client;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 风之翼的骨骼与动画资源（Blockbench 的 wings.bbmodel / wings.animation.json 转换而来）：
 * <ul>
 *   <li>{@code assets/cqlove/ghost/wings_bones.json} —— 7 根骨骼的层级 + pivot（bedrock px）；</li>
 *   <li>{@code assets/cqlove/ghost/wings_animation.json} —— flap 循环动画（2.4 秒）。</li>
 * </ul>
 *
 * <p>解析格式与 {@link GhostAssets} 完全一致（同一套 Blockbench 导出），独立成类避免耦合。
 * 坐标约定：pivot 是 bedrock 像素（1px = 1/16 格），rotation 是角度制。</p>
 */
public final class WingAssets {

    /** 骨骼顺序：与 wings_model.json 中 bones 的键顺序一致（纯客户端数据，无服务端物品） */
    public static final List<String> BONE_NAMES = List.of(
            "root", "wing_top_left", "wing_mid_left", "wing_bot_left",
            "wing_top_right", "wing_mid_right", "wing_bot_right");

    /**
     * 一根骨骼：名字 / 父骨骼（可空）/ 模型空间 pivot（px）/ 静态基础旋转（度）。
     *
     * <p>静态旋转是翅膀张开的初始姿态（如 top_left 的 [0,-12,-34]），
     * 动画的 rotation 是「post」叠加在它之上，两者必须相加才得到正确的翼形。</p>
     */
    public record Bone(String name, @Nullable String parent, float px, float py, float pz,
                       float rx, float ry, float rz) {
    }

    /** 一个关键帧：时间（秒）+ 数值 */
    public record Keyframe(float time, float x, float y, float z) {
    }

    /** 一个方块：相对骨骼 pivot 的 from/to（px）+ 6 面 UV（0~16 基准） */
    public record Cube(float[] from, float[] to, Map<String, float[]> uvs) {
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

    private static volatile @Nullable WingAssets instance;

    public static WingAssets get() {
        WingAssets assets = instance;
        if (assets == null) {
            synchronized (WingAssets.class) {
                if (instance == null) {
                    instance = load();
                }
                assets = instance;
            }
        }
        return assets;
    }

    public final List<Bone> bones = new ArrayList<>();
    /** 骨骼名 -> 该骨骼的 cube 列表（渲染层用） */
    public final Map<String, List<Cube>> cubes = new HashMap<>();
    private @Nullable Anim flap;

    private WingAssets() {
    }

    public @Nullable Anim flap() {
        return flap;
    }

    // ------------------------------------------------------------------
    // 解析
    // ------------------------------------------------------------------

    private static WingAssets load() {
        WingAssets assets = new WingAssets();
        try {
            parseBones(assets);
            parseCubes(assets);
            parseAnims(assets);
        } catch (Exception exception) {
            System.out.println("[cqlove] wing assets load failed: " + exception);
        }
        return assets;
    }

    private static void parseBones(WingAssets assets) throws Exception {
        JsonObject json = readJson("ghost/wings_bones.json");
        for (JsonElement element : json.getAsJsonArray("bones")) {
            JsonObject bone = element.getAsJsonObject();
            String parent = bone.has("parent") && !bone.get("parent").isJsonNull()
                    ? bone.get("parent").getAsString() : null;
            float[] pivot = floats(bone.get("pivot"));
            float[] rot = bone.has("rotation") ? floats(bone.get("rotation"))
                    : new float[] {0.0F, 0.0F, 0.0F};
            assets.bones.add(new Bone(bone.get("name").getAsString(), parent,
                    pivot[0], pivot[1], pivot[2], rot[0], rot[1], rot[2]));
        }
    }

    /** 解析合并模型 wings_model.json：骨骼名 -> cube（相对 pivot 的 from/to + 逐面 UV） */
    private static void parseCubes(WingAssets assets) throws Exception {
        JsonObject json = readJson("ghost/wings_model.json").getAsJsonObject("bones");
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
            List<Cube> list = new ArrayList<>();
            for (JsonElement el : entry.getValue().getAsJsonArray()) {
                JsonObject cube = el.getAsJsonObject();
                float[] from = floats(cube.get("from"));
                float[] to = floats(cube.get("to"));
                Map<String, float[]> uvs = new HashMap<>();
                JsonObject faces = cube.getAsJsonObject("faces");
                for (Map.Entry<String, JsonElement> face : faces.entrySet()) {
                    uvs.put(face.getKey(), floats(face.getValue().getAsJsonObject().get("uv")));
                }
                list.add(new Cube(from, to, uvs));
            }
            assets.cubes.put(entry.getKey(), list);
        }
    }

    private static void parseAnims(WingAssets assets) throws Exception {
        JsonObject json = readJson("ghost/wings_animation.json").getAsJsonObject("animations");
        // 取第一个动画（wings.bbmodel 里只有 animation.seraph_wings.flap）
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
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
            assets.flap = new Anim(length, loop, bones);
            break;
        }
    }

    /** 通道：{"0.0": {"post": {"vector": [x,y,z]}}} / {"0.0": [x,y,z]} 两种格式都兼容 */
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
