package com.cqgzs.cqlove.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import com.cqgzs.cqlove.item.MagicSeedItem;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * 精灵种子的伤害增益结算。
 *
 * <ul>
 *   <li><b>玩家魔法伤害</b>：{@link MagicDamage#magicDamage} 按现有公式算出最终伤害
 *       （技能伤害+魔力值 → 元素精通 → 角斗场 → 魔暴击）之后，再乘以对应系列种子的倍率；</li>
 *   <li><b>召唤物</b>：召唤物的魔法伤害（{@link SummonStats#magicDamage}）同理乘主人对应系列种子的倍率；
 *       召唤物本体的攻击则在 {@link #applySummonDamage} 里按主人对应系列种子倍率放大。</li>
 * </ul>
 *
 * <p>同一系列在多个槽位放了多颗种子时<b>取最高倍率</b>（不叠乘）；不同系列互不影响。</p>
 */
public final class MagicSeedBonus {

    private MagicSeedBonus() {
    }

    /**
     * 玩家佩戴的精灵种子对指定魔法系的最终伤害倍率（没有对应种子返回 1.0）。
     */
    public static double multiplier(ServerPlayer player, MagicElement element) {
        if (player == null || element == null) {
            return 1.0D;
        }
        ICuriosItemHandler handler = CuriosApi.getCuriosInventoryOrNull(player);
        if (handler == null) {
            return 1.0D;
        }
        ICurioStacksHandler seedHandler = handler.getCurios().get(MagicSeedSlots.SLOT_ID);
        if (seedHandler == null) {
            return 1.0D;
        }
        IDynamicStackHandler stacks = seedHandler.getStacks();
        double best = 1.0D;
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack stack = stacks.getStackInSlot(i);
            if (stack.getItem() instanceof MagicSeedItem seed && seed.element() == element) {
                best = Math.max(best, seed.multiplier());
            }
        }
        return best;
    }

    /**
     * 召唤物本体造成的伤害（物理攻击等，元素魔法走 MagicDamage/SummonStats 不在重复）。
     * 按召唤物所属系列（召唤系 / 亡灵系）取主人佩戴的对应种子倍率放大。
     */
    public static void applySummonDamage(LivingIncomingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)) {
            return;
        }
        MagicElement element = SummonRegistry.elementOf(livingAttacker);
        if (element == null) {
            return;
        }
        if (!(livingAttacker.level() instanceof ServerLevel level)) {
            return;
        }
        ServerPlayer owner = SummonRegistry.findOwner(SummonRegistry.ownerIdOf(livingAttacker), level);
        if (owner == null) {
            return;
        }
        double multiplier = multiplier(owner, element);
        if (multiplier != 1.0D) {
            event.setAmount((float) (event.getAmount() * multiplier));
        }
    }
}
