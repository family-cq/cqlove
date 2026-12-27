package com.cqgzs.cqlove.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import com.cqgzs.cqlove.magic.MagicElement;

/**
 * 魔法种子：18 个魔法系列 × 9 个种子品级 = 162 个物品，统一放进独立的「魔法种子」创造模式 Tab。
 *
 * <p>种子品级（由低到高）：灵种（小/大/圆满）→ 魂种（小/大/圆满）→ 天种（小/大/圆满）。</p>
 *
 * <p>同系 9 个物品共用该系的一张灵种贴图（64×64 光球）：
 * {@code assets/cqlove/textures/item/seed_<系>.png}，按 {@link #ELEMENT_ORDER} 顺序对应
 * colors 目录的第 1~18 张图（1 雷紫 → 18 空间玻璃）。</p>
 *
 * <p>必须先在物品注册事件之前调用 {@link #bootstrap()} 完成登记（由 {@link MagicTab#register} 调用）。</p>
 */
public final class MagicSeeds {

    /** 18 个魔法系在种子编号 / 创造栏中的固定顺序（对应 colors/1.png ~ 18.png） */
    public static final List<MagicElement> ELEMENT_ORDER = List.of(
            MagicElement.THUNDER, MagicElement.FIRE, MagicElement.WIND, MagicElement.WATER,
            MagicElement.LIGHT, MagicElement.EARTH, MagicElement.ICE, MagicElement.MIND,
            MagicElement.POISON, MagicElement.HEAL, MagicElement.SOUND, MagicElement.SHADOW,
            MagicElement.PLANT, MagicElement.BLESS, MagicElement.CURSE, MagicElement.SUMMON,
            MagicElement.UNDEAD, MagicElement.SPACE);

    /** 9 个种子品级（id 用于注册名，cn 用于中文名，en 用于英文名，multiplier 为对应系列魔法最终伤害倍率） */
    public enum Grade {
        SMALL_SPIRIT("small_spirit", "小灵种", "Small Spirit", 1.1D),
        GREAT_SPIRIT("great_spirit", "大灵种", "Great Spirit", 1.2D),
        PERFECT_SPIRIT("perfect_spirit", "圆满灵种", "Perfect Spirit", 1.4D),
        SMALL_SOUL("small_soul", "小魂种", "Small Soul", 1.7D),
        GREAT_SOUL("great_soul", "大魂种", "Great Soul", 2.1D),
        PERFECT_SOUL("perfect_soul", "圆满魂种", "Perfect Soul", 2.6D),
        SMALL_HEAVEN("small_heaven", "小天种", "Small Heaven", 3.2D),
        GREAT_HEAVEN("great_heaven", "大天种", "Great Heaven", 3.9D),
        PERFECT_HEAVEN("perfect_heaven", "圆满天种", "Perfect Heaven", 4.7D);

        private final String id;
        private final String cn;
        private final String en;
        private final double multiplier;

        Grade(String id, String cn, String en, double multiplier) {
            this.id = id;
            this.cn = cn;
            this.en = en;
            this.multiplier = multiplier;
        }

        /** 注册名用的英文 id（如 small_spirit） */
        public String id() {
            return id;
        }

        /** 中文品级名（如 小灵种） */
        public String cn() {
            return cn;
        }

        /** 英文品级名（如 Small Spirit） */
        public String en() {
            return en;
        }

        /** 对应系列魔法最终伤害倍率（1.1 / 1.2 / ... / 4.7） */
        public double multiplier() {
            return multiplier;
        }
    }

    /** 系 → 该系 9 个种子（按 {@link Grade} 顺序） */
    private static final Map<MagicElement, List<DeferredItem<Item>>> BY_ELEMENT =
            new EnumMap<>(MagicElement.class);
    /** 全部种子：先按系顺序，再按品级顺序 */
    private static final List<DeferredItem<Item>> ALL = new ArrayList<>();
    private static boolean bootstrapped;

    private MagicSeeds() {
    }

    /**
     * 向 {@link MagicItems#ITEMS} 登记 18×9 个种子物品；可重复调用，但必须在物品注册事件之前完成。
     */
    public static synchronized void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        for (MagicElement element : ELEMENT_ORDER) {
            List<DeferredItem<Item>> gradeItems = new ArrayList<>(Grade.values().length);
            for (Grade grade : Grade.values()) {
                String id = itemId(element, grade);
                DeferredItem<Item> item = MagicItems.ITEMS.registerItem(id,
                        properties -> new MagicSeedItem(element, grade, properties),
                        () -> new Item.Properties().stacksTo(64));
                gradeItems.add(item);
                ALL.add(item);
            }
            BY_ELEMENT.put(element, List.copyOf(gradeItems));
        }
    }

    /** 注册名：<系>_<品级>_seed，例如 thunder_small_spirit_seed */
    public static String itemId(MagicElement element, Grade grade) {
        return element.id() + "_" + grade.id() + "_seed";
    }

    /** 全部种子：按系顺序、再按品级顺序（小灵种 → … → 圆满天种） */
    public static List<DeferredItem<Item>> all() {
        return Collections.unmodifiableList(ALL);
    }

    /** 指定魔法系的 9 个种子（按 {@link Grade} 顺序） */
    public static List<DeferredItem<Item>> of(MagicElement element) {
        List<DeferredItem<Item>> list = BY_ELEMENT.get(element);
        return list == null ? List.of() : list;
    }

    /** 指定系、指定品级的种子 */
    public static DeferredItem<Item> get(MagicElement element, Grade grade) {
        return of(element).get(grade.ordinal());
    }

    /** 「魔法种子」Tab 图标：光系（黄色，colors/5.png）小灵种 */
    public static DeferredItem<Item> tabIcon() {
        return get(MagicElement.LIGHT, Grade.SMALL_SPIRIT);
    }
}
