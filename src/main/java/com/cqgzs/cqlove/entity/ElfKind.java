package com.cqgzs.cqlove.entity;

import com.cqgzs.cqlove.item.MagicSeeds;

/**
 * 精灵种类（模型 / 生成维度 / 掉落品级 / 属性倍率）。
 *
 * <p>每种精灵按生成区域再分 3 个阶级（tier 0/1/2），阶级只影响属性倍率与掉落种子品级，
 * 模型与动画共用同一种精灵的模型。</p>
 */
public enum ElfKind {

    /** 小精灵：主世界，灵种（小/大/圆满），护甲/魔抗 10/15/20 */
    FOREST("elf", "小精灵", new double[] {1.1D, 1.2D, 1.4D}, new double[] {10.0D, 15.0D, 20.0D}, false,
            MagicSeeds.Grade.SMALL_SPIRIT, MagicSeeds.Grade.GREAT_SPIRIT, MagicSeeds.Grade.PERFECT_SPIRIT),
    /** 地狱精灵：下界，魂种（小/大/圆满），敌对，护甲/魔抗 25/30/35 */
    HELL("hell_elf", "地狱精灵", new double[] {1.7D, 2.1D, 2.6D}, new double[] {25.0D, 30.0D, 35.0D}, true,
            MagicSeeds.Grade.SMALL_SOUL, MagicSeeds.Grade.GREAT_SOUL, MagicSeeds.Grade.PERFECT_SOUL),
    /** 末地精灵：末地，天种（小/大/圆满），敌对，护甲/魔抗 40/45/50 */
    END("end_elf", "末地精灵", new double[] {3.2D, 3.9D, 4.7D}, new double[] {40.0D, 45.0D, 50.0D}, true,
            MagicSeeds.Grade.SMALL_HEAVEN, MagicSeeds.Grade.GREAT_HEAVEN, MagicSeeds.Grade.PERFECT_HEAVEN);

    private final String id;
    private final String cnName;
    private final double[] multipliers;
    private final double[] defenses;
    private final boolean defaultHostile;
    private final MagicSeeds.Grade[] grades;

    ElfKind(String id, String cnName, double[] multipliers, double[] defenses,
            boolean defaultHostile, MagicSeeds.Grade... grades) {
        this.id = id;
        this.cnName = cnName;
        this.multipliers = multipliers;
        this.defenses = defenses;
        this.defaultHostile = defaultHostile;
        this.grades = grades;
    }

    /** 实体注册名（cqlove:<id>） */
    public String id() {
        return id;
    }

    /** 中文名（用于提示与日志） */
    public String cnName() {
        return cnName;
    }

    /** 指定阶级（0/1/2）的属性倍率：铁傀儡攻击 / 防御（生命上限）乘以该值 */
    public double multiplier(int tier) {
        return multipliers[Math.max(0, Math.min(multipliers.length - 1, tier))];
    }

    /** 指定阶级（0/1/2）的护甲值与魔抗值（两者相同：10/15/20、25/30/35、40/45/50） */
    public double defense(int tier) {
        return defenses[Math.max(0, Math.min(defenses.length - 1, tier))];
    }

    /** 默认是否敌对（地狱精灵 / 末地精灵默认敌对；小精灵友好，被玩家攻击后转敌对） */
    public boolean defaultHostile() {
        return defaultHostile;
    }

    /** 指定阶级掉落的种子品级 */
    public MagicSeeds.Grade grade(int tier) {
        return grades[Math.max(0, Math.min(grades.length - 1, tier))];
    }

    /** 模型 / 贴图 / 动画资源名（elf / elf_red / elf_black） */
    public String modelName() {
        return switch (this) {
            case FOREST -> "elf";
            case HELL -> "elf_red";
            case END -> "elf_black";
        };
    }
}
