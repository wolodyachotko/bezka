package com.bezka.dlc;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public final class BezkaScreen extends Screen {
    private final BezkaDLC mod = BezkaDLC.INSTANCE;
    private static final String[] SWINGS = {"Swipe", "Down", "Smooth", "Smooth 2", "Power", "Feast", "Twist", "Default", "Slash"};
    private int swingIndex;

    public BezkaScreen() { super(Text.literal("Bezka DLC | 1.21.4")); }
    @Override protected void init() {
        int x = this.width / 2 - 145, y = this.height / 2 - 120;
        for (int n = 0; n < SWINGS.length; n++) if (SWINGS[n].equals(mod.swingType)) swingIndex = n;
        addDrawableChild(toggle(x, y, "Auto Sprint", () -> mod.autoSprint, b -> mod.autoSprint = b));
        addDrawableChild(toggle(x + 150, y, "Fullbright", () -> mod.fullbright, b -> mod.fullbright = b));
        addDrawableChild(toggle(x, y + 26, "Player ESP", () -> mod.esp, b -> mod.esp = b));
        addDrawableChild(toggle(x + 150, y + 26, "KillAura", () -> mod.killAura, b -> mod.killAura = b));
        addDrawableChild(toggle(x, y + 52, "TriggerBot", () -> mod.triggerBot, b -> mod.triggerBot = b));
        addDrawableChild(toggle(x + 150, y + 52, "Swing Animation", () -> mod.swingAnimation, b -> mod.swingAnimation = b));
        addDrawableChild(toggle(x, y + 78, "Only Swing", () -> mod.onlySwing, b -> mod.onlySwing = b));
        addDrawableChild(ButtonWidget.builder(Text.literal("Swing: " + mod.swingType), b -> {
            swingIndex = (swingIndex + 1) % SWINGS.length;
            mod.swingType = SWINGS[swingIndex];
            b.setMessage(Text.literal("Swing: " + mod.swingType));
            mod.save();
        }).dimensions(x + 150, y + 78, 140, 20).build());
        addDrawableChild(new FloatSlider(x, y + 108, 290, 20, "Swing Speed", 0.5f, 20.0f,
                mod.swingSpeed, f -> mod.swingSpeed = f));
        addDrawableChild(new FloatSlider(x, y + 134, 290, 20, "Swing Strength", 0.5f, 3.0f,
                mod.swingStrength, f -> mod.swingStrength = f));
        addDrawableChild(new FloatSlider(x, y + 160, 290, 20, "Aura Range", 1.0f, 6.0f,
                mod.auraRange, f -> mod.auraRange = f));
        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Close"), b -> close())
                .dimensions(x + 70, y + 190, 150, 20).build());
    }
    private ButtonWidget toggle(int x, int y, String name, BoolRead get, BoolWrite set) {
        return ButtonWidget.builder(Text.literal(name + ": " + (get.value() ? "ON" : "OFF")), button -> {
            set.write(!get.value());
            button.setMessage(Text.literal(name + ": " + (get.value() ? "ON" : "OFF")));
            mod.save();
        }).dimensions(x, y, 140, 20).build();
    }
    private interface BoolRead { boolean value(); }
    private interface BoolWrite { void write(boolean value); }
    private interface FloatWrite { void write(float value); }
    private final class FloatSlider extends SliderWidget {
        private final String label;
        private final float min, max;
        private final FloatWrite callback;
        FloatSlider(int x, int y, int w, int h, String label, float min, float max, float current, FloatWrite callback) {
            super(x, y, w, h, Text.empty(), MathHelper.clamp((current - min) / (max - min), 0.0, 1.0));
            this.label = label; this.min = min; this.max = max; this.callback = callback;
            updateMessage();
        }
        @Override protected void updateMessage() {
            setMessage(Text.literal(label + ": " + String.format(java.util.Locale.ROOT, "%.1f", min + (max - min) * value)));
        }
        @Override protected void applyValue() {
            callback.write((float) (min + (max - min) * value));
            mod.save();
        }
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Bezka DLC 1.21.4  |  Right Shift", width / 2, height / 2 - 138, 0xFFFF80C0);
    }
    @Override public void close() { mod.save(); super.close(); }
}
