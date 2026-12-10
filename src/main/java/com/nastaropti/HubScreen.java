package com.nastaropti;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class HubScreen extends Screen {
    public HubScreen() {
        super(Text.literal("Nastaropti Hub"));
    }

    private static Text onOff(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    private void toggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set, Runnable after) {
        this.addDrawableChild(ButtonWidget.builder(onOff(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            Config.save();
            if (after != null) after.run();
            b.setMessage(onOff(name, get.getAsBoolean()));
        }).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int w = 200;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 90;
        int gap = 22;

        toggle(x, y, w, "Fast Crystal", () -> Config.fastCrystal, v -> Config.fastCrystal = v, null);

        this.addDrawableChild(new DelaySlider(x, y + gap, w, 20, "Place delay", Config.placeDelay, 4,
                v -> Config.placeDelay = v));

        this.addDrawableChild(new DelaySlider(x, y + gap * 2, w, 20, "Hit delay", Config.hitDelay, 10,
                v -> Config.hitDelay = v));

        toggle(x, y + gap * 3, w, "Crystal Optimizer", () -> Config.crystalOptimizer, v -> Config.crystalOptimizer = v, null);
        toggle(x, y + gap * 4, w, "Dtap Optimizer", () -> Config.dtapOptimizer, v -> Config.dtapOptimizer = v, null);
        toggle(x, y + gap * 5 + 6, w, "Fast EXP", () -> Config.fastExp, v -> Config.fastExp = v, null);
        toggle(x, y + gap * 6 + 6, w, "Chest ESP", () -> Config.chestEsp, v -> Config.chestEsp = v, NastaroptiClient::clearTargets);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
                .dimensions(x, y + gap * 7 + 12, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 110, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Config.save();
    }

    private static class DelaySlider extends SliderWidget {
        private final String name;
        private final int max;
        private final IntConsumer setter;

        DelaySlider(int x, int y, int w, int h, String name, int value, int max, IntConsumer setter) {
            super(x, y, w, h, Text.empty(), (double) value / max);
            this.name = name;
            this.max = max;
            this.setter = setter;
            this.updateMessage();
        }

        private int current() {
            return (int) Math.round(this.value * this.max);
        }

        @Override
        protected void updateMessage() {
            int v = current();
            this.setMessage(Text.literal(name + ": " + v + (v == 1 ? " tick" : " ticks") + (v == 0 ? " (instant)" : "")));
        }

        @Override
        protected void applyValue() {
            setter.accept(current());
        }
    }
}
