package com.example.rex.client;

import com.example.rex.entity.RexEntity;
import com.example.rex.network.RexNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class RexInteractionScreen extends Screen {
    private final int entityId;

    public RexInteractionScreen(int entityId) {
        super(Text.translatable("screen.rex.title"));
        this.entityId = entityId;
    }

    @Override
    protected void init() {
        int buttonWidth = 160;
        int buttonHeight = 20;
        int centerX = this.width / 2 - buttonWidth / 2;
        int startY = this.height / 2 - 36;

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("button.rex.talk"), button -> {
            sendAction(RexEntity.ActionType.TALK);
            this.close();
        }).dimensions(centerX, startY, buttonWidth, buttonHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("button.rex.follow"), button -> {
            sendAction(RexEntity.ActionType.FOLLOW);
            this.close();
        }).dimensions(centerX, startY + 26, buttonWidth, buttonHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("button.rex.wait"), button -> {
            sendAction(RexEntity.ActionType.WAIT);
            this.close();
        }).dimensions(centerX, startY + 52, buttonWidth, buttonHeight).build());
    }

    private void sendAction(RexEntity.ActionType action) {
        ClientPlayNetworking.send(new RexNetworking.ActionPayload(this.entityId, action.ordinal()));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
