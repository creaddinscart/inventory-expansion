package pub.shit.studio.inventoryexpansion.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import pub.shit.studio.inventoryexpansion.ExpansionPayloads;

import java.net.URI;

public class ExpansionScreen extends Screen {
    private static final URI STUDIO = URI.create("https://www.shit.pub/studio/");
    private static final int SPAN = 320;
    private static final int ROW_STEP = 20;
    private static final int ROW_HEIGHT = 20;
    private static final int TOP = 46;
    private static final int ARROW = 24;
    private static final int ROWS = 7;
    private static final int TEXT = 0xFFE8E8E8;
    private static final int MUTED = 0xFF9C9C9C;

    private final Screen parent;

    private int draftPages;
    private int draftBaseRow;
    private boolean draftWrap;
    private boolean draftIndicator;
    private int draftLabelX;
    private int draftLabelY;
    private int draftLift;

    public ExpansionScreen(Screen parent) {
        super(Component.translatable("inventory_expansion.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        this.draftPages = ClientView.pages();
        this.draftBaseRow = ClientView.baseRow();
        this.draftWrap = ClientView.wrap();
        this.draftIndicator = ClientView.indicator();
        this.draftLabelX = ClientView.labelX();
        this.draftLabelY = ClientView.labelY();
        this.draftLift = ClientView.lift();

        for (int row = 0; row < ROWS; row++) {
            final int index = row;
            int y = TOP + row * ROW_STEP;
            int left = this.width / 2 - SPAN / 2;
            int right = this.width / 2 + SPAN / 2;
            this.addRenderableWidget(Button.builder(Component.literal("-"),
                            button -> this.step(index, -1))
                    .bounds(left, y, ARROW, ROW_HEIGHT).build());
            this.addRenderableWidget(Button.builder(Component.literal("+"),
                            button -> this.step(index, 1))
                    .bounds(right - ARROW, y, ARROW, ROW_HEIGHT).build());
        }

        int actionsY = TOP + ROWS * ROW_STEP + 18;
        this.addRenderableWidget(Button.builder(Component.translatable("inventory_expansion.screen.reset"),
                        button -> this.reset())
                .bounds(this.width / 2 - 124, actionsY, 120, ROW_HEIGHT).build());
        this.addRenderableWidget(Button.builder(Component.translatable("inventory_expansion.screen.done"),
                        button -> this.onClose())
                .bounds(this.width / 2 + 4, actionsY, 120, ROW_HEIGHT).build());
        this.addRenderableWidget(Button.builder(Component.translatable("inventory_expansion.screen.studio"),
                        ConfirmLinkScreen.confirmLink(this, STUDIO))
                .bounds(this.width / 2 - 110, actionsY + 28, 220, ROW_HEIGHT).build());
    }

    private void step(int row, int delta) {
        switch (row) {
            case 0 -> this.draftPages = clamp(this.draftPages + delta, 1, 4);
            case 1 -> this.draftBaseRow = clamp(this.draftBaseRow + delta, 0, 3);
            case 2 -> this.draftWrap = !this.draftWrap;
            case 3 -> this.draftIndicator = !this.draftIndicator;
            case 4 -> this.draftLabelX = clamp(this.draftLabelX + delta * 4, -200, 200);
            case 5 -> this.draftLabelY = clamp(this.draftLabelY + delta * 4, -200, 200);
            case 6 -> this.draftLift = clamp(this.draftLift + delta * 4, -120, 120);
            default -> {
            }
        }
        this.send();
    }

    private void reset() {
        this.draftPages = 1;
        this.draftBaseRow = 0;
        this.draftWrap = true;
        this.draftIndicator = true;
        this.draftLabelX = 0;
        this.draftLabelY = 0;
        this.draftLift = 0;
        this.send();
    }

    private void send() {
        if (ClientPlayNetworking.canSend(ExpansionPayloads.SavePayload.TYPE)) {
            ClientPlayNetworking.send(new ExpansionPayloads.SavePayload(this.draftPages, this.draftBaseRow,
                    this.draftWrap, this.draftIndicator, this.draftLabelX, this.draftLabelY, this.draftLift));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);

        int center = this.width / 2;
        extractor.centeredText(this.font, this.title, center, 18, 0xFFFFFFFF);
        extractor.centeredText(this.font, Component.translatable("inventory_expansion.screen.hint"),
                center, 32, MUTED);

        String[] labels = {
                "inventory_expansion.screen.pages",
                "inventory_expansion.screen.base",
                "inventory_expansion.screen.wrap",
                "inventory_expansion.screen.label",
                "inventory_expansion.screen.labelx",
                "inventory_expansion.screen.labely",
                "inventory_expansion.screen.lift"
        };
        Component[] values = {
                Component.literal(Integer.toString(this.draftPages)),
                Component.literal(Integer.toString(this.draftBaseRow)),
                Component.translatable(this.draftWrap ? "inventory_expansion.value.on" : "inventory_expansion.value.off"),
                Component.translatable(this.draftIndicator ? "inventory_expansion.value.on" : "inventory_expansion.value.off"),
                Component.literal(Integer.toString(this.draftLabelX)),
                Component.literal(Integer.toString(this.draftLabelY)),
                Component.literal(Integer.toString(this.draftLift))
        };

        int left = center - SPAN / 2 + ARROW + 8;
        for (int row = 0; row < ROWS; row++) {
            int y = TOP + row * ROW_STEP + 6;
            extractor.text(this.font, Component.translatable(labels[row]), left, y, TEXT);
            extractor.centeredText(this.font, values[row], center + 40, y, TEXT);
        }

        int summaryY = TOP + ROWS * ROW_STEP + 4;
        int endRow = Math.min(3, this.draftBaseRow + this.draftPages - 1);
        extractor.centeredText(this.font, Component.translatable("inventory_expansion.screen.window",
                this.draftBaseRow, endRow, this.draftPages * 9), center, summaryY, MUTED);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }
}
