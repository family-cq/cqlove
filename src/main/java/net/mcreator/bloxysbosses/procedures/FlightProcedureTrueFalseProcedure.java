package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.network.BloxysBossesModVariables;
import net.minecraft.world.level.LevelAccessor;

public class FlightProcedureTrueFalseProcedure {
   public static boolean execute(LevelAccessor world) {
      return BloxysBossesModVariables.WorldVariables.get(world).technosstate == 2.0;
   }
}
