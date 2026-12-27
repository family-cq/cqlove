package com.cqgzs.cqlove.item;

import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import com.cqgzs.cqlove.magic.MagicData;
import com.cqgzs.cqlove.magic.MagicElement;
import com.cqgzs.cqlove.magic.MagicSeedSlots;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 精灵种子物品（18 魔法系 × 9 品级，共 162 个）。
 *
 * <p>作为 Curio 饰品佩戴在「精灵种子槽（{@code seed}）」中：
 * 该槽位数量 = 玩家已觉醒的魔法系列数（1~4），且只有已觉醒系列的种子才能放进槽位。
 * 佩戴后由 {@link com.cqgzs.cqlove.magic.MagicSeedBonus} 读取，
 * 对对应系列的魔法最终伤害（含该系列召唤物）乘以 {@link MagicSeeds.Grade#multiplier()}。</p>
 */
public class MagicSeedItem extends Item implements ICurioItem {

    private final MagicElement element;
    private final MagicSeeds.Grade grade;

    public MagicSeedItem(MagicElement element, MagicSeeds.Grade grade, Properties properties) {
        super(properties);
        this.element = element;
        this.grade = grade;
    }

    /** 所属魔法系 */
    public MagicElement element() {
        return element;
    }

    /** 种子品级 */
    public MagicSeeds.Grade grade() {
        return grade;
    }

    /** 对应系列魔法最终伤害倍率 */
    public double multiplier() {
        return grade.multiplier();
    }

    /**
     * 只能放进「精灵种子槽」，且必须已经觉醒对应魔法系列。
     */
    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (slotContext == null || !MagicSeedSlots.SLOT_ID.equals(slotContext.identifier())) {
            return false;
        }
        // 客户端也有同步来的觉醒列表，允许两侧都判定，便于 Curios 界面预览合法槽位
        if (slotContext.entity() instanceof Player player) {
            return MagicData.get(player).hasAwakened(element);
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.cqlove.seed.bonus",
                        element.display(), formatMultiplier(grade.multiplier()))
                .withStyle(style -> style.withColor(element.color())));
        tooltip.accept(Component.translatable("tooltip.cqlove.seed.only_awakened", element.display())
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    private static String formatMultiplier(double multiplier) {
        return String.format(Locale.ROOT, "%.1f", multiplier);
    }
}
