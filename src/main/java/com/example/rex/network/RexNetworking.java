package com.example.rex.network;

import com.example.rex.RexMod;
import com.example.rex.entity.RexEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class RexNetworking {
    public record OpenScreenPayload(int entityId) implements CustomPayload {
        public static final Id<OpenScreenPayload> ID = new Id<>(Identifier.of(RexMod.MOD_ID, "open_screen"));
        public static final PacketCodec<RegistryByteBuf, OpenScreenPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.VAR_INT, OpenScreenPayload::entityId, OpenScreenPayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ActionPayload(int entityId, int actionOrdinal) implements CustomPayload {
        public static final Id<ActionPayload> ID = new Id<>(Identifier.of(RexMod.MOD_ID, "rex_action"));
        public static final PacketCodec<RegistryByteBuf, ActionPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.VAR_INT, ActionPayload::entityId,
                        PacketCodecs.VAR_INT, ActionPayload::actionOrdinal,
                        ActionPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void registerServer() {
        PayloadTypeRegistry.playS2C().register(OpenScreenPayload.ID, OpenScreenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActionPayload.ID, ActionPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                Entity entity = player.getWorld().getEntityById(payload.entityId());
                if (entity instanceof RexEntity rex) {
                    RexEntity.ActionType[] values = RexEntity.ActionType.values();
                    if (payload.actionOrdinal() >= 0 && payload.actionOrdinal() < values.length) {
                        rex.handleAction(player, values[payload.actionOrdinal()]);
                    }
                }
            });
        });
    }

    public static void sendOpenScreen(ServerPlayerEntity player, int entityId) {
        ServerPlayNetworking.send(player, new OpenScreenPayload(entityId));
    }
}
