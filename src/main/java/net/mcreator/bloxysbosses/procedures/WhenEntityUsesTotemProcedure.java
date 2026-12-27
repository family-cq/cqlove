package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.PhilzaEntity;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = "bloxys_bosses")
public class WhenEntityUsesTotemProcedure {
   @SubscribeEvent
   public static void whenEntityUsesTotem(LivingUseTotemEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity());
      }
   }

   public static void execute(LevelAccessor world, Entity entity) {
      execute(null, world, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity instanceof PhilzaEntity) {
            if (entity instanceof LivingEntity _entity) {
               _entity.removeAllEffects();
            }

            BloxysBossesMod.queueServerWork(1, () -> {
               if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 6));
               }
            });
         }

         if (entity instanceof Player
            && entity instanceof LivingEntity lv
            && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.CHARM_OF_UNDYING.get())).orElse(false)) {
            BloxysBossesMod.queueServerWork(1, () -> {
               if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 450, 0));
               }

               if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 240, 1));
               }

               entity.invulnerableTime = 240;
               if (entity instanceof LivingEntity _entity) {
                  _entity.setHealth(entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1.0F);
               }
            });
         }
      }
   }
}
