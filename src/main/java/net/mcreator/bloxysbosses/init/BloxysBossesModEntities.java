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
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = "bloxys_bosses")
public class BloxysBossesModEntities {
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "bloxys_bosses");
   public static final DeferredHolder<EntityType<?>, EntityType<BlazingEntityEntity>> BLAZING_ENTITY = register(
      "blazing_entity",
      Builder.<BlazingEntityEntity>of((type, world) -> new BlazingEntityEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.6F, 1.8F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TravelingEndermanEntity>> TRAVELING_ENDERMAN = register(
      "traveling_enderman",
      Builder.<TravelingEndermanEntity>of((type, world) -> new TravelingEndermanEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .sized(0.6F, 2.9F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ZombieKingEntity>> ZOMBIE_KING = register(
      "zombie_king",
      Builder.<ZombieKingEntity>of((type, world) -> new ZombieKingEntity(type, world), MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(1.1F, 4.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TechnobladeEntity>> TECHNOBLADE = register(
      "technoblade",
      Builder.<TechnobladeEntity>of((type, world) -> new TechnobladeEntity(type, world), MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DreamEntity>> DREAM = register(
      "dream",
      Builder.<DreamEntity>of((type, world) -> new DreamEntity(type, world), MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CreeperKingEntity>> CREEPER_KING = register(
      "creeper_king",
      Builder.<CreeperKingEntity>of((type, world) -> new CreeperKingEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.6F, 1.8F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GrianEntity>> GRIAN = register(
      "grian",
      Builder.<GrianEntity>of((type, world) -> new GrianEntity(type, world), MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PrestonPlayzEntity>> PRESTON_PLAYZ = register(
      "preston_playz",
      Builder.<PrestonPlayzEntity>of((type, world) -> new PrestonPlayzEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PhilzaEntity>> PHILZA = register(
      "philza",
      Builder.<PhilzaEntity>of((type, world) -> new PhilzaEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FitMCEntity>> FIT_MC = register(
      "fit_mc",
      Builder.<FitMCEntity>of((type, world) -> new FitMCEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(76)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ThorEntity>> THOR = register(
      "thor",
      Builder.<ThorEntity>of((type, world) -> new ThorEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TechnobladeGodlikeEntity>> TECHNOBLADE_GODLIKE = register(
      "technoblade_godlike",
      Builder.<TechnobladeGodlikeEntity>of((type, world) -> new TechnobladeGodlikeEntity(type, world), MobCategory.MONSTER)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(3)
         .fireImmune()
         .sized(0.7F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BlazingEntityRangedItemProjectileEntity>> BLAZING_ENTITY_RANGED_ITEM_PROJECTILE = register(
      "blazing_entity_ranged_item_projectile",
      Builder.<BlazingEntityRangedItemProjectileEntity>of((type, world) -> new BlazingEntityRangedItemProjectileEntity(type, world), MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MjolnirRangedProjectileEntity>> MJOLNIR_RANGED_PROJECTILE = register(
      "mjolnir_ranged_projectile",
      Builder.<MjolnirRangedProjectileEntity>of((type, world) -> new MjolnirRangedProjectileEntity(type, world), MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(true)
         .setTrackingRange(64)
         .setUpdateInterval(1)
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CobbleRangedEntity>> COBBLE_RANGED = register(
      "cobble_ranged",
      Builder.<CobbleRangedEntity>of((type, world) -> new CobbleRangedEntity(type, world), MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.5F)
   );

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, Builder<T> entityTypeBuilder) {
      return REGISTRY.register(
         registryname,
         () -> entityTypeBuilder.build(
            net.minecraft.resources.ResourceKey.create(
               net.minecraft.core.registries.Registries.ENTITY_TYPE,
               net.minecraft.resources.Identifier.fromNamespaceAndPath("bloxys_bosses", registryname)
            )
         )
      );
   }

   @SubscribeEvent
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      putAttributes(event, BLAZING_ENTITY.get(), BlazingEntityEntity.createAttributes());
      putAttributes(event, TRAVELING_ENDERMAN.get(), TravelingEndermanEntity.createAttributes());
      putAttributes(event, ZOMBIE_KING.get(), ZombieKingEntity.createAttributes());
      putAttributes(event, TECHNOBLADE.get(), TechnobladeEntity.createAttributes());
      putAttributes(event, DREAM.get(), DreamEntity.createAttributes());
      putAttributes(event, CREEPER_KING.get(), CreeperKingEntity.createAttributes());
      putAttributes(event, GRIAN.get(), GrianEntity.createAttributes());
      putAttributes(event, PRESTON_PLAYZ.get(), PrestonPlayzEntity.createAttributes());
      putAttributes(event, PHILZA.get(), PhilzaEntity.createAttributes());
      putAttributes(event, FIT_MC.get(), FitMCEntity.createAttributes());
      putAttributes(event, THOR.get(), ThorEntity.createAttributes());
      putAttributes(event, TECHNOBLADE_GODLIKE.get(), TechnobladeGodlikeEntity.createAttributes());
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void putAttributes(
      EntityAttributeCreationEvent event, EntityType<?> type, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder
   ) {
      if (!net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(type)) {
         event.put((EntityType)type, builder.build());
      }
   }
}
