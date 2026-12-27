package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class TechnobladeEntityIsHurtProcedure {
   public static void execute(DamageSource damagesource, Entity entity, Entity sourceentity) {
      if (damagesource != null && entity != null && sourceentity != null) {
         if (sourceentity instanceof Player && entity instanceof Mob _entity && sourceentity instanceof LivingEntity _ent) {
            _entity.setTarget(_ent);
         }

         if (damagesource.is(DamageTypes.ARROW) && entity instanceof LivingEntity _entity) {
            _entity.swing(InteractionHand.OFF_HAND, true);
         }
      }
   }
}
