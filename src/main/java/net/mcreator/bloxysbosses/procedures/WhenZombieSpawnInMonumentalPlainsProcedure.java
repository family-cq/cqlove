package net.mcreator.bloxysbosses.procedures;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = "bloxys_bosses")
public class WhenZombieSpawnInMonumentalPlainsProcedure {
   @SubscribeEvent
   public static void onEntitySpawned(EntityJoinLevelEvent event) {
      execute(event, event.getLevel(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      execute(null, world, x, y, z, entity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world.getBiome(BlockPos.containing(x, y, z)).is(Identifier.parse("bloxys_bosses:monumental_plains")) && entity instanceof Zombie) {
            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 99999, 0, true, true));
            }

            Entity _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(36, new ItemStack(Items.LEATHER_BOOTS));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
            }

            _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(37, new ItemStack(Items.LEATHER_LEGGINGS));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
            }

            _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(38, new ItemStack(Items.LEATHER_CHESTPLATE));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            }

            _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(39, new ItemStack(Items.IRON_HELMET));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            }

            if (entity instanceof LivingEntity _entityx) {
               ItemStack _setstack = new ItemStack(Items.STONE_SWORD).copy();
               _setstack.setCount(1);
               _entityx.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
               if (_entityx instanceof Player _player) {
                  _player.getInventory().setChanged();
               }
            }
         }
      }
   }
}
