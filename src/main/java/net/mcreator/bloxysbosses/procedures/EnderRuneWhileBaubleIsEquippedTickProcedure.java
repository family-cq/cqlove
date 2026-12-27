package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.mcreator.bloxysbosses.entity.FitMCEntity;
import net.mcreator.bloxysbosses.init.BloxysBossesModItems;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = "bloxys_bosses")
public class EnderRuneWhileBaubleIsEquippedTickProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingIncomingDamageEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getSource(), event.getEntity(), event.getAmount());
      }
   }

   public static void execute(DamageSource damagesource, Entity entity, double amount) {
      execute(null, damagesource, entity, amount);
   }

   private static void execute(@Nullable Event event, DamageSource damagesource, Entity entity, double amount) {
      if (damagesource != null && entity != null) {
         if (damagesource.is(DamageTypes.MAGIC)) {
            if (entity instanceof LivingEntity lv
               && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.ENDER_RUNE.get())).orElse(false)
               && event instanceof LivingIncomingDamageEvent _hurt) {
               _hurt.setAmount((float)Math.floor(amount / 2.0));
            }
         } else if (damagesource.is(DamageTypes.INDIRECT_MAGIC)) {
            if (entity instanceof LivingEntity lv
               && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.ENDER_RUNE.get())).orElse(false)
               && event instanceof LivingIncomingDamageEvent _hurt) {
               _hurt.setAmount((float)Math.floor(amount / 2.0));
            }
         } else if (damagesource.is(DamageTypes.MOB_ATTACK)) {
            if (damagesource.getEntity().getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD)
               && entity instanceof LivingEntity lv
               && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.ZOMBIE_CROWN.get())).orElse(false)
               && event instanceof LivingIncomingDamageEvent _hurt) {
               _hurt.setAmount((float)Math.floor(amount / 2.0));
            }
         } else if (!damagesource.is(DamageTypes.EXPLOSION) && !damagesource.is(DamageTypes.PLAYER_EXPLOSION)) {
            if (!damagesource.is(DamageTypes.WITHER) && !damagesource.is(DamageTypes.WITHER_SKULL)) {
               if (damagesource.is(DamageTypes.FALL)) {
                  if (entity instanceof LivingEntity lv
                     && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.GRIANS_FEATHER.get())).orElse(false)
                     && event instanceof LivingIncomingDamageEvent _hurt) {
                     _hurt.setAmount((float)Math.floor(amount / 2.0));
                  }
               } else if (damagesource.is(DamageTypes.ON_FIRE)) {
                  if (entity instanceof LivingEntity lv
                     && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.PRESTONS_FIRE_ESSENCE.get())).orElse(false)
                     && event instanceof LivingIncomingDamageEvent _hurt) {
                     _hurt.setAmount(0.0F);
                  }
               } else if (damagesource.getEntity() instanceof FitMCEntity) {
                  entity.invulnerableTime = 0;
               } else if (damagesource.is(DamageTypes.FLY_INTO_WALL)) {
                  if (entity instanceof LivingEntity lv
                     && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.END_CRYSTAL_FRAGMENT.get())).orElse(false)
                     && event instanceof LivingIncomingDamageEvent _hurt) {
                     _hurt.setAmount(0.0F);
                  }
               } else if (damagesource.is(DamageTypes.LIGHTNING_BOLT)
                  && entity instanceof LivingEntity _entity
                  && _entity.isHolding((Item)BloxysBossesModItems.MJOLNIR.get())) {
                  if (event instanceof LivingIncomingDamageEvent _hurt) {
                     _hurt.setAmount(0.0F);
                  }

                  entity.clearFire();
               }
            } else if (entity instanceof LivingEntity lv
               && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.WITHERS_VEIN.get())).orElse(false)
               && event instanceof LivingIncomingDamageEvent _hurt) {
               _hurt.setAmount((float)Math.floor(amount / 2.0));
            }
         } else if (entity instanceof LivingEntity lv
            && CuriosApi.getCuriosInventory(lv).map(i -> i.isEquipped((Item)BloxysBossesModItems.CREEPER_RING.get())).orElse(false)
            && event instanceof LivingIncomingDamageEvent _hurt) {
            _hurt.setAmount((float)Math.floor(amount / 2.0));
         }
      }
   }
}
