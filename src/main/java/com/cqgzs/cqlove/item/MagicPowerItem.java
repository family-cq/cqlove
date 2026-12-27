package com.cqgzs.cqlove.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * <b>手持装备魔力值（魔法攻击力）统一 API</b>。
 *
 * <p>凡实现本接口的物品（七大法杖、雷神之锤等），玩家拿在手上时都会把
 * {@link #magicPower()} 叠加进 {@code PlayerMagicData.magicPower(Player)} 这个「魔力基础值」，
 * 从而统一参与魔法技能 / 法术伤害计算（随元素精通、魔暴击一起缩放），
 * 也同步体现到 {@code /magic} 面板与召唤物继承。</p>
 *
 * <p>读取规则与法杖一致：主手优先，主手不是则看副手；两把都拿只取主手。</p>
 */
public interface MagicPowerItem {

    /** 该物品提供的魔力值（魔法攻击力） */
    int magicPower();

    /** 读取玩家当前手持装备提供的魔力值（主手优先，副手其次；都没有返回 0） */
    static int magicPowerOf(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof MagicPowerItem item) {
            return item.magicPower();
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof MagicPowerItem item) {
            return item.magicPower();
        }
        return 0;
    }
}
