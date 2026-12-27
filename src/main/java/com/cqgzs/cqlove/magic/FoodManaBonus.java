package com.cqgzs.cqlove.magic;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import com.cazsius.solcarrot.tracking.FoodList;
import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.config.CqloveConfig;

/**
 * 生活调味料：胡萝卜版（solcarrot，外部前置 mod）联动：饮食多样性奖励蓝量上限。
 *
 * <p>solcarrot 原功能是每吃满 5 / 10 / 15 / 20 / 25 种不同食物（里程碑，服务端可配置）提升血量上限；
 * 这里在同样的里程碑上额外给玩家<b>永久蓝量上限 +2 点</b>（每达成一个里程碑 +2），
 * 加成的数值存在 {@link PlayerMagicData#foodManaBonus()} 里随存档保存，只增不减。</p>
 *
 * <p>事件优先级用 LOWEST，保证排在 solcarrot 自己的 {@code FoodTracker}（默认优先级）之后执行，
 * 这样读到的食物清单已经包含刚吃下的那种食物。</p>
 */
@EventBusSubscriber(modid = PlatformMods.MODID)
public final class FoodManaBonus {

    /** 外部前置 modid（见 neoforge.mods.toml 的 required 依赖） */
    public static final String SOLCARROT_MODID = "solcarrot";

    /** 每达成一个食物多样性里程碑，永久增加的蓝量上限点数 */
    private static final int MANA_PER_MILESTONE = 2;

    /** 提示文案的翻译键（zh_cn / en_us 均已在 cqlove 语言文件中补全） */
    private static final String BONUS_MESSAGE_KEY = "message.cqlove.food_mana_bonus";

    private FoodManaBonus() {
    }

    /** 玩家吃完食物：solcarrot 记录新食物后检查是否达成新里程碑 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (!CqloveConfig.magicEnabled() || !ModList.get().isLoaded(SOLCARROT_MODID)) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            update(player, true);
        }
    }

    /** 登录兜底：老存档里之前已经吃过的食物，进游戏时一次性补齐蓝量上限加成（静默，不刷提示） */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!CqloveConfig.magicEnabled() || !ModList.get().isLoaded(SOLCARROT_MODID)) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            update(player, false);
        }
    }

    /**
     * 按 solcarrot 当前已达成里程碑数校准永久蓝量加成。
     *
     * @param announce 本次新增加成时是否给玩家发 HUD 提示
     */
    private static void update(ServerPlayer player, boolean announce) {
        PlayerMagicData data = MagicData.get(player);
        int milestones = FoodList.get(player).getProgressInfo().milestonesAchieved();
        int gained = data.applyFoodManaBonus(milestones * MANA_PER_MILESTONE);
        if (gained <= 0) {
            return;
        }
        // 奖励直接回满对应蓝量，并同步给客户端让 HUD 立刻显示新的上限
        data.addMana(gained);
        MagicSync.sync(player);
        if (announce) {
            NoticeApi.send(player, Component.translatable(BONUS_MESSAGE_KEY, gained)
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
