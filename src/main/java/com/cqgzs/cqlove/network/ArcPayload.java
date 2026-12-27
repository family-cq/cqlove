package com.cqgzs.cqlove.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * 服务端 -> 客户端：<b>一条电弧</b>（雷电特效）的生成包。
 *
 * <p>雷电和普通特效（{@link VisualFxPayload}）走不同的路：普通特效是「一个 Display 实体 = 一个模型」，
 * 而雷电是一条<b>程序化生成的折线 + 分叉</b>，一条雷就有几十段。如果每段都建实体，狂舞一次 15 条雷
 * 就是上千个实体，必卡。</p>
 *
 * <p>所以雷电只发这一个包描述「从哪到哪、多粗、长几根分叉、活多久、随机种子」，
 * 客户端收到后交给 {@code ClientArcs}，由它在本地生成折线几何、自己每 2 tick 抖一次，
 * 最后用一次 {@code submitCustomGeometry} 把整条雷（含全部分叉）画完。服务端零几何计算、零实体。</p>
 *
 * <p>{@code seed} 决定这一条雷的形状：同一个 seed 重新生成得到同一条折线，
 * 客户端抖动时递增 seed 就能让电弧「跳」，但不会跳得太乱。</p>
 *
 * <p><b>跟随实体</b>：{@code followEntityId == 0} 时 {@code (x0,y0,z0)/(x1,y1,z1)} 是世界绝对坐标；
 * 非 0 时这两个点是相对该实体脚底坐标的<b>偏移量</b>，客户端渲染时实时用实体插值位置加上偏移，
 * 因此电弧可以牢牢钉在移动中的玩家/生物身上（例如寂雷死光的高速跟随雷环），不会因速度过快而被甩掉。</p>
 */
public record ArcPayload(
        int id,
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        float thickness,
        int branches,
        int lifeTicks,
        long seed,
        int followEntityId) implements CustomPacketPayload {

    /** 需要广播的距离（格）：超过这个距离的玩家看不到这条雷，不必发包 */
    public static final double VIEW_RANGE = 128.0D;

    public static final Type<ArcPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("cqlove", "arc"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcPayload> CODEC =
            StreamCodec.of(ArcPayload::encode, ArcPayload::decode);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void encode(RegistryFriendlyByteBuf buf, ArcPayload payload) {
        buf.writeVarInt(payload.id);
        buf.writeDouble(payload.x0);
        buf.writeDouble(payload.y0);
        buf.writeDouble(payload.z0);
        buf.writeDouble(payload.x1);
        buf.writeDouble(payload.y1);
        buf.writeDouble(payload.z1);
        buf.writeFloat(payload.thickness);
        buf.writeVarInt(payload.branches);
        buf.writeVarInt(payload.lifeTicks);
        buf.writeLong(payload.seed);
        buf.writeVarInt(payload.followEntityId);
    }

    private static ArcPayload decode(RegistryFriendlyByteBuf buf) {
        return new ArcPayload(
                buf.readVarInt(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readLong(),
                buf.readVarInt());
    }
}
