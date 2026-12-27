package com.cqgzs.cqlove.item;

import com.cqgzs.cqlove.magic.MagicElement;

/**
 * <b>元素武器统一标记接口</b>：手持该物品进行攻击时，伤害改为对应元素的魔法伤害。
 *
 * <p>覆盖两种攻击途径（由 {@link com.cqgzs.cqlove.magic.ElementalWeaponMagic} 统一转换）：</p>
 * <ul>
 *   <li><b>左键近战</b>：手持物品在主人侧，伤害事件里按主手物品的 {@link #attackElement()} 转换；</li>
 *   <li><b>右键弹射物</b>：弹射物实现 {@link com.cqgzs.cqlove.magic.ElementalProjectile}，
 *       命中实体造成的伤害按其 {@code element()} 转换。</li>
 * </ul>
 *
 * <p>转换后的伤害使用 {@code cqlove:magic_<元素>} 伤害类型：绕过护甲、吃魔法抗性、
 * 正常附着元素并触发元素反应，与原版/Boss 的元素攻击同一套体系。</p>
 */
public interface ElementalWeaponItem {

    /** 这把武器攻击附带的元素 */
    MagicElement attackElement();
}
