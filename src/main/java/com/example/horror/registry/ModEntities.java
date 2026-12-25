package com.example.horror.registry;

import com.example.horror.HorrorMod;
import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HorrorMod.MODID);
    private static final Map<EntityKind, RegistryObject<EntityType<HorrorEntity>>> TYPES = new EnumMap<>(EntityKind.class);

    static {
        for (EntityKind kind : EntityKind.values()) {
            TYPES.put(kind, ENTITIES.register(kind.id(), () -> EntityType.Builder
                    .<HorrorEntity>of((type, level) -> new HorrorEntity(type, level, kind), MobCategory.MISC)
                    .sized(kind.width, kind.height).clientTrackingRange(10).build(kind.id())));
        }
    }

    public static EntityType<HorrorEntity> type(EntityKind kind) {
        return TYPES.get(kind).get();
    }

    public static void attributes(EntityAttributeCreationEvent event) {
        for (EntityKind kind : EntityKind.values()) {
            event.put(type(kind), HorrorEntity.attributes(kind).build());
        }
    }

    private ModEntities() {}
}
