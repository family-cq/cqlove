package com.cqgzs.cqlove.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cqgzs.cqlove.PlatformMods;
import com.cqgzs.cqlove.config.CqloveConfig;
import com.cqgzs.cqlove.magic.MagicElement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 精灵生物自然生成（按 9 条区域规则，每区域成组生成 1~4 只）。
 *
 * <p>成组数量（累积概率）：100% 至少 1 只、50% 至少 2 只、20% 至少 3 只、1% 为 4 只。
 * 每只生成时独立随机一种元素魔法（决定攻击元素与掉落种子系列）。</p>
 *
 * <p>区域以「维度 + 区块坐标(16×16) + 规则」为单位，生成后进入冷却，避免同一区域反复刷出；
 * 同时限制每个玩家附近精灵总数，防止刷爆。</p>
 */
@EventBusSubscriber(modid = PlatformMods.MODID)
public final class ElfSpawner {

    /** 生成检查间隔（tick）：2 秒 */
    private static final long CHECK_INTERVAL = 40L;
    /** 同一区域生成冷却（tick）：5 分钟 */
    private static final long REGION_COOLDOWN = 6000L;
    /** 冷却表清理阈值（tick）：超过 10 分钟的条目清掉 */
    private static final long CLEANUP_AGE = 12000L;
    /** 单个玩家附近精灵数量上限 */
    private static final int MAX_ELVES_NEAR_PLAYER = 48;
    /** 水平采样半径（格） */
    private static final int SAMPLE_RADIUS_MIN = 20;
    private static final int SAMPLE_RADIUS_MAX = 64;
    /** 每条规则每次检查的候选点尝试次数 */
    private static final int TRIES_PER_RULE = 6;

    private static final Map<RegionKey, Long> SPAWNED = new HashMap<>();

    private ElfSpawner() {
    }

    /** 生成区域类型 */
    private enum Region {
        /** 主世界：村庄 / 森林 / 高原地表 */
        OVERWORLD_VILLAGE_FOREST_HIGHLAND,
        /** 主世界：洞穴层 / 深板岩层 */
        OVERWORLD_CAVE_DEEPSLATE,
        /** 主世界：基岩层 / 岩浆层 */
        OVERWORLD_BEDROCK_LAVA,
        /** 下界：下界荒地 / 灵魂沙峡谷 */
        NETHER_WASTES_SOUL_VALLEY,
        /** 下界：下界要塞 */
        NETHER_FORTRESS,
        /** 下界：堡垒遗迹 */
        NETHER_BASTION,
        /** 末地：主岛核心 / 小型岛屿 / 末地内陆 */
        END_MAIN_ISLANDS,
        /** 末地：末地高地 */
        END_HIGHLANDS,
        /** 末地：末地城 / 末地船 */
        END_CITY_SHIP
    }

    private record SpawnRule(ElfKind kind, int tier, ResourceKey<Level> dimension, Region region) {
    }

    private static final List<SpawnRule> RULES = List.of(
            // 小精灵（主世界）
            new SpawnRule(ElfKind.FOREST, 0, Level.OVERWORLD, Region.OVERWORLD_VILLAGE_FOREST_HIGHLAND),
            new SpawnRule(ElfKind.FOREST, 1, Level.OVERWORLD, Region.OVERWORLD_CAVE_DEEPSLATE),
            new SpawnRule(ElfKind.FOREST, 2, Level.OVERWORLD, Region.OVERWORLD_BEDROCK_LAVA),
            // 地狱精灵（下界）
            new SpawnRule(ElfKind.HELL, 0, Level.NETHER, Region.NETHER_WASTES_SOUL_VALLEY),
            new SpawnRule(ElfKind.HELL, 1, Level.NETHER, Region.NETHER_FORTRESS),
            new SpawnRule(ElfKind.HELL, 2, Level.NETHER, Region.NETHER_BASTION),
            // 末地精灵（末地）
            new SpawnRule(ElfKind.END, 0, Level.END, Region.END_MAIN_ISLANDS),
            new SpawnRule(ElfKind.END, 1, Level.END, Region.END_HIGHLANDS),
            new SpawnRule(ElfKind.END, 2, Level.END, Region.END_CITY_SHIP));

    private record RegionKey(ResourceKey<Level> dimension, int chunkX, int chunkZ, int ruleIndex) {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!CqloveConfig.magicEnabled()) {
            return;
        }
        MinecraftServer server = event.getServer();
        long now = server.overworld().getGameTime();
        if (now % CHECK_INTERVAL != 0L) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel level = server.getLevel(player.level().dimension());
            if (level == null) { continue; }
            for (int i = 0; i < RULES.size(); i++) {
                SpawnRule rule = RULES.get(i);
                if (rule.dimension().equals(level.dimension())) {
                    trySpawn(player, level, rule, i, now);
                }
            }
        }
        // 定期清理过期冷却记录
        if (now % (CHECK_INTERVAL * 20L) == 0L) {
            SPAWNED.entrySet().removeIf(entry -> now - entry.getValue() > CLEANUP_AGE);
        }
    }

    private static void trySpawn(ServerPlayer player, ServerLevel level, SpawnRule rule, int ruleIndex, long now) {
        // 附近精灵太多则这一轮不再刷
        int nearby = level.getEntitiesOfClass(ElfEntity.class,
                player.getBoundingBox().inflate(96.0D, 64.0D, 96.0D)).size();
        if (nearby >= MAX_ELVES_NEAR_PLAYER) {
            return;
        }

        BlockPos center = player.blockPosition();
        // 结构类区域：先找玩家附近对应的结构；找不到直接跳过
        List<StructureStart> structures = null;
        if (isStructureRegion(rule.region())) {
            structures = findStructuresNear(level, center, rule.region());
            if (structures.isEmpty()) {
                return;
            }
        }

        for (int attempt = 0; attempt < TRIES_PER_RULE; attempt++) {
            int x;
            int z;
            if (structures != null) {
                StructureStart start = structures.get(level.getRandom().nextInt(structures.size()));
                var box = start.getBoundingBox();
                x = Mth.randomBetweenInclusive(level.getRandom(), box.minX(), box.maxX());
                z = Mth.randomBetweenInclusive(level.getRandom(), box.minZ(), box.maxZ());
            } else {
                double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
                double dist = Mth.nextDouble(level.getRandom(), SAMPLE_RADIUS_MIN, SAMPLE_RADIUS_MAX);
                x = (int) Math.floor(center.getX() + Math.cos(angle) * dist);
                z = (int) Math.floor(center.getZ() + Math.sin(angle) * dist);
            }

            BlockPos pos = findStandablePos(level, x, z, rule.region(), structures != null);
            if (pos == null || !matchesRegion(level, pos, rule.region())) {
                continue;
            }
            ChunkPos chunk = ChunkPos.containing(pos);
            RegionKey key = new RegionKey(level.dimension(), chunk.x(), chunk.z(), ruleIndex);
            Long last = SPAWNED.get(key);
            if (last != null && now - last < REGION_COOLDOWN) {
                continue;
            }
            SPAWNED.put(key, now);

            int count = rollGroupSize(level);
            int spawned = 0;
            for (int i = 0; i < count; i++) {
                BlockPos spot = i == 0 ? pos : nearbyStandable(level, pos, 3);
                if (spot == null) {
                    continue;
                }
                if (spawnOne(level, spot, rule.kind(), rule.tier())) {
                    spawned++;
                }
            }
            if (spawned > 0) {
                PlatformMods.LOGGER.debug("[cqlove][elf] 生成 {}（tier {}，{} 只）于 {} {}",
                        rule.kind().cnName(), rule.tier(), spawned, pos.getX(), pos.getZ());
            }
            break;
        }
    }

    /** 100% 1 只 / 50% 2 只 / 20% 3 只 / 1% 4 只 */
    private static int rollGroupSize(ServerLevel level) {
        float r = level.getRandom().nextFloat();
        if (r < 0.01F) {
            return 4;
        }
        if (r < 0.20F) {
            return 3;
        }
        if (r < 0.50F) {
            return 2;
        }
        return 1;
    }

    private static boolean spawnOne(ServerLevel level, BlockPos pos, ElfKind kind, int tier) {
        var type = ElfEntities.typeOf(kind);
        ElfEntity elf = type.create(level, EntitySpawnReason.NATURAL);
        if (elf == null) {
            return false;
        }
        elf.setTier(tier);
        MagicElement[] elements = MagicElement.values();
        elf.setElement(elements[level.getRandom().nextInt(elements.length)]);
        elf.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        elf.setYRot(Mth.wrapDegrees(level.getRandom().nextFloat() * 360.0F));
        elf.setYHeadRot(elf.getYRot());
        elf.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
        level.addFreshEntity(elf);
        return true;
    }

    // ------------------------------------------------------------------
    // 区域判定
    // ------------------------------------------------------------------

    private static boolean isStructureRegion(Region region) {
        return region == Region.NETHER_FORTRESS || region == Region.NETHER_BASTION
                || region == Region.END_CITY_SHIP || region == Region.OVERWORLD_VILLAGE_FOREST_HIGHLAND;
    }

    private static String structurePath(Region region) {
        return switch (region) {
            case NETHER_FORTRESS -> "fortress";
            case NETHER_BASTION -> "bastion_remnant";
            case END_CITY_SHIP -> "end_city";
            default -> "";
        };
    }

    /** 找玩家附近满足结构 id 的结构起始点（只扫已加载区块，避免强制生成区块） */
    private static List<StructureStart> findStructuresNear(ServerLevel level, BlockPos center, Region region) {
        StructureManager manager = level.structureManager();
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        ChunkPos centerChunk = ChunkPos.containing(center);
        int radius = 6; // ±6 区块 = ±96 格
        List<StructureStart> result = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = centerChunk.x() + dx;
                int cz = centerChunk.z() + dz;
                if (!level.getChunkSource().hasChunk(cx, cz)) {
                    continue;
                }
                for (StructureStart start : manager.startsForStructure(new ChunkPos(cx, cz),
                        s -> matchesStructureId(structures.getKey(s), region))) {
                    if (start.isValid()) {
                        result.add(start);
                    }
                }
            }
        }
        return result;
    }

    private static boolean matchesStructureId(Identifier id, Region region) {
        if (id == null) {
            return false;
        }
        String path = id.getPath();
        return switch (region) {
            case OVERWORLD_VILLAGE_FOREST_HIGHLAND -> path.startsWith("village_");
            case NETHER_FORTRESS -> path.equals("fortress");
            case NETHER_BASTION -> path.equals("bastion_remnant");
            case END_CITY_SHIP -> path.equals("end_city");
            default -> false;
        };
    }

    private static String biomePath(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().map(key -> key.identifier().getPath()).orElse("");
    }

    private static boolean matchesRegion(ServerLevel level, BlockPos pos, Region region) {
        return switch (region) {
            case OVERWORLD_VILLAGE_FOREST_HIGHLAND -> {
                Holder<Biome> biome = level.getBiome(pos);
                boolean village = hasVillageNear(level, pos);
                boolean forest = biome.is(net.minecraft.tags.BiomeTags.IS_FOREST);
                boolean highland = biome.is(net.minecraft.tags.BiomeTags.IS_MOUNTAIN)
                        || biome.is(net.minecraft.tags.BiomeTags.IS_HILL);
                yield pos.getY() >= 55 && level.canSeeSky(pos) && (village || forest || highland);
            }
            case OVERWORLD_CAVE_DEEPSLATE -> pos.getY() >= -48 && pos.getY() <= 48 && !level.canSeeSky(pos);
            case OVERWORLD_BEDROCK_LAVA -> pos.getY() <= -48 && !level.canSeeSky(pos);
            case NETHER_WASTES_SOUL_VALLEY -> {
                String path = biomePath(level, pos);
                yield path.equals("nether_wastes") || path.equals("soul_sand_valley");
            }
            case NETHER_FORTRESS -> nearStructure(level, pos, region);
            case NETHER_BASTION -> nearStructure(level, pos, region);
            case END_MAIN_ISLANDS -> {
                String path = biomePath(level, pos);
                yield path.equals("small_end_islands") || path.equals("end_midlands")
                        || (path.equals("the_end") && Math.abs(pos.getX()) <= 256 && Math.abs(pos.getZ()) <= 256);
            }
            case END_HIGHLANDS -> biomePath(level, pos).equals("end_highlands");
            case END_CITY_SHIP -> nearStructure(level, pos, region);
        };
    }

    /** 村庄判定：附近 1 区块内有村庄结构即可（森林/高原已由群系标签单独判定） */
    private static boolean hasVillageNear(ServerLevel level, BlockPos pos) {
        StructureManager manager = level.structureManager();
        ChunkPos center = ChunkPos.containing(pos);
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = center.x() + dx;
                int cz = center.z() + dz;
                if (!level.getChunkSource().hasChunk(cx, cz)) {
                    continue;
                }
                for (StructureStart start : manager.startsForStructure(new ChunkPos(cx, cz),
                        s -> {
                            Identifier id = structures.getKey(s);
                            return id != null && id.getPath().startsWith("village_");
                        })) {
                    if (start.isValid() && start.getBoundingBox().isInside(pos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean nearStructure(ServerLevel level, BlockPos pos, Region region) {
        StructureManager manager = level.structureManager();
        var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        ChunkPos center = ChunkPos.containing(pos);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = center.x() + dx;
                int cz = center.z() + dz;
                if (!level.getChunkSource().hasChunk(cx, cz)) {
                    continue;
                }
                for (StructureStart start : manager.startsForStructure(new ChunkPos(cx, cz),
                        s -> matchesStructureId(structures.getKey(s), region))) {
                    if (start.isValid() && start.getBoundingBox().isInside(pos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // 站立点查找
    // ------------------------------------------------------------------

    private static BlockPos findStandablePos(ServerLevel level, int x, int z, Region region, boolean inStructure) {
        if (region == Region.OVERWORLD_VILLAGE_FOREST_HIGHLAND) {
            // 地表：高度图取表面，检查上方两格为空气
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
                return null;
            }
            BlockPos pos = new BlockPos(x, y, z);
            if (isFree(level, pos)) {
                return pos;
            }
            return null;
        }
        int minY;
        int maxY;
        switch (region) {
            case OVERWORLD_CAVE_DEEPSLATE -> { minY = -48; maxY = 48; }
            case OVERWORLD_BEDROCK_LAVA -> { minY = level.getMinY() + 2; maxY = -48; }
            case NETHER_WASTES_SOUL_VALLEY -> { minY = 32; maxY = 118; }
            case NETHER_FORTRESS, NETHER_BASTION, END_CITY_SHIP -> {
                minY = level.getMinY() + 2;
                maxY = level.getMaxY() - 3;
            }
            default -> { minY = 40; maxY = 130; }
        }
        return scanStandable(level, x, z, minY, maxY, region != Region.OVERWORLD_VILLAGE_FOREST_HIGHLAND);
    }

    private static BlockPos scanStandable(ServerLevel level, int x, int z, int minY, int maxY, boolean requireSolidRoof) {
        minY = Math.max(level.getMinY() + 1, minY);
        maxY = Math.min(level.getMaxY() - 2, maxY);
        for (int y = maxY; y >= minY; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (belowState.getCollisionShape(level, below).isEmpty() || !belowState.getFluidState().isEmpty()) {
                continue;
            }
            if (isFree(level, pos) && (!requireSolidRoof || !level.canSeeSky(pos))) {
                return pos;
            }
        }
        return null;
    }

    private static BlockPos nearbyStandable(ServerLevel level, BlockPos origin, int radius) {
        for (int i = 0; i < 8; i++) {
            int x = origin.getX() + Mth.randomBetweenInclusive(level.getRandom(), -radius, radius);
            int z = origin.getZ() + Mth.randomBetweenInclusive(level.getRandom(), -radius, radius);
            int y = origin.getY() + Mth.randomBetweenInclusive(level.getRandom(), -1, 1);
            BlockPos pos = new BlockPos(x, y, z);
            if (isFree(level, pos)
                    && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) {
                return pos;
            }
        }
        return null;
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        if (pos.getY() <= level.getMinY() || pos.getY() >= level.getMaxY() - 1) {
            return false;
        }
        BlockState at = level.getBlockState(pos);
        BlockState above = level.getBlockState(pos.above());
        return at.isAir() && at.getFluidState().isEmpty()
                && above.isAir() && above.getFluidState().isEmpty();
    }
}
