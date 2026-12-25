package com.example.horror.entity;

import java.util.EnumSet;
import java.util.Locale;

import static com.example.horror.entity.Trait.*;

/** Archetype, hitbox, stats and traits of every creature. */
public enum EntityKind {
    THE_ENTITY(Side.HOSTILE, Brain.HUNTER, 0.9F, 3.8F, 80, 0.27, 7, DOOR_OPENER, OMNISCIENT),
    SOMEONE(Side.NEUTRAL, Brain.TRICKSTER, 0.6F, 2.0F, 30, 0.27, 3, DOOR_OPENER),
    COMPLIANCE_ANGEL(Side.NEUTRAL, Brain.SPATIAL, 1.0F, 3.0F, 60, 0.30, 6, FLYER),
    WOODSEEKER(Side.HOSTILE, Brain.HUNTER, 0.8F, 3.4F, 45, 0.30, 5, BLOCK_BREAKER, CLIMBER),
    SPHERE(Side.NEUTRAL, Brain.SPATIAL, 1.2F, 1.4F, 40, 0.20, 2, FLYER),
    DEMONIC_FISH(Side.HOSTILE, Brain.SPATIAL, 1.2F, 1.0F, 30, 0.32, 5, SWIMMER),
    FOLLOWER(Side.HOSTILE, Brain.MIMIC, 0.6F, 2.1F, 24, 0.26, 4),
    WANDERER(Side.NEUTRAL, Brain.OBSERVER, 0.6F, 2.1F, 20, 0.18, 3),
    FLICKER(Side.HOSTILE, Brain.TRICKSTER, 0.6F, 2.4F, 24, 0.34, 4),
    SILHOUETTE(Side.NEUTRAL, Brain.OBSERVER, 0.6F, 2.6F, 20, 0.20, 3),
    LURKER(Side.HOSTILE, Brain.HUNTER, 0.9F, 1.1F, 26, 0.36, 4, CLIMBER),
    BLOCK_ANOMALY(Side.HOSTILE, Brain.MIMIC, 0.99F, 0.99F, 30, 0.38, 3),
    TALL_MOTHER(Side.HOSTILE, Brain.HUNTER, 1.0F, 4.0F, 90, 0.23, 6, BLOCK_PLACER, DOOR_OPENER),
    ACCUSER(Side.HOSTILE, Brain.BOSS, 1.4F, 4.6F, 300, 0.27, 9, BLOCK_BREAKER, BLOCK_PLACER, OMNISCIENT),
    GAUNT_DEER(Side.NEUTRAL, Brain.OBSERVER, 0.9F, 2.4F, 40, 0.30, 5),
    MOURNER(Side.NEUTRAL, Brain.OBSERVER, 0.6F, 2.2F, 30, 0.18, 4),
    LANTERN_CHILD(Side.FRIENDLY, Brain.FRIEND, 0.5F, 1.4F, 20, 0.30, 0),
    CARETAKER(Side.FRIENDLY, Brain.FRIEND, 0.7F, 2.3F, 40, 0.22, 0),
    PALE_CAT(Side.FRIENDLY, Brain.FRIEND, 0.5F, 0.7F, 16, 0.34, 0);

    public enum Brain { OBSERVER, TRICKSTER, HUNTER, SPATIAL, MIMIC, BOSS, FRIEND }
    /** HOSTILE attacks on sight, NEUTRAL only when provoked, FRIENDLY never. */
    public enum Side { HOSTILE, NEUTRAL, FRIENDLY }

    public final Side side;
    public final Brain brain;
    public final float width;
    public final float height;
    public final double health;
    public final double speed;
    public final float damage;
    private final EnumSet<Trait> traits = EnumSet.noneOf(Trait.class);

    EntityKind(Side side, Brain brain, float width, float height, double health, double speed, float damage, Trait... list) {
        this.side = side;
        this.brain = brain;
        this.width = width;
        this.height = height;
        this.health = health;
        this.speed = speed;
        this.damage = damage;
        for (Trait t : list) traits.add(t);
    }

    public boolean has(Trait trait) {
        return traits.contains(trait);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
