package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ZombieKingEntityIsHurtProcedure {
   public static void execute(DamageSource damagesource, Entity entity, Entity sourceentity) {
      if (damagesource != null && entity != null && sourceentity != null) {
         if (sourceentity instanceof Player && entity instanceof Mob _entity && sourceentity instanceof LivingEntity _ent) {
            _entity.setTarget(_ent);
         }

         if (damagesource.is(DamageTypes.ARROW) && sourceentity instanceof Player) {
            entity.setDeltaMovement(
               new Vec3(
                  (sourceentity.getX() - entity.getX()) * 0.75, (sourceentity.getY() - entity.getY()) * 0.75, (sourceentity.getZ() - entity.getZ()) * 0.75
               )
            );
         }
      }
   }
}
