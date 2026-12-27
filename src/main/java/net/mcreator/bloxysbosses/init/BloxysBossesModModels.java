package net.mcreator.bloxysbosses.init;

import net.mcreator.bloxysbosses.client.model.Modelcobbleranged;
import net.mcreator.bloxysbosses.client.model.Modelcreeperkingv3;
import net.mcreator.bloxysbosses.client.model.Modelcrowncurios;
import net.mcreator.bloxysbosses.client.model.Modelkingzombie;
import net.mcreator.bloxysbosses.client.model.Modellcube;
import net.mcreator.bloxysbosses.client.model.Modelrcube;
import net.mcreator.bloxysbosses.client.model.Modelthezombiekingv2;
import net.mcreator.bloxysbosses.client.model.Modeltravelingendermanv2;
import net.mcreator.bloxysbosses.client.model.Modelzombiecrowncurio;
import net.mcreator.bloxysbosses.client.model.Modelzombiecrowncurios;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class BloxysBossesModModels {
   @SubscribeEvent
   public static void registerLayerDefinitions(RegisterLayerDefinitions event) {
      event.registerLayerDefinition(Modellcube.LAYER_LOCATION, Modellcube::createBodyLayer);
      event.registerLayerDefinition(Modelcreeperkingv3.LAYER_LOCATION, Modelcreeperkingv3::createBodyLayer);
      event.registerLayerDefinition(Modelcobbleranged.LAYER_LOCATION, Modelcobbleranged::createBodyLayer);
      event.registerLayerDefinition(Modelzombiecrowncurios.LAYER_LOCATION, Modelzombiecrowncurios::createBodyLayer);
      event.registerLayerDefinition(Modelthezombiekingv2.LAYER_LOCATION, Modelthezombiekingv2::createBodyLayer);
      event.registerLayerDefinition(Modeltravelingendermanv2.LAYER_LOCATION, Modeltravelingendermanv2::createBodyLayer);
      event.registerLayerDefinition(Modelrcube.LAYER_LOCATION, Modelrcube::createBodyLayer);
      event.registerLayerDefinition(Modelkingzombie.LAYER_LOCATION, Modelkingzombie::createBodyLayer);
      event.registerLayerDefinition(Modelcrowncurios.LAYER_LOCATION, Modelcrowncurios::createBodyLayer);
      event.registerLayerDefinition(Modelzombiecrowncurio.LAYER_LOCATION, Modelzombiecrowncurio::createBodyLayer);
   }
}
