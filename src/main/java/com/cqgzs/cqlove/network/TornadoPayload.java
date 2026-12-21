package com.cqgzs.cqlove.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import com.cqgzs.cqlove.PlatformMods;

/**
 * 服务端 -> 客户端：一个「龙卷风特效」的生成 / 移动 / 销毁。
 *
 * <p>风系旋风与水系洪卷共用：客户端 {@code ClientTornadoLayer} 收到后用
 * tornado.bbmodel 导出的 8 骨骼模型画几何（带旋转动画），按 kind 选青色/蓝色贴图。
 * 服务端零实体、零物品、零渲染，只发位置与尺寸。</p>
 *
 * @param id     特效 id（服务端分配，唯一）
 * @param action 0=生成 1=更新位置 2=销毁
 * @param x,y,z  世界坐标（柱体中心）
 * @param width  柱体直径（格）
 * @param height 柱体高度（格）
 * @param kind   0=风系（青色）1=水系（蓝色）
 */
public record TornadoPayload(int id, int action,
                             double x, double y, double z,
                             float width, float height, int kind) implements CustomPacketPayload {

    public static final int ACTION_SPAWN = 0;
    public static final int ACTION_UPDATE = 1;
    public static final int ACTION_REMOVE = 2;

    public static final int KIND_WIND = 0;
    public static final int KIND_WATER = 1;

    public static final Type<TornadoPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(PlatformMods.MODID, "tornado_fx"));

    /** 手写 codec —— 8 个字段超出 StreamCodec.composite 的重载上限 */
    public static final StreamCodec<RegistryFriendlyByteBuf, TornadoPayload> CODEC =
            StreamCodec.of(TornadoPayload::encode, TornadoPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, TornadoPayload payload) {
        buf.writeVarInt(payload.id);
        buf.writeByte(payload.action);
        buf.writeDouble(payload.x);
        buf.writeDouble(payload.y);
        buf.writeDouble(payload.z);
        buf.writeFloat(payload.width);
        buf.writeFloat(payload.height);
        buf.writeVarInt(payload.kind);
    }

    private static TornadoPayload decode(RegistryFriendlyByteBuf buf) {
        return new TornadoPayload(
                buf.readVarInt(), buf.readByte(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readVarInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static TornadoPayload spawn(int id, double x, double y, double z,
                                       float width, float height, int kind) {
        return new TornadoPayload(id, ACTION_SPAWN, x, y, z, width, height, kind);
    }

    public static TornadoPayload update(int id, double x, double y, double z) {
        return new TornadoPayload(id, ACTION_UPDATE, x, y, z, 0.0F, 0.0F, 0);
    }

    public static TornadoPayload remove(int id) {
        return new TornadoPayload(id, ACTION_REMOVE, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, 0);
    }
}
