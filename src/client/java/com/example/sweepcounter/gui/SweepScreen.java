package com.example.sweepcounter.gui;

import com.example.sweepcounter.calc.ShardCalculator;
import com.example.sweepcounter.model.ShardQuote;
import com.example.sweepcounter.state.SweepState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public final class SweepScreen extends Screen {
    private static final NumberFormat COINS = NumberFormat.getNumberInstance(Locale.US);
    private int scrollOffset = 0;
    private int listTop;
    private int listBottom;
    private int listLeft;
    private int listRight;

    public SweepScreen() {
        super(Component.literal("David's Cloak — Sweep Calculator"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        addRenderableWidget(Button.builder(Component.literal("Refresh Prices"), b -> {
            SweepState.refresh();
        }).bounds(center - 154, height - 34, 120, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Price: " + modeLabel()), b -> {
            SweepState.toggleMode();
            scrollOffset = 0;
            clearWidgets();
            init();
        }).bounds(center - 28, height - 34, 120, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(center + 98, height - 34, 56, 20).build());

        if (SweepState.quotes().isEmpty()) SweepState.refresh();

        listTop = 106;
        listBottom = height - 48;
        listLeft = center - 190;
        listRight = center + 190;
    }

    private String modeLabel() {
        return SweepState.mode() == ShardCalculator.PriceMode.INSTANT_BUY ? "Instant Buy" : "Buy Order";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int center = width / 2;
        graphics.drawCenteredString(font, title, center, 18, 0xFFFFFF);

        ShardCalculator.Result result = SweepState.calculate();
        graphics.drawCenteredString(font,
                Component.literal("Estimated total: " + COINS.format(result.total()) + " coins"),
                center, 40, 0x55FF55);
        graphics.drawCenteredString(font,
                Component.literal("Buying " + result.selected().size() + "/" + result.requested()
                        + " unique shards | " + modeLabel()),
                center, 56, 0xDDDDDD);
        graphics.drawCenteredString(font, Component.literal(SweepState.status()), center, 72, 0xAAAAAA);

        graphics.fill(listLeft - 2, listTop - 2, listRight + 2, listBottom + 2, 0xAA111111);
        graphics.enableScissor(listLeft, listTop, listRight, listBottom);

        List<ShardQuote> rows = result.selected();
        int rowHeight = 18;
        int visible = Math.max(0, (listBottom - listTop) / rowHeight);
        for (int i = scrollOffset; i < Math.min(rows.size(), scrollOffset + visible); i++) {
            ShardQuote quote = rows.get(i);
            int y = listTop + (i - scrollOffset) * rowHeight;
            boolean hovered = mouseX >= listLeft && mouseX <= listRight
                    && mouseY >= y && mouseY < y + rowHeight;
            if (hovered) graphics.fill(listLeft, y, listRight, y + rowHeight, 0x88444444);
            String line = "#" + (i + 1) + ". " + quote.displayName()
                    + " - " + COINS.format(ShardCalculator.price(quote, SweepState.mode())) + " coins";
            if (quote.sweepBoosting()) line += "  [SWEEP]";
            graphics.drawString(font, Component.literal(line), listLeft + 5, y + 5,
                    quote.sweepBoosting() ? 0xFFFF55 : 0xFFFFFF);
        }
        graphics.disableScissor();

        if (rows.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("No shard prices loaded yet."), center, listTop + 12, 0xAAAAAA);
        } else if (result.selected().size() < result.requested()) {
            graphics.drawCenteredString(font, Component.literal("Not enough shards with active orders."),
                    center, listBottom + 4, 0xFFAA55);
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= listLeft && mouseX <= listRight
                && mouseY >= listTop && mouseY < listBottom) {
            int row = (int) ((mouseY - listTop) / 18) + scrollOffset;
            List<ShardQuote> rows = SweepState.calculate().selected();
            if (row >= 0 && row < rows.size()) {
                String name = rows.get(row).displayName();
                Minecraft.getInstance().keyboardHandler.setClipboard("/bz " + name);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int visible = Math.max(1, (listBottom - listTop) / 18);
        int max = Math.max(0, SweepState.calculate().selected().size() - visible);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int) Math.signum(verticalAmount) * 3));
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
