package net.mcreator.bloxysbosses.init;

import net.mcreator.bloxysbosses.entity.BlazingEntityEntity;
import net.mcreator.bloxysbosses.entity.BlazingEntityRangedItemProjectileEntity;
import net.mcreator.bloxysbosses.entity.CobbleRangedEntity;
import net.mcreator.bloxysbosses.entity.CreeperKingEntity;
import net.mcreator.bloxysbosses.entity.DreamEntity;
import net.mcreator.bloxysbosses.entity.FitMCEntity;
import net.mcreator.bloxysbosses.entity.GrianEntity;
import net.mcreator.bloxysbosses.entity.MjolnirRangedProjectileEntity;
import net.mcreator.bloxysbosses.entity.PhilzaEntity;
import net.mcreator.bloxysbosses.entity.PrestonPlayzEntity;
import net.mcreator.bloxysbosses.entity.TechnobladeEntity;
import net.mcreator.bloxysbosses.entity.TechnobladeGodlikeEntity;
import net.mcreator.bloxysbosses.entity.ThorEntity;
import net.mcreator.bloxysbosses.entity.TravelingEndermanEntity;
import net.mcreator.bloxysbosses.entity.ZombieKingEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.SpawnPlacementRegisterEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(bus = Bus.MOD)
public class BloxysBossesModEntities {
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "bloxys_bosses");
   public static final DeferredHolder<EntityType<?>, EntityType<BlazingEntityEntity>> BLAZING_ENTITY = register(
      "blazing_entity",
      Builder.of(BlazingEntityEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.6F, 1.8F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TravelingEndermanEntity>> TRAVELING_ENDERMAN = register(
      "traveling_enderman",
      Builder.of(TravelingEndermanEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .sized(0.6F, 2.9F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ZombieKingEntity>> ZOMBIE_KING = register(
      "zombie_king",
      Builder.of(ZombieKingEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(1.1F, 4.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TechnobladeEntity>> TECHNOBLADE = register(
      "technoblade",
      Builder.of(TechnobladeEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DreamEntity>> DREAM = register(
      "dream",
      Builder.of(DreamEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CreeperKingEntity>> CREEPER_KING = register(
      "creeper_king",
      Builder.of(CreeperKingEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.6F, 1.8F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GrianEntity>> GRIAN = register(
      "grian",
      Builder.of(GrianEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PrestonPlayzEntity>> PRESTON_PLAYZ = register(
      "preston_playz",
      Builder.of(PrestonPlayzEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhilzaEntity>> PHILZA = register(
      "philza",
      Builder.of(PhilzaEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FitMCEntity>> FIT_MC = register(
      "fit_mc",
      Builder.of(FitMCEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(76)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ThorEntity>> THOR = register(
      "thor",
      Builder.of(ThorEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TechnobladeGodlikeEntity>> TECHNOBLADE_GODLIKE = register(
      "technoblade_godlike",
      Builder.of(TechnobladeGodlikeEntity::new, MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BlazingEntityRangedItemProjectileEntity>> BLAZING_ENTITY_RANGED_ITEM_PROJECTILE = register(
      "blazing_entity_ranged_item_projectile",
      Builder.of(BlazingEntityRangedItemProjectileEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MjolnirRangedProjectileEntity>> MJOLNIR_RANGED_PROJECTILE = register(
      "mjolnir_ranged_projectile",
      Builder.of(MjolnirRangedProjectileEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CobbleRangedEntity>> COBBLE_RANGED = register(
      "cobble_ranged",
      Builder.of(CobbleRangedEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F)
   );

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, Builder<T> entityTypeBuilder) {
      return REGISTRY.register(registryname, () -> entityTypeBuilder.build(registryname));
   }

   @SubscribeEvent
   public static void init(SpawnPlacementRegisterEvent event) {
      BlazingEntityEntity.init(event);
      TravelingEndermanEntity.init(event);
      ZombieKingEntity.init(event);
      TechnobladeEntity.init(event);
      DreamEntity.init(event);
      CreeperKingEntity.init(event);
      GrianEntity.init(event);
      PrestonPlayzEntity.init(event);
      PhilzaEntity.init(event);
      FitMCEntity.init(event);
      ThorEntity.init(event);
      TechnobladeGodlikeEntity.init(event);
   }

   @SubscribeEvent
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      event.put((EntityType)BLAZING_ENTITY.get(), BlazingEntityEntity.createAttributes().build());
      event.put((EntityType)TRAVELING_ENDERMAN.get(), TravelingEndermanEntity.createAttributes().build());
      event.put((EntityType)ZOMBIE_KING.get(), ZombieKingEntity.createAttributes().build());
      event.put((EntityType)TECHNOBLADE.get(), TechnobladeEntity.createAttributes().build());
      event.put((EntityType)DREAM.get(), DreamEntity.createAttributes().build());
      event.put((EntityType)CREEPER_KING.get(), CreeperKingEntity.createAttributes().build());
      event.put((EntityType)GRIAN.get(), GrianEntity.createAttributes().build());
      event.put((EntityType)PRESTON_PLAYZ.get(), PrestonPlayzEntity.createAttributes().build());
      event.put((EntityType)PHILZA.get(), PhilzaEntity.createAttributes().build());
      event.put((EntityType)FIT_MC.get(), FitMCEntity.createAttributes().build());
      event.put((EntityType)THOR.get(), ThorEntity.createAttributes().build());
      event.put((EntityType)TECHNOBLADE_GODLIKE.get(), TechnobladeGodlikeEntity.createAttributes().build());
   }
}
