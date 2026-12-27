package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.entity.GrianEntity;
import net.minecraft.world.entity.Entity;

public class GrianDisplayCondition2Procedure {
   public static boolean execute(Entity entity) {
      return entity == null ? false : (entity instanceof GrianEntity _datEntI ? (Integer)_datEntI.getEntityData().get(GrianEntity.DATA_cobble) : 0) == 2;
   }
}
