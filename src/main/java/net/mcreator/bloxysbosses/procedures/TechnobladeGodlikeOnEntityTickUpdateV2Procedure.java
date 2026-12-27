package net.mcreator.bloxysbosses.procedures;

import net.mcreator.bloxysbosses.BloxysBossesMod;
import net.mcreator.bloxysbosses.entity.TechnobladeGodlikeEntity;
import net.mcreator.bloxysbosses.network.BloxysBossesModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class TechnobladeGodlikeOnEntityTickUpdateV2Procedure {
   public static void execute(LevelAccessor world, double x, double y, double z, final Entity entity) {
      if (entity != null) {
         if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
            if (entity instanceof TechnobladeGodlikeEntity _datEntSetI) {
               _datEntSetI.getEntityData()
                  .set(
                     TechnobladeGodlikeEntity.DATA_fireballdelay,
                     (
                           entity instanceof TechnobladeGodlikeEntity _datEntI
                              ? (Integer)_datEntI.getEntityData().get(TechnobladeGodlikeEntity.DATA_fireballdelay)
                              : 0
                        )
                        + 1
                  );
            }

            if ((entity instanceof TechnobladeGodlikeEntity _datEntI ? (Integer)_datEntI.getEntityData().get(TechnobladeGodlikeEntity.DATA_fireballdelay) : 0)
               == 120) {
               entity.lookAt(
                  Anchor.EYES,
                  new Vec3(
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                     (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                  )
               );
               Entity _shootFrom = entity;
               Level projectileLevel = _shootFrom.level();
               if (!projectileLevel.isClientSide()) {
                  Projectile _entityToSpawn = (new Object() {
                     public Projectile getFireball(Level level, Entity shooter) {
                        AbstractHurtingProjectile entityToSpawn = new LargeFireball(EntityType.FIREBALL, level);
                        entityToSpawn.setOwner(shooter);
                        return entityToSpawn;
                     }
                  }).getFireball(projectileLevel, entity);
                  _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                  _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 3.0F, 0.0F);
                  projectileLevel.addFreshEntity(_entityToSpawn);
               }
            } else if ((
                  entity instanceof TechnobladeGodlikeEntity _datEntI ? (Integer)_datEntI.getEntityData().get(TechnobladeGodlikeEntity.DATA_fireballdelay) : 0
               )
               == 240) {
               if (entity instanceof TechnobladeGodlikeEntity _datEntSetI) {
                  _datEntSetI.getEntityData().set(TechnobladeGodlikeEntity.DATA_fireballdelay, 0);
               }

               (new Object() {
                     void timedLoop(int current, int total, int ticks) {
                        if ((entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null) instanceof Player) {
                           entity.lookAt(
                              Anchor.EYES,
                              new Vec3(
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getX(),
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getY(),
                                 (entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null).getZ()
                              )
                           );
                           Entity _shootFrom = entity;
                           Level projectileLevel = _shootFrom.level();
                           if (!projectileLevel.isClientSide()) {
                              Projectile _entityToSpawn = (new Object() {
                                 public Projectile getFireball(Level level, Entity shooter) {
                                    AbstractHurtingProjectile entityToSpawn = new WitherSkull(EntityType.WITHER_SKULL, level);
                                    entityToSpawn.setOwner(shooter);
                                    return entityToSpawn;
                                 }
                              }).getFireball(projectileLevel, entity);
                              _entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
                              _entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 3.0F, 0.0F);
                              projectileLevel.addFreshEntity(_entityToSpawn);
                           }
                        }

                        int tick2 = ticks;
                        BloxysBossesMod.queueServerWork(tick2, () -> {
                           if (total > current + 1) {
                              this.timedLoop(current + 1, total, tick2);
                           }
                        });
                     }
                  })
                  .timedLoop(0, 3, 10);
            }
         }

         if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 768.0F
            && (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) > 512.0F
            && BloxysBossesModVariables.WorldVariables.get(world).technosstate == 0.0) {
            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 2.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         } else if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 512.0F
            && (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) > 256.0F
            && BloxysBossesModVariables.WorldVariables.get(world).technosstate == 22.0) {
            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 3.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         } else if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 256.0F
            && (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) > 50.0F
            && BloxysBossesModVariables.WorldVariables.get(world).technosstate == 33.0) {
            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 4.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         } else if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1.0F) < 50.0F
            && BloxysBossesModVariables.WorldVariables.get(world).technosstate == 44.0) {
            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 5.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         }

         if (BloxysBossesModVariables.WorldVariables.get(world).technosstate == 2.0) {
            if (entity instanceof TechnobladeGodlikeEntity _datEntSetI) {
               _datEntSetI.getEntityData().set(TechnobladeGodlikeEntity.DATA_fireballdelay, 0);
            }

            if (entity instanceof LivingEntity _entity) {
               ItemStack _setstack = new ItemStack(Items.NETHERITE_AXE).copy();
               _setstack.setCount(1);
               _entity.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
               if (_entity instanceof Player _player) {
                  _player.getInventory().setChanged();
               }
            }

            Entity _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(38, new ItemStack(Items.NETHERITE_CHESTPLATE));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            }

            _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(37, new ItemStack(Items.NETHERITE_LEGGINGS));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
            }

            _entity = entity;
            if (_entity instanceof Player _player) {
               _player.getInventory().setItem(36, new ItemStack(Items.NETHERITE_BOOTS));
               _player.getInventory().setChanged();
            } else if (_entity instanceof LivingEntity _living) {
               _living.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
            }

            net.mcreator.bloxysbosses.compat.BMCompat.enchant(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY, Enchantments.SHARPNESS, 5);
            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "teleport @e[type=bloxys_bosses:technoblade_godlike] 48.5 69 48.50"
                  );
            }

            if (!world.isClientSide() && world.getServer() != null) {
               world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technoblade> The Axe of Peace..."), false);
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "team add TechnobladeGodlike"
                  );
            }

            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 22.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         } else if (BloxysBossesModVariables.WorldVariables.get(world).technosstate == 3.0) {
            if (entity instanceof LivingEntity _entity) {
               ItemStack _setstack = new ItemStack(Items.TRIDENT).copy();
               _setstack.setCount(1);
               _entity.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
               if (_entity instanceof Player _player) {
                  _player.getInventory().setChanged();
               }
            }

            net.mcreator.bloxysbosses.compat.BMCompat.enchant(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY, Enchantments.IMPALING, 5);
            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "team join TechnobladeGodlike @e[type=bloxys_bosses:technoblade_godlike]"
                  );
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "teleport @e[type=bloxys_bosses:technoblade_godlike] 48.5 69 48.50"
                  );
            }

            if (!world.isClientSide() && world.getServer() != null) {
               world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technoblade> You want to be a hero?"), false);
            }

            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 33.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
            BloxysBossesMod.queueServerWork(
               60,
               () -> {
                  if (!world.isClientSide() && world.getServer() != null) {
                     world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technoblade> THEN DIE LIKE ONE!"), false);
                  }

                  if (world instanceof ServerLevel _levelxxx) {
                     _levelxxx.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _levelxxx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _levelxxx.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "summon wither 46.5 80 48.50 {CustomName:'[{\"text\":\"SUBSCRIBE TO TECHNOBLADE\"}]',PersistenceRequired:1b}"
                        );
                  }

                  if (world instanceof ServerLevel _levelxx) {
                     _levelxx.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _levelxx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _levelxx.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "team join TechnobladeGodlike @e[type=minecraft:wither]"
                        );
                  }

                  if (world instanceof ServerLevel _levelx) {
                     _levelx.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _levelx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _levelx.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "team modify TechnobladeGodlike color red"
                        );
                  }
               }
            );
         } else if (BloxysBossesModVariables.WorldVariables.get(world).technosstate == 4.0) {
            if (entity instanceof LivingEntity _entity) {
               ItemStack _setstack = new ItemStack(Items.NETHERITE_SWORD).copy();
               _setstack.setCount(1);
               _entity.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
               if (_entity instanceof Player _player) {
                  _player.getInventory().setChanged();
               }
            }

            net.mcreator.bloxysbosses.compat.BMCompat.enchant(entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY, Enchantments.SHARPNESS, 5);
            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "teleport @e[type=bloxys_bosses:technoblade_godlike] 48.5 69 48.50"
                  );
            }

            if (world instanceof ServerLevel _level) {
               _level.getServer()
                  .getCommands()
                  .performPrefixedCommand(
                     new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _level.getServer(), null)
                        .withSuppressedOutput(),
                     "team modify TechnobladeGodlike color dark_red"
                  );
            }

            if (!world.isClientSide() && world.getServer() != null) {
               world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technoblade> BLOOD FOR THE BLOOD GOD!"), false);
            }

            BloxysBossesMod.queueServerWork(
               20,
               () -> {
                  if (world instanceof ServerLevel _serverworld) {
                     StructureTemplate template = _serverworld.getStructureManager()
                        .getOrCreate(Identifier.fromNamespaceAndPath("bloxys_bosses", "technobladescastleblood"));
                     if (template != null) {
                        template.placeInWorld(
                           _serverworld,
                           new BlockPos(0, 32, 0),
                           new BlockPos(0, 32, 0),
                           new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false),
                           _serverworld.getRandom(),
                           3
                        );
                     }
                  }

                  if (world instanceof ServerLevel _levelxx) {
                     _levelxx.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _levelxx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _levelxx.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "summon wither 50.5 80 48.50 {CustomName:'[{\"text\":\"BLOOD FOR THE BLOOD GOD\"}]',PersistenceRequired:1b}"
                        );
                  }

                  world.setBlock(new BlockPos(96, 95, 96), Blocks.AIR.defaultBlockState(), 3);
                  if (world instanceof ServerLevel _levelx) {
                     _levelx.getServer()
                        .getCommands()
                        .performPrefixedCommand(
                           new CommandSourceStack(
                                 CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _levelx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS, "", Component.literal(""), _levelx.getServer(), null
                              )
                              .withSuppressedOutput(),
                           "team join TechnobladeGodlike @e[type=minecraft:wither]"
                        );
                  }
               }
            );
            BloxysBossesModVariables.WorldVariables.get(world).technosstate = 44.0;
            BloxysBossesModVariables.WorldVariables.get(world).syncData(world);
         } else if (BloxysBossesModVariables.WorldVariables.get(world).technosstate == 5.0) {
            for (int index0 = 0; index0 < 6; index0++) {
               if (world instanceof ServerLevel _level) {
                  LightningBolt entityToSpawn = (LightningBolt)EntityType.LIGHTNING_BOLT.create(_level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                  net.mcreator.bloxysbosses.compat.BMCompat.moveTo(entityToSpawn, Vec3.atBottomCenterOf(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ())));
                  entityToSpawn.setVisualOnly(true);
                  _level.addFreshEntity(entityToSpawn);
               }
            }

            if (!entity.level().isClientSide()) {
               entity.discard();
            }

            BloxysBossesMod.queueServerWork(
               40,
               () -> {
                  if (!world.isClientSide() && world.getServer() != null) {
                     world.getServer()
                        .getPlayerList()
                        .broadcastSystemMessage(Component.literal("<Technoblade> Impressive, you've proven yourself worthy"), false);
                  }

                  BloxysBossesMod.queueServerWork(
                     40,
                     () -> {
                        if (!world.isClientSide() && world.getServer() != null) {
                           world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("<Technoblade> I may be down, but I'm not dead."), false);
                        }

                        BloxysBossesMod.queueServerWork(
                           40,
                           () -> {
                              if (!world.isClientSide() && world.getServer() != null) {
                                 world.getServer()
                                    .getPlayerList()
                                    .broadcastSystemMessage(Component.literal("<Technoblade> As promised, you shall have your reward."), false);
                              }

                              BloxysBossesMod.queueServerWork(
                                 60,
                                 () -> {
                                    if (!world.isClientSide() && world.getServer() != null) {
                                       world.getServer()
                                          .getPlayerList()
                                          .broadcastSystemMessage(
                                             Component.literal(
                                                "<Technoblade> The Orphan Obliterator. Wield it with honor and may it serve you well in your future battles."
                                             ),
                                             false
                                          );
                                    }

                                    if (world instanceof ServerLevel _levelx) {
                                       _levelx.getServer()
                                          .getCommands()
                                          .performPrefixedCommand(
                                             new CommandSourceStack(
                                                   CommandSource.NULL,
                                                   new Vec3(x, y, z),
                                                   Vec2.ZERO,
                                                   _levelx, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS,
                                                   "",
                                                   Component.literal(""),
                                                   _levelx.getServer(),
                                                   null
                                                )
                                                .withSuppressedOutput(),
                                             "summon item 48.50 69 48.50 {Glowing:1b,Item:{id:\"minecraft:netherite_sword\",count:1,components:{\"minecraft:custom_name\":'{\"text\":\"Orphan Obliterator\"}',\"minecraft:enchantments\":{levels:{\"minecraft:fire_aspect\":3,\"minecraft:looting\":4,\"minecraft:sharpness\":6,\"minecraft:sweeping_edge\":4,\"minecraft:mending\":1,\"minecraft:unbreaking\":4}}}}}"
                                          );
                                    }

                                    BloxysBossesMod.queueServerWork(
                                       40,
                                       () -> {
                                          if (!world.isClientSide() && world.getServer() != null) {
                                             world.getServer()
                                                .getPlayerList()
                                                .broadcastSystemMessage(Component.literal("<Technoblade> I've placed a Portal to take you back home."), false);
                                          }

                                          if (world instanceof ServerLevel _serverworld) {
                                             StructureTemplate template = _serverworld.getStructureManager()
                                                .getOrCreate(Identifier.fromNamespaceAndPath("bloxys_bosses", "heavenportalstructure"));
                                             if (template != null) {
                                                template.placeInWorld(
                                                   _serverworld,
                                                   new BlockPos(46, 74, 46),
                                                   new BlockPos(46, 74, 46),
                                                   new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false),
                                                   _serverworld.getRandom(),
                                                   3
                                                );
                                             }
                                          }
                                       }
                                    );
                                 }
                              );
                           }
                        );
                     }
                  );
               }
            );
         }
      }
   }
}
