package com.cqgzs.cqlove.client;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.entity.ElfKind;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 精灵模型 / 动画 / 贴图资源（由 {@code D:/ai_workbuddy/elf/export_elf_to_mod.py} 从 bbmodel 导出）。
 *
 * <p>资源路径：{@code assets/cqlove/elf/<模型>_model.json}、{@code <模型>_anim.json}，
 * 贴图 {@code assets/cqlove/textures/entity/<模型>.png}。</p>
 */
public final class ElfAssets {

    /** 一根骨骼：名字 / 父骨骼 / pivot(px) / 静态旋转(度) */
    public record Bone(String name, @Nullable String parent, float[] origin, float[] rotation) {
    }

    /** 一个方块：from/to(px) + 6 面 UV 像素矩形 */
    public record Cube(float[] from, float[] to, Map<String, float[]> uvs) {
    }

    /** 关键帧：时间(秒) + 三维值 */
    public record Keyframe(float time, float x, float y, float z) {
    }

    /** 一段动画：时长 / 是否循环 / 骨骼 -> 通道 -> 关键帧（升序） */
    public static final class Anim {
        public final float length;
        public final boolean loop;
        public final Map<String, Map<String, List<Keyframe>>> bones;

        Anim(float length, boolean loop, Map<String, Map<String, List<Keyframe>>> bones) {
            this.length = length;
            this.loop = loop;
            this.bones = bones;
        }
    }

    /** 一套模型资源 */
    public static final class Model {
        public final Identifier texture;
        public final float texW;
        public final float texH;
        public final List<Bone> bones;
        public final Map<String, Bone> boneByName;
        public final Map<String, List<Cube>> cubes;
        public final Map<String, Anim> anims;

        Model(Identifier texture, float texW, float texH, List<Bone> bones,
              Map<String, List<Cube>> cubes, Map<String, Anim> anims) {
            this.texture = texture;
            this.texW = texW;
            this.texH = texH;
            this.bones = bones;
            this.boneByName = new HashMap<>();
            for (Bone bone : bones) {
                this.boneByName.put(bone.name(), bone);
            }
            this.cubes = cubes;
            this.anims = anims;
        }
    }

    private static final Map<ElfKind, Model> CACHE = new EnumMap<>(ElfKind.class);

    private ElfAssets() {
    }

    /** 取某种精灵的模型资源（加载失败返回 null，只打一次日志） */
    public static @Nullable Model get(ElfKind kind) {
        Model cached = CACHE.get(kind);
        if (cached != null) {
            return cached;
        }
        try {
            Model model = load(kind);
            CACHE.put(kind, model);
            PlatformMods.LOGGER.info("[cqlove][elf] 已加载模型 {}：{} 根骨骼 / {} 个绘制骨骼 / {} 段动画",
                    kind.modelName(), model.bones.size(), model.cubes.size(), model.anims.size());
            return model;
        } catch (Exception exception) {
            PlatformMods.LOGGER.error("[cqlove][elf] 加载模型 {} 失败", kind.modelName(), exception);
            return null;
        }
    }

    /** 退出世界后清空缓存（方便资源重载/调试） */
    public static void clear() {
        CACHE.clear();
    }

    private static Model load(ElfKind kind) throws Exception {
        String modelName = kind.modelName();
        JsonObject modelJson = readJson("elf/" + modelName + "_model.json");
        float texW = modelJson.has("textureWidth") ? modelJson.get("textureWidth").getAsFloat() : 512.0F;
        float texH = modelJson.has("textureHeight") ? modelJson.get("textureHeight").getAsFloat() : 512.0F;

        List<Bone> bones = new ArrayList<>();
        for (JsonElement element : modelJson.getAsJsonArray("bones")) {
            JsonObject bone = element.getAsJsonObject();
            String parent = bone.has("parent") && !bone.get("parent").isJsonNull()
                    ? bone.get("parent").getAsString() : null;
            bones.add(new Bone(bone.get("name").getAsString(), parent,
                    floats(bone.get("origin")), floats(bone.get("rotation"))));
        }

        Map<String, List<Cube>> cubes = new HashMap<>();
        JsonObject cubeJson = modelJson.getAsJsonObject("cubes");
        for (Map.Entry<String, JsonElement> entry : cubeJson.entrySet()) {
            List<Cube> list = new ArrayList<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                JsonObject cube = element.getAsJsonObject();
                Map<String, float[]> uvs = new HashMap<>();
                for (Map.Entry<String, JsonElement> face : cube.getAsJsonObject("uvs").entrySet()) {
                    uvs.put(face.getKey(), floats(face.getValue()));
                }
                list.add(new Cube(floats(cube.get("from")), floats(cube.get("to")), uvs));
            }
            cubes.put(entry.getKey(), list);
        }

        Map<String, Anim> anims = new HashMap<>();
        JsonObject animJson = readJson("elf/" + modelName + "_anim.json");
        for (Map.Entry<String, JsonElement> entry : animJson.entrySet()) {
            JsonObject anim = entry.getValue().getAsJsonObject();
            float length = anim.has("length") ? anim.get("length").getAsFloat() : 1.0F;
            boolean loop = anim.has("loop") && anim.get("loop").getAsBoolean();
            Map<String, Map<String, List<Keyframe>>> bonesAnim = new HashMap<>();
            if (anim.has("bones")) {
                for (Map.Entry<String, JsonElement> boneEntry : anim.getAsJsonObject("bones").entrySet()) {
                    Map<String, List<Keyframe>> channels = new HashMap<>();
                    for (Map.Entry<String, JsonElement> channelEntry : boneEntry.getValue().getAsJsonObject().entrySet()) {
                        List<Keyframe> frames = new ArrayList<>();
                        for (JsonElement frameEl : channelEntry.getValue().getAsJsonArray()) {
                            float[] values = floats(frameEl);
                            if (values.length >= 4) {
                                frames.add(new Keyframe(values[0], values[1], values[2], values[3]));
                            }
                        }
                        channels.put(channelEntry.getKey(), frames);
                    }
                    bonesAnim.put(boneEntry.getKey(), channels);
                }
            }
            anims.put(entry.getKey(), new Anim(length, loop, bonesAnim));
        }

        Identifier texture = Identifier.fromNamespaceAndPath(PlatformMods.MODID, "textures/entity/" + modelName + ".png");
        return new Model(texture, texW, texH, bones, cubes, anims);
    }

    private static float[] floats(JsonElement element) {
        JsonArray array = element.getAsJsonArray();
        float[] result = new float[array.size()];
        for (int i = 0; i < array.size(); i++) {
            result[i] = array.get(i).getAsFloat();
        }
        return result;
    }

    private static JsonObject readJson(String path) throws Exception {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        Resource resource = resources.getResource(Identifier.fromNamespaceAndPath(PlatformMods.MODID, path))
                .orElseThrow(() -> new IllegalStateException("missing resource: " + path));
        try (InputStreamReader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}
