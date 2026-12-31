package org.agmas.noellesaddon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class AddonEntities {
    public static final EntityType<DroneEntity> DRONE = Registry.register(
            Registries.ENTITY_TYPE,
            NoellesAddon.id("drone"),
            EntityType.Builder.<DroneEntity>create(DroneEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 0.4F)
                    .maxTrackingRange(64)
                    .build("lansens_roles:drone")
    );

    public static void register() {
    }
}
