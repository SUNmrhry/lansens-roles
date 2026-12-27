package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import java.util.UUID;

public class AddonAbilityStateComponent implements AutoSyncedComponent {
    public static final ComponentKey<AddonAbilityStateComponent> KEY = ComponentRegistry.getOrCreate(
            NoellesAddon.id("ability_state"),
            AddonAbilityStateComponent.class
    );

    private final PlayerEntity player;
    public boolean available;
    public boolean enabled;
    public boolean used;
    public int attendantCooldown;
    public boolean pathogenSelfUsed;
    public int purifyCooldown;
    public int purifyTicks;
    public int holyTicks;
    public boolean holyAbsorbed;
    public boolean prophetMarked;
    public UUID prophetTarget;
    public int prophetSpectateTicks;
    public UUID prophetCorpseTarget;
    public int prophetCorpseTicks;
    public int athleteCooldown;
    public int agentCooldownReduction;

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
        this.attendantCooldown = 0;
        this.pathogenSelfUsed = false;
        this.purifyCooldown = 0;
        this.purifyTicks = 0;
        this.holyTicks = 0;
        this.holyAbsorbed = false;
        this.prophetMarked = false;
        this.prophetTarget = null;
        this.prophetSpectateTicks = 0;
        this.prophetCorpseTarget = null;
        this.prophetCorpseTicks = 0;
        this.athleteCooldown = 0;
        this.agentCooldownReduction = 0;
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
        tag.putInt("attendantCooldown", this.attendantCooldown);
        tag.putBoolean("pathogenSelfUsed", this.pathogenSelfUsed);
        tag.putInt("purifyCooldown", this.purifyCooldown);
        tag.putInt("purifyTicks", this.purifyTicks);
        tag.putInt("holyTicks", this.holyTicks);
        tag.putBoolean("holyAbsorbed", this.holyAbsorbed);
        tag.putBoolean("prophetMarked", this.prophetMarked);
        tag.putString("prophetTarget", this.prophetTarget == null ? "" : this.prophetTarget.toString());
        tag.putInt("prophetSpectateTicks", this.prophetSpectateTicks);
        tag.putString("prophetCorpseTarget", this.prophetCorpseTarget == null ? "" : this.prophetCorpseTarget.toString());
        tag.putInt("prophetCorpseTicks", this.prophetCorpseTicks);
        tag.putInt("athleteCooldown", this.athleteCooldown);
        tag.putInt("agentCooldownReduction", this.agentCooldownReduction);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.available = tag.getBoolean("available");
        this.enabled = tag.getBoolean("enabled");
        this.used = tag.getBoolean("used");
        this.attendantCooldown = tag.getInt("attendantCooldown");
        this.pathogenSelfUsed = tag.getBoolean("pathogenSelfUsed");
        this.purifyCooldown = tag.getInt("purifyCooldown");
        this.purifyTicks = tag.getInt("purifyTicks");
        this.holyTicks = tag.getInt("holyTicks");
        this.holyAbsorbed = tag.getBoolean("holyAbsorbed");
        this.prophetMarked = tag.getBoolean("prophetMarked");
        String prophetTargetString = tag.getString("prophetTarget");
        this.prophetTarget = prophetTargetString.isEmpty() ? null : UUID.fromString(prophetTargetString);
        this.prophetSpectateTicks = tag.getInt("prophetSpectateTicks");
        String corpseString = tag.getString("prophetCorpseTarget");
        this.prophetCorpseTarget = corpseString.isEmpty() ? null : UUID.fromString(corpseString);
        this.prophetCorpseTicks = tag.getInt("prophetCorpseTicks");
        this.athleteCooldown = tag.getInt("athleteCooldown");
        this.agentCooldownReduction = tag.getInt("agentCooldownReduction");
    }
}
