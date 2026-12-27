package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

public class AddonAbilityStateComponent implements AutoSyncedComponent {
    public static final ComponentKey<AddonAbilityStateComponent> KEY = ComponentRegistry.getOrCreate(
            NoellesAddon.id("ability_state"),
            AddonAbilityStateComponent.class
    );

    private final PlayerEntity player;
    public boolean available;
    public boolean enabled;
    public boolean used;
    public int conductorCooldown;
    public boolean pathogenSelfUsed;

    public AddonAbilityStateComponent(PlayerEntity player) {
        this.player = player;
    }

    public void set(boolean available, boolean enabled, boolean used) {
        this.available = available;
        this.enabled = enabled;
        this.used = used;
        this.sync();
    }

    public void reset() {
        this.available = false;
        this.enabled = false;
        this.used = false;
        this.conductorCooldown = 0;
        this.pathogenSelfUsed = false;
        this.sync();
    }

    public void sync() {
        KEY.sync(this.player);
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putBoolean("available", this.available);
        tag.putBoolean("enabled", this.enabled);
        tag.putBoolean("used", this.used);
        tag.putInt("conductorCooldown", this.conductorCooldown);
        tag.putBoolean("pathogenSelfUsed", this.pathogenSelfUsed);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.available = tag.getBoolean("available");
        this.enabled = tag.getBoolean("enabled");
        this.used = tag.getBoolean("used");
        this.conductorCooldown = tag.getInt("conductorCooldown");
        this.pathogenSelfUsed = tag.getBoolean("pathogenSelfUsed");
    }
}
