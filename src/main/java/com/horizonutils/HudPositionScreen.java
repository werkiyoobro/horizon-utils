package com.horizonutils;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Экран перемещения оверлея FPS/пинга: индикатор можно перетащить мышью
 * в любое место, позиция сохраняется в конфиг.
 */
public class HudPositionScreen extends Screen {
    private static final int MARGIN = 4;

    private final Screen parent;
    private boolean dragging = false;
    private double grabOffsetX = 0;
    private double grabOffsetY = 0;
    // Границы оверлея на экране из последнего кадра
    private int[] bounds = null;

    public HudPositionScreen(Screen parent) {
        super(Text.literal("Положение оверлея"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = this.height - 40;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сброс"), button -> {
            HudConfig.resetPosition();
            this.clearAndInit();
        }).dimensions(this.width / 2 - 105, y, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> this.close())
                .dimensions(this.width / 2 + 5, y, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Лёгкое затемнение: мир видно, а оверлей читается на любом фоне
        context.fill(0, 0, this.width, this.height, 0x66000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(this.textRenderer,
                "Перетащи оверлей мышью в удобное место", this.width / 2, 18, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                "Затем нажми «Готово»", this.width / 2, 31, 0xFF9A9A9A);

        boolean any = HudConfig.isShowFps() || HudConfig.isShowPing();
        if (!any) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    "Оба индикатора выключены — включи их на вкладке «FPS и Пинг»",
                    this.width / 2, this.height / 2 - 4, 0xFFFFD060);
            this.bounds = null;
        } else if (this.client != null) {
            int fps = this.client.getCurrentFps();
            int ping = HudOverlay.getPing(this.client);
            int[] size = HudOverlay.measure(this.client, HudConfig.isShowFps(), HudConfig.isShowPing(), fps, ping);
            int[] pos = HudConfig.resolvePosition(this.width, this.height, size[0], size[1]);
            this.bounds = new int[]{pos[0], pos[1], size[0], size[1]};
            HudOverlay.drawAt(context, this.client, pos[0], pos[1],
                    HudConfig.isShowFps(), HudConfig.isShowPing(), fps, ping, true);

            context.drawCenteredTextWithShadow(this.textRenderer,
                    "Позиция сохраняется автоматически", this.width / 2, this.height - 62, 0xFF9A9A9A);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0 && this.bounds != null) {
            int[] b = this.bounds;
            if (click.x() >= b[0] && click.x() <= b[0] + b[2]
                    && click.y() >= b[1] && click.y() <= b[1] + b[3]) {
                this.dragging = true;
                this.grabOffsetX = click.x() - b[0];
                this.grabOffsetY = click.y() - b[1];
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (this.dragging && this.bounds != null) {
            int width = this.bounds[2];
            int height = this.bounds[3];
            int freeW = Math.max(0, this.width - width - MARGIN * 2);
            int freeH = Math.max(0, this.height - height - MARGIN * 2);

            double targetX = click.x() - this.grabOffsetX;
            double targetY = click.y() - this.grabOffsetY;

            float fractionX = freeW > 0 ? (float) ((targetX - MARGIN) / freeW) : 0f;
            float fractionY = freeH > 0 ? (float) ((targetY - MARGIN) / freeH) : 0f;

            HudConfig.setPosition(fractionX, fractionY);
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (this.dragging) {
            this.dragging = false;
            HudConfig.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        HudConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        } else {
            super.close();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
