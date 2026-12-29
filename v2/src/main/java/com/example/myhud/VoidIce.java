package com.example.myhud;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.equipment.ArmorMaterials;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VoidIce implements ModInitializer {
    private int ticks;

    @Override
    public void onInitialize() {
        Item[] voidSet = armorSet("void");
        Item[] iceSet = armorSet("ice");
        add("void_sword", s -> new VoidSword(s.sword(ToolMaterial.NETHERITE, 5.0f, -2.4f).fireproof()));
        add("void_axe", s -> new VoidAxe(s.axe(ToolMaterial.NETHERITE, 8.0f, -3.0f).fireproof()));

        add("ice_sword", s -> new IceSword(s.sword(ToolMaterial.NETHERITE, 5.0f, -2.4f).fireproof()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks % 20 != 0) return;
            for (var player : server.getPlayerManager().getPlayerList()) {
                boolean isVoid = wears(player, voidSet);
                if (!isVoid && !wears(player, iceSet)) continue;
                ServerWorld world = (ServerWorld) player.getEntityWorld();
                world.spawnParticles(isVoid ? ParticleTypes.PORTAL : ParticleTypes.SNOWFLAKE,
                        player.getX(), player.getY() + 1, player.getZ(), 40, 1.5, 0.8, 1.5, 0.02);
                for (var entity : world.getOtherEntities(player, player.getBoundingBox().expand(5))) {
                    if (entity instanceof HostileEntity enemy) {
                        enemy.damage(world, world.getDamageSources().playerAttack(player), 3.0f);
                        enemy.addStatusEffect(new StatusEffectInstance(
                                isVoid ? StatusEffects.LEVITATION : StatusEffects.SLOWNESS, 30, isVoid ? 0 : 4));
                    }
                }
            }
        });
    }

    private static boolean wears(PlayerEntity p, Item[] set) {
        return p.getEquippedStack(EquipmentSlot.HEAD).isOf(set[0])
                && p.getEquippedStack(EquipmentSlot.CHEST).isOf(set[1])
                && p.getEquippedStack(EquipmentSlot.LEGS).isOf(set[2])
                && p.getEquippedStack(EquipmentSlot.FEET).isOf(set[3]);
    }

    private Item[] armorSet(String id) {
        EquipmentType[] types = {EquipmentType.HELMET, EquipmentType.CHESTPLATE, EquipmentType.LEGGINGS, EquipmentType.BOOTS};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] names = {"helmet", "chestplate", "leggings", "boots"};
        Item[] result = new Item[4];
        for (int i = 0; i < 4; i++) {
            final int n = i;
            result[i] = add(id + "_" + names[i], s -> new Item(s.armor(ArmorMaterials.NETHERITE, types[n])
                    .component(DataComponentTypes.EQUIPPABLE, EquippableComponent.builder(slots[n])
                            .model(RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Identifier.of("myhud", id)))
                            .build())
                    .fireproof()));
        }
        return result;
    }

    private Item add(String name, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("myhud", name));
        Item item = Registry.register(Registries.ITEM, key, factory.apply(new Item.Settings().registryKey(key)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(item));
        return item;
    }

    public static class VoidSword extends Item {
        public VoidSword(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            if (world instanceof ServerWorld server) {
                Vec3d dir = user.getRotationVec(1.0f);
                Vec3d target = null;
                for (int d = 1; d <= 10; d++) {
                    Vec3d p = new Vec3d(user.getX(), user.getY(), user.getZ()).add(dir.multiply(d));
                    BlockPos pos = BlockPos.ofFloored(p);
                    if (!server.getBlockState(pos).isAir() || !server.getBlockState(pos.up()).isAir()) break;
                    target = p;
                }
                if (target != null) {
                    user.requestTeleport(target.x, target.y, target.z);
                    server.spawnParticles(ParticleTypes.PORTAL, target.x, target.y + 1, target.z, 80, 0.5, 1, 0.5, 0.5);
                    user.getItemCooldownManager().set(user.getStackInHand(hand), 60);
                }
            }
            return ActionResult.SUCCESS;
        }
    }

    public static class VoidAxe extends Item {
        public VoidAxe(Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            if (world instanceof ServerWorld server) {
                for (var entity : server.getOtherEntities(user, user.getBoundingBox().expand(8))) {
                    if (entity instanceof LivingEntity target) {
                        target.damage(server, server.getDamageSources().playerAttack(user), 6.0f);
                        // від'ємний напрямок: притягує моба до гравця
                        target.takeKnockback(1.2, target.getX() - user.getX(), target.getZ() - user.getZ());
                    }
                }
                server.spawnParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 1, user.getZ(), 300, 3, 1, 3, 0.5);
                user.getItemCooldownManager().set(user.getStackInHand(hand), 100);
            }
            return ActionResult.SUCCESS;
        }
    }

    public static class IceSword extends Item {
        public IceSword(Settings settings) {
            super(settings);
        }

        @Override
        public void postHit(net.minecraft.item.ItemStack stack, LivingEntity target, LivingEntity attacker) {
            super.postHit(stack, target, attacker);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 3));
            target.setFrozenTicks(300);
        }

        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            if (world instanceof ServerWorld server) {
                for (var entity : server.getOtherEntities(user, user.getBoundingBox().expand(6))) {
                    if (entity instanceof LivingEntity target) {
                        target.damage(server, server.getDamageSources().playerAttack(user), 5.0f);
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 9));
                        target.setFrozenTicks(300);
                        server.spawnParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1,
                                target.getZ(), 60, 0.4, 0.8, 0.4, 0.01);
                    }
                }
                user.getItemCooldownManager().set(user.getStackInHand(hand), 160);
            }
            return ActionResult.SUCCESS;
        }
    }
}
