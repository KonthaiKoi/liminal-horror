package com.example.horror.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig.Type;

/** COMMON = world rules, CLIENT = sensory and accessibility. Consumed from Milestone 1 on. */
public final class ModConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.IntValue PHASE_1_DAY, PHASE_2_DAY, PHASE_3_DAY, PHASE_4_DAY;
    public static final ForgeConfigSpec.BooleanValue ANOMALIES, DIMENSION_SLIPS, META_HORROR,
            BLOCK_GRIEFING, OMNISCIENT_PRESSURE, WORLD_DELETION_ENDING,
            ENTITIES, ENTITY_DAMAGE, BLEED;
    public static final ForgeConfigSpec.DoubleValue FREQUENCY;

    public static final ForgeConfigSpec.BooleanValue CAMERA_SHAKE, JUMPSCARES, CONTROL_TRICKS;
    public static final ForgeConfigSpec.DoubleValue AUDIO_INTENSITY;

    static {
        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        common.comment("In-game day on which each phase starts").push("pacing");
        PHASE_1_DAY = common.defineInRange("phase1Day", 4, 2, 1000);
        PHASE_2_DAY = common.defineInRange("phase2Day", 6, 3, 1000);
        PHASE_3_DAY = common.defineInRange("phase3Day", 10, 4, 1000);
        PHASE_4_DAY = common.defineInRange("phase4Day", 14, 5, 1000);
        common.pop().push("features");
        ANOMALIES = common.define("anomalies", true);
        DIMENSION_SLIPS = common.define("dimensionSlips", true);
        META_HORROR = common.define("metaHorror", true);
        BLOCK_GRIEFING = common.comment("Entities may break or place soft blocks").define("blockGriefing", false);
        OMNISCIENT_PRESSURE = common.define("omniscientPressure", false);
        WORLD_DELETION_ENDING = common.comment("Story-only collapse ending. Never touches files on disk")
                .define("worldDeletionEnding", false);
        ENTITIES = common.define("entities", true);
        ENTITY_DAMAGE = common.define("entityDamage", true);
        BLEED = common.comment("Strange structures appear in the overworld (removed later)").define("overworldBleed", true);
        FREQUENCY = common.comment("Higher = events more often").defineInRange("eventFrequency", 1.0, 0.1, 5.0);
        common.pop();
        COMMON_SPEC = common.build();

        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        client.push("sensory");
        CAMERA_SHAKE = client.define("cameraShake", true);
        JUMPSCARES = client.define("jumpscares", true);
        CONTROL_TRICKS = client.define("controlTricks", false);
        AUDIO_INTENSITY = client.defineInRange("audioIntensity", 0.8, 0.0, 1.0);
        client.pop();
        CLIENT_SPEC = client.build();
    }

    private ModConfig() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(Type.COMMON, COMMON_SPEC);
        ModLoadingContext.get().registerConfig(Type.CLIENT, CLIENT_SPEC);
    }
}
