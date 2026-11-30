package dev.c4chr79.rx7sakura;

import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class Rx7SakuraMod implements ModInitializer {
    public static final String MOD_ID = "rx7sakura";

    public static final EntityType<Rx7Entity> RX7 = Registry.register(
            Registries.ENTITY_TYPE,
            id("rx7"),
            FabricEntityTypeBuilder.create(SpawnGroup.MISC, Rx7Entity::new)
                    .dimensions(EntityDimensions.fixed(2.15f, 1.25f))
                    .trackRangeBlocks(10)
                    .trackedUpdateRate(1)
                    .build()
    );

    public static final Item RX7_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            id("rx7_spawn_egg"),
            new SpawnEggItem(RX7, 0xf4f1ed, 0xe7a6c1, new Item.Settings())
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(RX7_SPAWN_EGG));
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
}
