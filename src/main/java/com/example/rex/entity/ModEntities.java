package com.example.rex.entity;

import com.example.rex.RexMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<RexEntity> REX = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(RexMod.MOD_ID, "rex"),
            EntityType.Builder.create(RexEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.8f)
                    .build()
    );

    public static final Item REX_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            Identifier.of(RexMod.MOD_ID, "rex_spawn_egg"),
            new SpawnEggItem(REX, 0xFFFFFF, 0xFFFFFF, new FabricItemSettings())
    );

    public static void register() {
        // Вызов статической инициализации
    }
}
