package com.example.myhud;

import java.util.function.Function;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.equipment.ArmorMaterials;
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
import net.minecraft.world.World;

public class FireSet implements ModInitializer {
    private int ticks;

    @Override
    public void onInitialize() {
        Item helmet = add("fire_helmet", s -> new Item(s.armor(ArmorMaterials.NETHERITE, EquipmentType.HELMET).fireproof()));
        Item chest = add("fire_chestplate", s -> new Item(s.armor(ArmorMaterials.NETHERITE, EquipmentType.CHESTPLATE).fireproof()));
        Item legs = add("fire_leggings", s -> new Item(s.armor(ArmorMaterials.NETHERITE, EquipmentType.LEGGINGS).fireproof()));
        Item boots = add("fire_boots", s -> new Item(s.armor(ArmorMaterials.NETHERITE, EquipmentType.BOOTS).fireproof()));
        add("fire_sword", s -> new FireSword(s.sword(ToolMaterial.NETHERITE, 5.0f, -2.4f).fireproof()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks % 20 != 0) return;
            for (var player : server.getPlayerManager().getPlayerList()) {
                if (!player.getEquippedStack(EquipmentSlot.HEAD).isOf(helmet)
                        || !player.getEquippedStack(EquipmentSlot.CHEST).isOf(chest)
                        || !player.getEquippedStack(EquipmentSlot.LEGS).isOf(legs)
                        || !player.getEquippedStack(EquipmentSlot.FEET).isOf(boots)) continue;
                ServerWorld world = (ServerWorld) player.getEntityWorld();
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0));
                world.spawnParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.2, player.getZ(),
                        60, 2.0, 0.2, 2.0, 0.01);
                for (var entity : world.getOtherEntities(player, player.getBoundingBox().expand(5))) {
                    if (entity instanceof HostileEntity enemy) {
                        enemy.damage(world, world.getDamageSources().playerAttack(player), 4.0f);
                        enemy.setOnFireFor(3);
                    }
                }
            }
        });
    }

    private Item add(String name, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("myhud", name));
        Item item = Registry.register(Registries.ITEM, key, factory.apply(new Item.Settings().registryKey(key)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(item));
        return item;
    }

    public static class FireSword extends Item {
        public FireSword(Settings settings) {
            super(settings);
        }

        @Override
        public void postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            super.postHit(stack, target, attacker);
            target.setOnFireFor(8);
        }

        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient()) {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 160, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
                user.getItemCooldownManager().set(user.getStackInHand(hand), 400);
            }
            return ActionResult.SUCCESS;
        }
    }
}
