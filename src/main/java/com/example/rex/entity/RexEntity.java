package com.example.rex.entity;

import com.example.rex.network.RexNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.UUID;

public class RexEntity extends PathAwareEntity {
    public enum ActionType {
        TALK,
        FOLLOW,
        WAIT
    }

    private boolean following = false;
    private UUID ownerUuid = null;

    private static final String[] DIALOGUE_KEYS = new String[] {
            "chat.rex.talk.1",
            "chat.rex.talk.2",
            "chat.rex.talk.3"
    };

    public RexEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.1);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient && this.following && this.ownerUuid != null) {
            PlayerEntity owner = this.getWorld().getPlayerByUuid(this.ownerUuid);
            if (owner != null) {
                double distanceSq = this.squaredDistanceTo(owner);
                if (distanceSq > 9.0) {
                    this.getNavigation().startMovingTo(owner, 1.2);
                } else {
                    this.getNavigation().stop();
                }
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND) {
            if (!this.getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
                RexNetworking.sendOpenScreen(serverPlayer, this.getId());
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    public void handleAction(PlayerEntity player, ActionType action) {
        if (this.getWorld().isClient) {
            return;
        }
        this.ownerUuid = player.getUuid();

        switch (action) {
            case TALK -> {
                String key = DIALOGUE_KEYS[player.getRandom().nextInt(DIALOGUE_KEYS.length)];
                player.sendMessage(Text.translatable(key), false);
            }
            case FOLLOW -> {
                this.following = true;
                player.sendMessage(Text.translatable("chat.rex.follow"), false);
            }
            case WAIT -> {
                this.following = false;
                this.getNavigation().stop();
                player.sendMessage(Text.translatable("chat.rex.wait"), false);
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Following", this.following);
        if (this.ownerUuid != null) {
            nbt.putUuid("OwnerUuid", this.ownerUuid);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.following = nbt.getBoolean("Following");
        if (nbt.containsUuid("OwnerUuid")) {
            this.ownerUuid = nbt.getUuid("OwnerUuid");
        }
    }
}
