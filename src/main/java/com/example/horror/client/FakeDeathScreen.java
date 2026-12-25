package com.example.horror.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Says you died. You did not. Closes itself; Esc works too. */
public class FakeDeathScreen extends Screen {
    private int age;

    public FakeDeathScreen() {
        super(Component.translatable("msg.horror.death.title"));
    }

    @Override
    public void tick() {
        if (++age > 80) onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0xC0500000);
        g.drawCenteredString(font, title, width / 2, height / 3, 0xFFFFFF);
        String key = age < 50 ? "msg.horror.death.sub" : "msg.horror.death.not_yet";
        g.drawCenteredString(font, Component.translatable(key), width / 2, height / 2, 0xC0C0C0);
    }
}
