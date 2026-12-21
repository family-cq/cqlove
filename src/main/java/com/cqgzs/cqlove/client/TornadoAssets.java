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
 * 龙卷风资源（tornado.bbmodel 导出，纯客户端渲染层用）：
 * <ul>
 *   <li>{@code ghost/tornado_model.json} —— 8 骨骼的 cube 几何（相对各自 pivot + 逐面 UV）；</li>
 *   <li>{@code ghost/tornado_bones.json} —— 骨骼层级 + pivot + 静态旋转；</li>
 *   <li>{@code ghost/tornado_animation.json} —— spin 动画（每层不同速度旋转，4 秒循环）。</li>
 * </ul>
 *
 * <p>坐标用 bbmodel 原始值（与 preview_spin.py 视觉验证一致），bedrock px = 1/16 格。
 * 动画 rotation 关键帧是裸数组 [x,y,z]（度）。</p>
 */
public final class TornadoAssets {

    /** 骨骼顺序：与 tornado_model.json / tornado_bones.json 一致 */
    public static final List<String> BONE_NAMES = List.of(
            "root", "debris", "funnel_0", "funnel_1", "funnel_2",
            "funnel_3", "funnel_4", "cloud_top");

    public record Bone(String name, @Nullable String parent, float px, float py, float pz,
                       float rx, float ry, float rz) {
    }

    public record Cube(float[] from, float[] to, Map<String, float[]> uvs) {
    }

    public record Keyframe(float time, float x, float y, float z) {
    }

    private static volatile @Nullable TornadoAssets instance;

    public static TornadoAssets get() {
        TornadoAssets assets = instance;
        if (assets == null) {
            synchronized (TornadoAssets.class) {
                if (instance == null) {
                    instance = load();
                }
                assets = instance;
            }
        }
        return assets;
    }

    public final List<Bone> bones = new ArrayList<>();
    public final Map<String, List<Cube>> cubes = new HashMap<>();
    /** 骨骼名 -> 通道 -> 关键帧（spin 动画） */
    public final Map<String, Map<String, List<Keyframe>>> anim = new HashMap<>();
    public float animLength = 4.0F;

    private TornadoAssets() {
    }

    private static TornadoAssets load() {
        TornadoAssets assets = new TornadoAssets();
        try {
            parseBones(assets);
            parseCubes(assets);
            parseAnim(assets);
        } catch (Exception exception) {
            System.out.println("[cqlove] tornado assets load failed: " + exception);
        }
        return assets;
    }

    private static void parseBones(TornadoAssets assets) throws Exception {
        JsonObject json = readJson("ghost/tornado_bones.json");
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

    private static void parseCubes(TornadoAssets assets) throws Exception {
        JsonObject json = readJson("ghost/tornado_model.json").getAsJsonObject("bones");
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

    private static void parseAnim(TornadoAssets assets) throws Exception {
        JsonObject anims = readJson("ghost/tornado_animation.json").getAsJsonObject("animations");
        for (Map.Entry<String, JsonElement> entry : anims.entrySet()) {
            JsonObject anim = entry.getValue().getAsJsonObject();
            assets.animLength = anim.has("animation_length")
                    ? anim.get("animation_length").getAsFloat() : 4.0F;
            JsonObject bones = anim.getAsJsonObject("bones");
            for (Map.Entry<String, JsonElement> boneEntry : bones.entrySet()) {
                Map<String, List<Keyframe>> channels = new HashMap<>();
                JsonObject channelsJson = boneEntry.getValue().getAsJsonObject();
                for (Map.Entry<String, JsonElement> ch : channelsJson.entrySet()) {
                    List<Keyframe> frames = new ArrayList<>();
                    JsonObject keyframes = ch.getValue().getAsJsonObject();
                    for (Map.Entry<String, JsonElement> kf : keyframes.entrySet()) {
                        try {
                            float time = Float.parseFloat(kf.getKey());
                            float[] vec = parseVector(kf.getValue());
                            frames.add(new Keyframe(time, vec[0], vec[1], vec[2]));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    frames.sort((a, b) -> Float.compare(a.time(), b.time()));
                    channels.put(ch.getKey(), frames);
                }
                assets.anim.put(boneEntry.getKey(), channels);
            }
            break; // 只有一个 spin 动画
        }
    }

    private static float[] parseVector(JsonElement element) {
        if (element.isJsonArray()) {
            return floats(element);
        }
        JsonObject obj = element.getAsJsonObject();
        if (obj.has("post")) {
            return parseVector(obj.get("post"));
        }
        if (obj.has("vector")) {
            return floats(obj.get("vector"));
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
        Resource resource = resources.getResource(Identifier.fromNamespaceAndPath("cqlove", path))
                .orElseThrow(() -> new IllegalStateException("missing resource: " + path));
        try (InputStreamReader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
