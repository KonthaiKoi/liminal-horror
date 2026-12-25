package com.example.horror.event;

/** Sensory tricks, unlocked phase by phase. */
public enum MetaEvent {
    FOOTSTEPS(1), KNOCK(1), SILENCE(1), WHISPER(1), LIGHT_OUT(1), STATIC(2), DOOR(2), FIGURE_AUDIO(2),
    FAKE_JOIN(2), FAKE_LEAVE(2), CHAT(2), TAB_GHOST(2), HOTBAR(2), INVENTORY_EYES(2), TILT(2), SHAKE(3),
    TITLE(3), JUMPSCARE(3), CONTROL(3), FAKE_DEATH(4);

    public final int minPhase;

    MetaEvent(int minPhase) {
        this.minPhase = minPhase;
    }
}
