package com.cqgzs.cqlove.item;

import com.cqgzs.cqlove.magic.MagicElement;

/**
 * <b>元素武器标记接口</b>：手持该物品近战攻击时，按 {@link #procChance()} 概率触发元素效果——
 * 触发的那一击改为 {@link #attackElement()} 对应的元素魔法伤害，未触发则保持原版物理伤害。
 *
 * <p>由 {@link com.cqgzs.cqlove.magic.ElementalWeaponMagic} 在伤害结算前统一判定与转换；
 * 触发时还会落下视觉闪电并点燃目标（雷神之锤的原有左键表现）。
 * 右键/投掷弹射物则见 {@link com.cqgzs.cqlove.magic.ElementalProjectile}。</p>
 */
public interface ElementalWeaponItem {

    /** 触发时这一击附带的元素 */
    MagicElement attackElement();

    /** 每次近战命中触发元素转化的概率（0~1）；默认必定触发 */
    default double procChance() {
        return 1.0D;
    }
}
