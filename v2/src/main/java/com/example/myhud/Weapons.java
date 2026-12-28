package com.example.myhud;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class Weapons implements ModInitializer {
    @Override
    public void onInitialize() {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("myhud", "frost_axe"));
        Item axe = Registry.register(Registries.ITEM, key, new FrostAxe(new Item.Settings().registryKey(key)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(axe));

        RegistryKey<Item> bowKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("myhud", "ice_crossbow"));
        Item bow = Registry.register(Registries.ITEM, bowKey,
                new IceCrossbow(new Item.Settings().registryKey(bowKey).maxCount(1)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(bow));

        RegistryKey<Item> swordKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("myhud", "satan_sword"));
        Item sword = Registry.register(Registries.ITEM, swordKey, new SatanSword(new Item.Settings()
                .registryKey(swordKey).sword(net.minecraft.item.ToolMaterial.NETHERITE, 5.0f, -2.4f).fireproof()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(sword));
    }
}
