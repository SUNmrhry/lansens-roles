package org.agmas.noellesaddon;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.api.v3.world.WorldComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.world.WorldComponentInitializer;

public final class AddonComponents implements EntityComponentInitializer, WorldComponentInitializer {
    public static final ComponentType<Integer> LOCKPICK_USES = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            NoellesAddon.id("lockpick_uses"),
            ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build()
    );

    public static final ComponentType<Integer> KNIFE_USES = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            NoellesAddon.id("knife_uses"),
            ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build()
    );

    public static final ComponentType<Integer> REVOLVER_USES = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            NoellesAddon.id("revolver_uses"),
            ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build()
    );

    public static final ComponentType<Integer> CROWBAR_USES = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            NoellesAddon.id("crowbar_uses"),
            ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build()
    );

    public static final ComponentType<Integer> DRONE_BATTERY = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            NoellesAddon.id("drone_battery"),
            ComponentType.<Integer>builder().codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT).build()
    );

    @Override
    public void registerEntityComponentFactories(@NotNull EntityComponentFactoryRegistry registry) {
        registry.beginRegistration(PlayerEntity.class, AddonAbilityStateComponent.KEY)
                .respawnStrategy(RespawnCopyStrategy.NEVER_COPY)
                .end(AddonAbilityStateComponent::new);
    }

    @Override
    public void registerWorldComponentFactories(@NotNull WorldComponentFactoryRegistry registry) {
        registry.register(AddonWorldSettings.KEY, world -> new AddonWorldSettings());
    }
}
