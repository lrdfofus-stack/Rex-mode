package com.example.rex;

import com.example.rex.entity.ModEntities;
import com.example.rex.entity.RexEntity;
import com.example.rex.network.RexNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class RexMod implements ModInitializer {
    public static final String MOD_ID = "rex";

    @Override
    public void onInitialize() {
        ModEntities.register();
        FabricDefaultAttributeRegistry.register(ModEntities.REX, RexEntity.createAttributes());
        RexNetworking.registerServer();
    }
}
