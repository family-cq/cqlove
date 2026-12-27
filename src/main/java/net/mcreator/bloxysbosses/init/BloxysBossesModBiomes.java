package net.mcreator.bloxysbosses.init;

import com.cqgzs.cqlove.mixin.ChunkGeneratorBiomeAccessor;
import com.cqgzs.cqlove.mixin.MultiNoiseBiomeSourceAccessor;
import com.cqgzs.cqlove.mixin.NoiseBasedChunkGeneratorAccessor;
import com.cqgzs.cqlove.mixin.SurfaceRulesSequenceAccessor;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.Parameter;
import net.minecraft.world.level.biome.Climate.ParameterList;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@EventBusSubscriber(modid = "bloxys_bosses")
public class BloxysBossesModBiomes {
   @SubscribeEvent
   public static void onServerAboutToStart(ServerAboutToStartEvent event) {
      MinecraftServer server = event.getServer();
      Registry<LevelStem> levelStemTypeRegistry = server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM);
      Registry<Biome> biomeRegistry = server.registryAccess().lookupOrThrow(Registries.BIOME);
      Holder.Reference<Biome> monumentalPlains = biomeRegistry.getOrThrow(
         ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("bloxys_bosses", "monumental_plains"))
      );

      for (LevelStem levelStem : levelStemTypeRegistry.stream().toList()) {
         if (levelStem.type().is(BuiltinDimensionTypes.OVERWORLD)) {
            ChunkGenerator chunkGenerator = levelStem.generator();
            if (chunkGenerator.getBiomeSource() instanceof MultiNoiseBiomeSource noiseSource) {
               ParameterList<Holder<Biome>> parameterList = ((MultiNoiseBiomeSourceAccessor)noiseSource).cqlove$parameters();
               List<Pair<ParameterPoint, Holder<Biome>>> parameters = new ArrayList<>(parameterList.values());
               addParameterPoint(
                  parameters,
                  new Pair(
                     new ParameterPoint(
                        Parameter.span(0.0F, 0.625F),
                        Parameter.span(-1.0F, 1.0F),
                        Parameter.span(0.0F, 1.0F),
                        Parameter.span(-0.05F, 0.27F),
                        Parameter.point(0.0F),
                        Parameter.span(0.0F, 1.0F),
                        0L
                     ),
                     monumentalPlains
                  )
               );
               addParameterPoint(
                  parameters,
                  new Pair(
                     new ParameterPoint(
                        Parameter.span(0.0F, 0.625F),
                        Parameter.span(-1.0F, 1.0F),
                        Parameter.span(0.0F, 1.0F),
                        Parameter.span(-0.05F, 0.27F),
                        Parameter.point(1.0F),
                        Parameter.span(0.0F, 1.0F),
                        0L
                     ),
                     monumentalPlains
                  )
               );
               ((ChunkGeneratorBiomeAccessor)chunkGenerator)
                  .cqlove$setBiomeSource(MultiNoiseBiomeSource.createFromList(new ParameterList<>(parameters)));
               chunkGenerator.refreshFeaturesPerStep();
            }

            if (chunkGenerator instanceof NoiseBasedChunkGenerator noiseGenerator) {
               NoiseGeneratorSettings noiseGeneratorSettings = noiseGenerator.generatorSettings().value();
               if (noiseGeneratorSettings.surfaceRule() instanceof SurfaceRulesSequenceAccessor sequenceRuleSource) {
                  List<RuleSource> surfaceRules = new ArrayList<>(sequenceRuleSource.cqlove$getSequence());
                  addSurfaceRule(
                     surfaceRules,
                     1,
                     preliminarySurfaceRule(
                        ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("bloxys_bosses", "monumental_plains")),
                        Blocks.GRASS_BLOCK.defaultBlockState(),
                        Blocks.DIRT.defaultBlockState(),
                        Blocks.WATER.defaultBlockState()
                     )
                  );
                  NoiseGeneratorSettings moddedNoiseGeneratorSettings = new NoiseGeneratorSettings(
                     noiseGeneratorSettings.noiseSettings(),
                     noiseGeneratorSettings.defaultBlock(),
                     noiseGeneratorSettings.defaultFluid(),
                     noiseGeneratorSettings.noiseRouter(),
                     SurfaceRules.sequence(surfaceRules.toArray(RuleSource[]::new)),
                     noiseGeneratorSettings.spawnTarget(),
                     noiseGeneratorSettings.seaLevel(),
                     noiseGeneratorSettings.disableMobGeneration(),
                     noiseGeneratorSettings.aquifersEnabled(),
                     noiseGeneratorSettings.oreVeinsEnabled(),
                     noiseGeneratorSettings.useLegacyRandomSource()
                  );
                  ((NoiseBasedChunkGeneratorAccessor)noiseGenerator)
                     .cqlove$setSettings(new Holder.Direct<>(moddedNoiseGeneratorSettings, DataComponentMap.EMPTY));
               }
            }
         }
      }
   }

   private static RuleSource preliminarySurfaceRule(
      ResourceKey<Biome> biomeKey, BlockState groundBlock, BlockState undergroundBlock, BlockState underwaterBlock
   ) {
      return SurfaceRules.ifTrue(
         SurfaceRules.isBiome(new ResourceKey[]{biomeKey}),
         SurfaceRules.ifTrue(
            SurfaceRules.abovePreliminarySurface(),
            SurfaceRules.sequence(
               new RuleSource[]{
                  SurfaceRules.ifTrue(
                     SurfaceRules.stoneDepthCheck(0, false, 0, CaveSurface.FLOOR),
                     SurfaceRules.sequence(
                        new RuleSource[]{
                           SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), SurfaceRules.state(groundBlock)), SurfaceRules.state(underwaterBlock)
                        }
                     )
                  ),
                  SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 0, CaveSurface.FLOOR), SurfaceRules.state(undergroundBlock))
               }
            )
         )
      );
   }

   private static void addParameterPoint(List<Pair<ParameterPoint, Holder<Biome>>> parameters, Pair<ParameterPoint, Holder<Biome>> point) {
      if (!parameters.contains(point)) {
         parameters.add(point);
      }
   }

   private static void addSurfaceRule(List<RuleSource> surfaceRules, int index, RuleSource rule) {
      if (!surfaceRules.contains(rule)) {
         surfaceRules.add(Math.min(index, surfaceRules.size()), rule);
      }
   }
}
