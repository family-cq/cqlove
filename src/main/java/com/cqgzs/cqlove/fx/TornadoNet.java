package com.cqgzs.cqlove.fx;

import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import com.cqgzs.cqlove.network.TornadoPayload;

/**
 * 龙卷风特效的服务端广播工具（风系旋风 / 水系洪卷共用）。
 *
 * <p>服务端不建实体、不注册物品，只发位置/尺寸给附近客户端，
 * 客户端 ClientTornadoLayer 读 tornado.bbmodel 模型自己画几何。</p>
 */
public final class TornadoNet {

    private static final double VIEW_RADIUS = 96.0D;
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    private TornadoNet() {
    }

    public static int nextId() {
        return NEXT_ID.getAndIncrement();
    }

    /** 生成 */
    public static void spawn(ServerLevel level, Vec3 pos, float width, float height, int kind) {
        broadcast(level, pos, TornadoPayload.spawn(nextId(), pos.x, pos.y, pos.z,
                width, height, kind));
    }

    /** 生成（指定 id，供句柄持续更新用） */
    public static int spawn(ServerLevel level, Vec3 pos, float width, float height,
                            int kind, int id) {
        broadcast(level, pos, TornadoPayload.spawn(id, pos.x, pos.y, pos.z,
                width, height, kind));
        return id;
    }

    /** 移动 */
    public static void update(ServerLevel level, Vec3 pos, int id) {
        broadcast(level, pos, TornadoPayload.update(id, pos.x, pos.y, pos.z));
    }

    /** 销毁 */
    public static void remove(ServerLevel level, Vec3 pos, int id) {
        broadcast(level, pos, TornadoPayload.remove(id));
    }

    /** 发给附近玩家 */
    private static void broadcast(ServerLevel level, Vec3 pos, TornadoPayload payload) {
        double radiusSqr = VIEW_RADIUS * VIEW_RADIUS;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(pos.x, pos.y, pos.z) <= radiusSqr) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
