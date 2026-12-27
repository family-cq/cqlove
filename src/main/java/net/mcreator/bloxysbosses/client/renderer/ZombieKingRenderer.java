package net.mcreator.bloxysbosses.client.renderer;

import net.mcreator.bloxysbosses.compat.BMHierarchicalModel;

import net.mcreator.bloxysbosses.compat.BMBaseMobRenderer;

import net.mcreator.bloxysbosses.client.model.Modelkingzombie;
import net.mcreator.bloxysbosses.entity.ZombieKingEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

public class ZombieKingRenderer extends BMBaseMobRenderer<ZombieKingEntity, BMHierarchicalModel<ZombieKingEntity>> {
   public ZombieKingRenderer(Context context) {
      super(context, new BMHierarchicalModel<>(context.bakeLayer(Modelkingzombie.LAYER_LOCATION)), 0.5F);
   }

   public Identifier getEntityTexture(ZombieKingEntity entity) {
      return Identifier.parse("bloxys_bosses:textures/entities/kingzombie.png");
   }
}
