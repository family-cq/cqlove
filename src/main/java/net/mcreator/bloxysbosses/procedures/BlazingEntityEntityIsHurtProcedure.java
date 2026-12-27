package net.mcreator.bloxysbosses.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class BlazingEntityEntityIsHurtProcedure {
   public static void execute(Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof Player && entity instanceof Mob _entity && sourceentity instanceof LivingEntity _ent) {
            _entity.setTarget(_ent);
         }
      }
   }
}
