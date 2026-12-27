package net.mcreator.bloxysbosses.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BloxysBossesModSounds {
   public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, "bloxys_bosses");
   public static final DeferredHolder<SoundEvent, SoundEvent> SHOCKWAVE = REGISTRY.register(
      "shockwave", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("bloxys_bosses", "shockwave"))
   );
}
