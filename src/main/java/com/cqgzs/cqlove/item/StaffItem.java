package com.cqgzs.cqlove.item;


import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 七把法杖共用的物品类：木 / 石 / 铜 / 铁 / 金 / 钻石 / 下界合金。
 *
 * <p>属性分两部分：</p>
 * <ul>
 *   <li><b>攻击伤害 / 攻击速度 / 耐久</b>：走原版数据组件
 *       （{@code Item.Properties.attributes} + {@code durability}），原版近战直接生效；</li>
 *   <li><b>魔力值</b>：本模组特有属性，手持时由 {@link #magicPowerOf(Player)} 读出，
 *       叠加进 {@code PlayerMagicData.magicPower()}（魔法技能伤害用）。</li>
 * </ul>
 */
public class StaffItem extends Item {

    /** 攻击速度统一 1.6（原版剑同款） */
    private static final float ATTACK_SPEED = 1.6F;

    private final int magicPower;

    public StaffItem(Properties properties, int magicPower) {
        super(properties);
        this.magicPower = magicPower;
    }

    /** 按属性构造：攻击伤害/攻速走数据组件，耐久走 Properties */
    public static Properties properties(int attackDamage, int durability) {
        return new Item.Properties()
                .durability(durability)
                // 攻击伤害：BASE_ATTACK_DAMAGE_ID 让原版攻击力显示正确（基础 1 + 加成）
                .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                        attackDamage - 1.0D, AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                                        ATTACK_SPEED - 4.0D, AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    public int magicPower() {
        return magicPower;
    }

    /** 读取玩家手持法杖的魔力值（主手优先，副手也算；两把都拿取主手） */
    public static int magicPowerOf(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof StaffItem staff) {
            return staff.magicPower;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof StaffItem staff) {
            return staff.magicPower;
        }
        return 0;
    }

    /** 是否有手持法杖（供伤害计算判断） */
    public static boolean holding(Player player) {
        return player.getMainHandItem().getItem() instanceof StaffItem
                || player.getOffhandItem().getItem() instanceof StaffItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal("魔力值 +" + magicPower).withStyle(ChatFormatting.AQUA));
        tooltip.accept(Component.literal("攻击速度 " + ATTACK_SPEED).withStyle(ChatFormatting.GRAY));
    }
}
