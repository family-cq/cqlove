package com.cqgzs.cqlove.magic;

import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import com.cqgzs.cqlove.network.ArcPayload;

/**
 * 雷电特效的统一发送入口（服务端）。
 *
 * <p>和 {@code FxNet} 一样的分工：这里只负责「告诉客户端哪里要出现一条什么样的雷」，
 * 折线怎么长、分叉怎么分、每帧怎么抖，全部在客户端的 {@code ClientArcs} 里做。
 * 服务端不算一个顶点。</p>
 */
public final class ArcFx {

    /** 天雷的默认起点高度（落点上方多少格） */
    private static final double SKY_HEIGHT = 42.0D;

    /** 一条雷默认的芯线半宽（格）：原版闪电最细处是 0.1，这里取 0.05（外晕约 0.35 格，远看仍是一条亮线） */
    public static final float DEFAULT_THICKNESS = 0.05F;

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    private ArcFx() {
    }

    /**
     * 两点之间一条电弧（技能连线、附雷特效、雷神环绕都用这个）。
     *
     * @param thickness  芯线半宽（格），分叉会自动按层级变细
     * @param branches   分叉数量上限
     * @param lifeTicks  存活 tick
     */
    public static void bolt(ServerLevel level, Vec3 from, Vec3 to, float thickness, int branches, int lifeTicks) {
        if (from.distanceToSqr(to) < 1.0E-4D) {
            return;
        }
        ArcPayload payload = new ArcPayload(
                NEXT_ID.getAndIncrement(),
                from.x, from.y, from.z,
                to.x, to.y, to.z,
                thickness, branches, lifeTicks,
                level.getRandom().nextLong(), 0);
        broadcast(level, payload, from.add(to).scale(0.5D));
    }

    /**
     * 跟随实体的电弧：{@code fromOffset/toOffset} 相对 {@code anchor} 脚底坐标。
     * 客户端每帧用实体的插值位置加上偏移来画，所以无论玩家跑得多快（风之翼、骑乘、弹射等）
     * 这条雷都会牢牢贴在实体身上，不会被甩在身后。
     */
    public static void boltFollowing(ServerLevel level, Entity anchor, Vec3 fromOffset, Vec3 toOffset,
                                     float thickness, int branches, int lifeTicks) {
        if (fromOffset.distanceToSqr(toOffset) < 1.0E-4D) {
            return;
        }
        ArcPayload payload = new ArcPayload(
                NEXT_ID.getAndIncrement(),
                fromOffset.x, fromOffset.y, fromOffset.z,
                toOffset.x, toOffset.y, toOffset.z,
                thickness, branches, lifeTicks,
                level.getRandom().nextLong(), anchor.getId());
        broadcast(level, payload, anchor.position().add(fromOffset).add(toOffset).scale(0.5D));
    }

    /**
     * 天雷：从落点上空劈下来。
     *
     * <p>一次发三条 —— 一条主雷（粗、分叉多）+ 两条细旁雷（起点错开、落点几乎重合）。
     * 三条在落点附近叠加，加法混合下自然出现「过曝的一束」，这是电影里雷击最常见的形态；
     * 只发一条的话再亮也只是一根线。</p>
     */
    public static void skyBolt(ServerLevel level, Vec3 target) {
        RandomSource rnd = level.getRandom();
        // 主雷：起点略微偏离正上方，整条雷不是死板的垂直
        Vec3 top = target.add(rnd.nextDouble() * 2.4D - 1.2D,
                SKY_HEIGHT + rnd.nextDouble() * 8.0D,
                rnd.nextDouble() * 2.4D - 1.2D);
        bolt(level, top, target, DEFAULT_THICKNESS, 12, 9);

        // 两条旁雷：更细、更短命，落点在同一处附近
        for (int i = 0; i < 2; i++) {
            Vec3 sideTop = top.add(rnd.nextDouble() * 5.0D - 2.5D, rnd.nextDouble() * 4.0D - 2.0D,
                    rnd.nextDouble() * 5.0D - 2.5D);
            Vec3 sideHit = target.add(rnd.nextDouble() * 1.2D - 0.6D, 0.0D,
                    rnd.nextDouble() * 1.2D - 0.6D);
            bolt(level, sideTop, sideHit, DEFAULT_THICKNESS * 0.62F, 7, 7);
        }
    }

    /** 两点之间的一条短电弧（附雷、前摇电弧用，寿命很短） */
    public static void spark(ServerLevel level, Vec3 from, Vec3 to) {
        bolt(level, from, to, DEFAULT_THICKNESS * 0.7F, 3, 6);
    }

    private static void broadcast(ServerLevel level, ArcPayload payload, Vec3 center) {
        double limit = ArcPayload.VIEW_RANGE * ArcPayload.VIEW_RANGE;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center.x, center.y, center.z) <= limit) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
