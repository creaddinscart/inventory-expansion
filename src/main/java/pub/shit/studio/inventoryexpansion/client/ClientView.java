package pub.shit.studio.inventoryexpansion.client;

import pub.shit.studio.inventoryexpansion.ExpansionPayloads;

public final class ClientView {
    private static int pages = 1;
    private static int baseRow;
    private static int currentRow;
    private static boolean wrap = true;
    private static boolean indicator = true;
    private static int labelX;
    private static int labelY;
    private static int lift;

    private ClientView() {
    }

    public static void update(ExpansionPayloads.SyncPayload payload) {
        pages = payload.pages();
        baseRow = payload.baseRow();
        currentRow = payload.currentRow();
        wrap = payload.wrap();
        indicator = payload.indicator();
        labelX = payload.labelX();
        labelY = payload.labelY();
        lift = payload.lift();
    }

    public static void clear() {
        pages = 1;
        baseRow = 0;
        currentRow = 0;
        wrap = true;
        indicator = true;
        labelX = 0;
        labelY = 0;
        lift = 0;
    }

    public static int pages() {
        return pages;
    }

    public static int baseRow() {
        return baseRow;
    }

    public static int currentRow() {
        return currentRow;
    }

    public static boolean wrap() {
        return wrap;
    }

    public static boolean indicator() {
        return indicator;
    }

    public static int labelX() {
        return labelX;
    }

    public static int labelY() {
        return labelY;
    }

    public static int lift() {
        return lift;
    }
}
