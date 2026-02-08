package net.novaspec.horrormodthing.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.novaspec.horrormodthing.HorrorModThing;

public class ModItems {
    public static final Item REDACTED = registerItem("redacted", new Item(new Item.Settings()));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(HorrorModThing.MOD_ID, name), item);
    }

    public static void registerModItems() {
        HorrorModThing.LOGGER.info("registering mod items for " + HorrorModThing.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.OPERATOR).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(REDACTED);
        });
    }
}
