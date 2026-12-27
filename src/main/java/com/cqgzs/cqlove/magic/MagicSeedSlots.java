package com.cqgzs.cqlove.magic;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import com.cqgzs.cqlove.PlatformMods;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * 精灵种子槽（Curios 槽位 {@code seed}）的动态数量管理。
 *
 * <p>槽位在数据包里以基础 size 0 定义（{@code data/cqlove/curios/slots/seed.json}）。
 * 每觉醒一个魔法系列，就给玩家该槽位追加一个 +1 的<b>临时槽位修饰符</b>
 * （Curios 15 的 {@code addTransientSlotModifier}），最多 4 个 ——
 * 即「每觉醒一次，饰品栏增加一个精灵种子槽」。</p>
 *
 * <p>临时修饰符不写入存档，登录、重生、数据包重载后会丢失，因此由
 * {@code MagicEvents} 在登录时与玩家 tick 中周期调用 {@link #sync(ServerPlayer)} 补齐。</p>
 */
public final class MagicSeedSlots {

    /** Curios 槽位 id（对应 data/cqlove/curios/slots/seed.json） */
    public static final String SLOT_ID = "seed";

    /** 最多觉醒 4 个系列 → 最多 4 个精灵种子槽 */
    public static final int MAX_SLOTS = 4;

    /** 槽位数量修饰符 id（固定不变，用于替换旧数值） */
    private static final Identifier MODIFIER_ID =
            Identifier.fromNamespaceAndPath(PlatformMods.MODID, "awakened_seed_slots");

    private MagicSeedSlots() {
    }

    /** 当前应提供的精灵种子槽数量 = min(已觉醒系列数, 4) */
    public static int targetSlots(ServerPlayer player) {
        return Math.min(MAX_SLOTS, MagicData.get(player).awakened().size());
    }

    /**
     * 把玩家「精灵种子槽」的数量同步为已觉醒系列数；幂等，可高频调用。
     */
    public static void sync(ServerPlayer player) {
        if (player == null) {
            return;
        }
        ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(player);
        if (handler == null) {
            return;
        }
        int target = targetSlots(player);
        AttributeModifier existing = null;
        for (AttributeModifier modifier : handler.getModifiers().get(SLOT_ID)) {
            if (modifier.id().equals(MODIFIER_ID)) {
                existing = modifier;
                break;
            }
        }
        if (existing != null && existing.amount() == (double) target) {
            return;
        }
        // 先移旧修饰符再加新的，避免同一 id 在 Curios 的 modifiersByOperation 里残留旧数值
        if (existing != null) {
            handler.removeSlotModifier(SLOT_ID, MODIFIER_ID);
        }
        if (target > 0) {
            handler.addTransientSlotModifier(SLOT_ID, MODIFIER_ID, target,
                    AttributeModifier.Operation.ADD_VALUE);
        }
    }
}
