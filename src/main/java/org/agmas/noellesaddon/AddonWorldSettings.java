package org.agmas.noellesaddon;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.Component;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;

public class AddonWorldSettings implements Component {
    public static final ComponentKey<AddonWorldSettings> KEY = ComponentRegistry.getOrCreate(
            NoellesAddon.id("settings"),
            AddonWorldSettings.class
    );

    public boolean jester = true;
    public boolean pathogen = true;
    public boolean attendant = true;
    public boolean partyAnimal = true;
    public boolean silencer = true;
    public boolean prophet = true;
    public int startPlayerCount;
    public int edictTicks;
    public int arsonistCountdownTicks;
    public int loverThreshold = 8;

    public AddonWorldSettings() {
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putBoolean("jester", this.jester);
        tag.putBoolean("pathogen", this.pathogen);
        tag.putBoolean("attendant", this.attendant);
        tag.putBoolean("party_animal", this.partyAnimal);
        tag.putBoolean("silencer", this.silencer);
        tag.putBoolean("prophet", this.prophet);
        tag.putInt("start_player_count", this.startPlayerCount);
        tag.putInt("edict_ticks", this.edictTicks);
        tag.putInt("arsonist_countdown_ticks", this.arsonistCountdownTicks);
        tag.putInt("lover_threshold", this.loverThreshold);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.jester = !tag.contains("jester") || tag.getBoolean("jester");
        this.pathogen = !tag.contains("pathogen") || tag.getBoolean("pathogen");
        this.attendant = !tag.contains("attendant") || tag.getBoolean("attendant");
        this.partyAnimal = !tag.contains("party_animal") || tag.getBoolean("party_animal");
        this.silencer = !tag.contains("silencer") || tag.getBoolean("silencer");
        this.prophet = !tag.contains("prophet") || tag.getBoolean("prophet");
        this.startPlayerCount = tag.getInt("start_player_count");
        this.edictTicks = tag.getInt("edict_ticks");
        this.arsonistCountdownTicks = tag.getInt("arsonist_countdown_ticks");
        this.loverThreshold = tag.contains("lover_threshold") ? tag.getInt("lover_threshold") : 8;
    }
}
