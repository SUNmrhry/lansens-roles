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
    public boolean conductor = true;

    public AddonWorldSettings() {
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putBoolean("jester", this.jester);
        tag.putBoolean("pathogen", this.pathogen);
        tag.putBoolean("conductor", this.conductor);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.jester = !tag.contains("jester") || tag.getBoolean("jester");
        this.pathogen = !tag.contains("pathogen") || tag.getBoolean("pathogen");
        this.conductor = !tag.contains("conductor") || tag.getBoolean("conductor");
    }
}
