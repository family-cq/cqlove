package com.cqgzs.cqlove;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(PlatformMods.MODID)
public class PlatformMods {
    public static final String MODID = "cqlove";
    public static final Logger LOGGER = LogUtils.getLogger();



    public PlatformMods(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // 注册 Mod 配置框架（需求文档 二.1：联机功能/地图功能/魔法世界 三个开关）
        // 配置文件：.minecraft/config/cqlove-common.toml
        com.cqgzs.cqlove.config.CqloveConfig.register(modContainer);

        // 魔法世界：玩家数据附件（每个玩家单独一份，随存档保存）
        com.cqgzs.cqlove.magic.MagicData.ATTACHMENTS.register(modEventBus);
        // 魔法世界：召唤生物属性附件（每只召唤生物一份 10 项属性）
        com.cqgzs.cqlove.magic.SummonStats.ATTACHMENTS.register(modEventBus);
        // 魔法世界：魔法抗性属性（cqlove:magic_resistance）+ 所有活体实体类型补挂
        com.cqgzs.cqlove.magic.MagicResistance.register(modEventBus);
        // 魔法世界：暮色森林怪物规则附件（判断规则是否已应用）
        com.cqgzs.cqlove.magic.TwilightBossMagic.ATTACHMENTS.register(modEventBus);
        // 魔法世界：天境 Boss 规则附件（判断规则是否已应用）
        com.cqgzs.cqlove.magic.AetherBossMagic.ATTACHMENTS.register(modEventBus);
        // 魔法世界：Bloxy's Bosses 规则附件（判断规则是否已应用）
        com.cqgzs.cqlove.magic.BloxysBossMagic.ATTACHMENTS.register(modEventBus);
        // 魔法世界：四本书 + 专属创造模式 Tab（书和其他物品都放这里，不再占用原版"原材料"页）
        com.cqgzs.cqlove.item.MagicItems.register(modEventBus);
        com.cqgzs.cqlove.item.MagicTab.register(modEventBus);
        // 精灵生物：小精灵 / 地狱精灵 / 末地精灵（实体类型 + 属性）
        com.cqgzs.cqlove.entity.ElfEntities.register(modEventBus);
        // 精灵刷怪蛋：3 种 × 3 阶级 = 9 个
        com.cqgzs.cqlove.entity.ElfSpawnEggs.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");
        // 天境 Boss 规则自检：确认规则表里的实体注册名确实存在（避免规则静默失效）
        com.cqgzs.cqlove.magic.AetherBossMagic.verifyRegisteredTypes();
        // Bloxy's Bosses 规则自检：确认 12 个 Boss 注册名存在
        com.cqgzs.cqlove.magic.BloxysBossMagic.verifyRegisteredTypes();
    }


    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
        // 天境 Boss 规则实测（需 CQLOVE_DEBUG_AETHERBOSS=1）：构造实体实例确认属性真的挂上
        com.cqgzs.cqlove.magic.AetherBossMagic.debugMeasure(event.getServer().overworld());
        // Bloxy's Bosses 规则实测（需 CQLOVE_DEBUG_BLOXYSBOSS=1）
        com.cqgzs.cqlove.magic.BloxysBossMagic.debugMeasure(event.getServer().overworld());
        // 精灵 9 只护甲/魔抗实测（需 CQLOVE_DEBUG_ELF=1）
        com.cqgzs.cqlove.entity.ElfEntities.debugMeasure(event.getServer().overworld());
    }
}
