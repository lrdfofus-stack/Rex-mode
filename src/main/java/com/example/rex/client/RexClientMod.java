package com.example.rex.client;

import com.example.rex.entity.ModEntities;
import com.example.rex.entity.RexEntity;
import com.example.rex.network.RexNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.Identifier;

public class RexClientMod implements ClientModInitializer {
    private static final Identifier REX_TEXTURE = Identifier.of("rex", "textures/entity/rex.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.REX, context ->
                new MobEntityRenderer<RexEntity, PlayerEntityModel<RexEntity>>(
                        context,
                        new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false),
                        0.5f
                ) {
                    @Override
                    public Identifier getTexture(RexEntity entity) {
                        return REX_TEXTURE;
                    }
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(RexNetworking.OpenScreenPayload.ID, (payload, context) -> {
            MinecraftClient client = context.client();
            int entityId = payload.entityId();
            client.execute(() -> client.setScreen(new RexInteractionScreen(entityId)));
        });
    }
}
