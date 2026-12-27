package net.mcreator.bloxysbosses.block;

import java.util.Optional;
import net.mcreator.bloxysbosses.world.teleporter.BloodGodsRealmPortalShape;
import net.mcreator.bloxysbosses.world.teleporter.BloodGodsRealmTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class BloodGodsRealmPortalBlock extends NetherPortalBlock {
   public BloodGodsRealmPortalBlock() {
      super(
         Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", "blood_gods_realm_portal"))).noCollision().randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 0).noLootTable()
      );
   }

   public void randomTick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
   }

   public static void portalSpawn(Level world, BlockPos pos) {
      Optional<BloodGodsRealmPortalShape> optional = BloodGodsRealmPortalShape.findEmptyPortalShape(world, pos, Axis.X);
      if (optional.isPresent()) {
         optional.get().createPortalBlocks();
      }
   }

   protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
      Axis direction$axis = direction.getAxis();
      Axis direction$axis1 = (Axis)state.getValue(AXIS);
      boolean flag = direction$axis1 != direction$axis && direction$axis.isHorizontal();
      return !flag && !neighborState.is(this) && !new BloodGodsRealmPortalShape((LevelAccessor)level, pos, direction$axis1).isComplete()
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      for (int i = 0; i < 4; i++) {
         double px = pos.getX() + random.nextFloat();
         double py = pos.getY() + random.nextFloat();
         double pz = pos.getZ() + random.nextFloat();
         double vx = (random.nextFloat() - 0.5) / 2.0;
         double vy = (random.nextFloat() - 0.5) / 2.0;
         double vz = (random.nextFloat() - 0.5) / 2.0;
         int j = random.nextInt(4) - 1;
         if (world.getBlockState(pos.west()).getBlock() != this && world.getBlockState(pos.east()).getBlock() != this) {
            px = pos.getX() + 0.5 + 0.25 * j;
            vx = random.nextFloat() * 2.0F * j;
         } else {
            pz = pos.getZ() + 0.5 + 0.25 * j;
            vz = random.nextFloat() * 2.0F * j;
         }

         world.addParticle(ParticleTypes.PORTAL, px, py, pz, vx, vy, vz);
      }
   }

   public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier applier, boolean flag) {
      if (!entity.level().isClientSide()) {
         if (entity.isOnPortalCooldown()) {
            entity.setPortalCooldown();
         } else if (entity.level().dimension() != ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm"))) {
            entity.setPortalCooldown();
            this.teleportToDimension(entity, pos, ResourceKey.create(Registries.DIMENSION, Identifier.parse("bloxys_bosses:blood_gods_realm")));
         } else {
            entity.setPortalCooldown();
            this.teleportToDimension(entity, pos, Level.OVERWORLD);
         }
      }
   }

   private void teleportToDimension(Entity entity, BlockPos pos, ResourceKey<Level> destinationType) {
      ServerLevel destination = entity.level().getServer().getLevel(destinationType);
      if (destination != null) {
         BloodGodsRealmTeleporter teleporter = new BloodGodsRealmTeleporter(destination, pos);
         entity.teleport(teleporter.getTeleportTransition(entity));
      }
   }
}
