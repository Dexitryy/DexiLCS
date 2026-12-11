package com.dexitryy.dexilcs;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class CratesScreen extends Screen {
    private static final int W = 280;
    private static final int H = 226;

    private static final int NAVY = 0xFF102A43;
    private static final int NAVY_LIGHT = 0xFF18405F;
    private static final int ICE = 0xFF7FD6F5;
    private static final int SNOW = 0xFFEAF6FD;
    private static final int PENGUIN_DARK = 0xFF1B2A41;
    private static final int PENGUIN_WHITE = 0xFFF1F5F9;
    private static final int ORANGE = 0xFFFF9F1C;

    private TextFieldWidget field;
    private TextFieldWidget nameField;
    private int left;
    private int top;

    public CratesScreen() {
        super(Text.literal("DexiLCS"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        left = cx - W / 2;
        top = this.height / 2 - H / 2;
        int rowY = top + 88;

        addDrawableChild(ButtonWidget.builder(Text.literal("-10"), b -> change(-10))
                .dimensions(cx - 130, rowY, 36, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("-1"), b -> change(-1))
                .dimensions(cx - 90, rowY, 30, 20).build());

        field = new TextFieldWidget(this.textRenderer, cx - 56, rowY, 112, 20, Text.literal("Total"));
        field.setMaxLength(9);
        field.setTextPredicate(s -> s.matches("\\d{0,9}"));
        field.setText(Long.toString(CrateData.getTotal()));
        field.setChangedListener(s -> {
            if (!s.isEmpty()) {
                CrateData.setTotal(Long.parseLong(s));
            }
        });
        addDrawableChild(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("+1"), b -> change(1))
                .dimensions(cx + 60, rowY, 30, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+10"), b -> change(10))
                .dimensions(cx + 94, rowY, 36, 20).build());

        nameField = new TextFieldWidget(this.textRenderer, cx - 70, top + 142, 140, 20, Text.literal("Username"));
        nameField.setMaxLength(16);
        nameField.setTextPredicate(s -> s.matches("[A-Za-z0-9_]{0,16}"));
        nameField.setText(CrateData.getUsername());
        nameField.setChangedListener(s -> {
            if (s.length() >= 3) {
                CrateData.setUsername(s);
            }
        });
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(notifyLabel(), b -> {
            CrateData.setNotify(!CrateData.isNotify());
            b.setMessage(notifyLabel());
        }).dimensions(cx - 138, top + 170, 136, 20).build());

        addDrawableChild(ButtonWidget.builder(usageLabel(), b -> {
            CrateData.setUsage(CrateData.isUsageOn() ? "no" : "yes");
            if (CrateData.isUsageOn()) {
                UsageReporter.sendAsync();
            }
            b.setMessage(usageLabel());
        }).dimensions(cx + 2, top + 170, 136, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(cx - 40, top + 196, 80, 20).build());
    }

    private Text notifyLabel() {
        return Text.literal("Alerts: " + (CrateData.isNotify() ? "ON" : "OFF"));
    }

    private Text usageLabel() {
        return Text.literal("Share usage: " + (CrateData.isUsageOn() ? "ON" : "OFF"));
    }

    private void change(long delta) {
        CrateData.add(delta);
        field.setText(Long.toString(CrateData.getTotal()));
    }

    @Override
    public void tick() {
        super.tick();
        // Keep the box in sync if a crate is counted while the menu is open
        // (or restore it if it was left empty).
        if (nameField != null && !nameField.isFocused()) {
            String n = CrateData.getUsername();
            if (!nameField.getText().equals(n)) {
                nameField.setText(n);
            }
        }
        if (field != null && !field.isFocused()) {
            String t = Long.toString(CrateData.getTotal());
            if (!field.getText().equals(t)) {
                field.setText(t);
            }
        }
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        super.renderBackground(c, mouseX, mouseY, delta);

        // Panel + ice border
        c.fill(left - 2, top - 2, left + W + 2, top + H + 2, ICE);
        c.fill(left, top, left + W, top + H, NAVY);
        c.fill(left, top, left + W, top + 24, NAVY_LIGHT);

        // Snowy ground
        c.fill(left, top + H - 10, left + W, top + H, SNOW);
        for (int i = 0; i < W; i += 20) {
            c.fill(left + i, top + H - 13, left + i + 10, top + H - 10, SNOW);
        }

        // Two penguins
        drawPenguin(c, left + 38, top + 56, 2);
        drawPenguin(c, left + W - 38, top + 56, 2);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int cx = this.width / 2;

        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("DexiLCS").formatted(Formatting.BOLD), cx, top + 8, ICE);
        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Tracking: " + CrateData.getUsername()), cx, top + 30, 0xFFA9BCD0);
        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Total loot crates found"), cx, top + 48, 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal(String.format("%,d", CrateData.getTotal()))
                        .formatted(Formatting.BOLD, Formatting.GOLD), cx, top + 64, 0xFFFFD166);
        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Type your own number in the box"), cx, top + 112, 0xFFA9BCD0);
        c.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Name to track (as shown in the crate message)"), cx, top + 130, 0xFFFFFFFF);
    }

    // ---- tiny pixel penguin drawn from rectangles (no texture needed) ----

    private static void ellipse(DrawContext c, int cx, int cy, int rx, int ry, int color) {
        for (int dy = -ry; dy <= ry; dy++) {
            double f = 1.0 - (double) (dy * dy) / (double) (ry * ry);
            int half = (int) Math.round(rx * Math.sqrt(Math.max(0.0, f)));
            c.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
        }
    }

    private static void drawPenguin(DrawContext c, int cx, int cy, int s) {
        ellipse(c, cx - 7 * s, cy, 2 * s, 4 * s, PENGUIN_DARK);          // flippers
        ellipse(c, cx + 7 * s, cy, 2 * s, 4 * s, PENGUIN_DARK);
        c.fill(cx - 4 * s, cy + 8 * s, cx - s, cy + 9 * s, ORANGE);       // feet
        c.fill(cx + s, cy + 8 * s, cx + 4 * s, cy + 9 * s, ORANGE);
        ellipse(c, cx, cy, 6 * s, 8 * s, PENGUIN_DARK);                   // body
        ellipse(c, cx, cy + s, 4 * s, 6 * s, PENGUIN_WHITE);              // belly
        ellipse(c, cx, cy - 3 * s, 4 * s, 3 * s, PENGUIN_WHITE);          // face
        c.fill(cx - 2 * s, cy - 4 * s, cx - s, cy - 3 * s, PENGUIN_DARK); // eyes
        c.fill(cx + s, cy - 4 * s, cx + 2 * s, cy - 3 * s, PENGUIN_DARK);
        c.fill(cx - s, cy - 2 * s, cx + s, cy - s, ORANGE);               // beak
    }
}
