package com.cqgzs.cqlove.magic;

/**
 * 元素武器发射的弹射物（雷神之锤、元素箭矢等）：
 * 命中实体造成的伤害由 {@link ElementalWeaponMagic} 转为 {@link #element()} 对应的元素魔法伤害。
 */
public interface ElementalProjectile {

    /** 该弹射物命中时附带的元素 */
    MagicElement element();
}
