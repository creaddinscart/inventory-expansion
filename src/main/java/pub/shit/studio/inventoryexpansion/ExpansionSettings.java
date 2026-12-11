package pub.shit.studio.inventoryexpansion;

import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

public final class ExpansionSettings {
    public static final int MAX_PAGES = 4;
    public static final int ROWS = 4;
    public static final int PAGE_SLOTS = 9;
    public static final int FIELD_COUNT = 12;

    public static final Codec<ExpansionSettings> CODEC = Codec.INT.listOf()
            .xmap(ExpansionSettings::fromInts, ExpansionSettings::toInts);

    private int pages = 1;
    private int baseRow;
    private boolean wrap = true;
    private boolean indicator = true;
    private int labelX;
    private int labelY;
    private int lift;
    private int currentRow;
    private final int[] perm = {0, 1, 2, 3};

    public ExpansionSettings() {
    }

    public int pages() {
        return this.pages;
    }

    public void pages(int value) {
        this.pages = clamp(value, 1, MAX_PAGES);
    }

    public int baseRow() {
        return this.baseRow;
    }

    public void baseRow(int value) {
        this.baseRow = clamp(value, 0, ROWS - 1);
    }

    public boolean wrap() {
        return this.wrap;
    }

    public void wrap(boolean value) {
        this.wrap = value;
    }

    public boolean indicator() {
        return this.indicator;
    }

    public void indicator(boolean value) {
        this.indicator = value;
    }

    public int labelX() {
        return this.labelX;
    }

    public void labelX(int value) {
        this.labelX = clamp(value, -200, 200);
    }

    public int labelY() {
        return this.labelY;
    }

    public void labelY(int value) {
        this.labelY = clamp(value, -200, 200);
    }

    public int lift() {
        return this.lift;
    }

    public void lift(int value) {
        this.lift = clamp(value, -120, 120);
    }

    public int currentRow() {
        return this.currentRow;
    }

    public void currentRow(int value) {
        this.currentRow = clamp(value, 0, ROWS - 1);
    }

    public int perm(int row) {
        return this.perm[clamp(row, 0, ROWS - 1)];
    }

    public void perm(int row, int block) {
        this.perm[clamp(row, 0, ROWS - 1)] = clamp(block, 0, ROWS - 1);
    }

    public int windowStart() {
        return this.baseRow;
    }

    public int windowEnd() {
        return Math.min(ROWS - 1, this.baseRow + this.pages - 1);
    }

    public int windowSize() {
        return this.windowEnd() - this.windowStart() + 1;
    }

    public boolean contains(int row) {
        return row >= windowStart() && row <= windowEnd();
    }

    public int pageNumber(int row) {
        return row - this.baseRow + 1;
    }

    public void normalize() {
        this.pages = clamp(this.pages, 1, MAX_PAGES);
        this.baseRow = clamp(this.baseRow, 0, ROWS - 1);
        if (this.baseRow + this.pages > ROWS) {
            this.baseRow = ROWS - this.pages;
        }
        this.labelX = clamp(this.labelX, -200, 200);
        this.labelY = clamp(this.labelY, -200, 200);
        this.lift = clamp(this.lift, -120, 120);
        this.currentRow = clamp(this.currentRow, 0, ROWS - 1);

        boolean[] seen = new boolean[ROWS];
        boolean broken = false;
        for (int i = 0; i < ROWS; i++) {
            int block = this.perm[i];
            if (block < 0 || block >= ROWS || seen[block]) {
                broken = true;
                break;
            }
            seen[block] = true;
        }
        if (broken) {
            for (int i = 0; i < ROWS; i++) {
                this.perm[i] = i;
            }
            this.currentRow = 0;
        }
    }

    private int[] ints() {
        return new int[]{
                this.pages,
                this.baseRow,
                this.wrap ? 1 : 0,
                this.indicator ? 1 : 0,
                this.labelX,
                this.labelY,
                this.lift,
                this.currentRow,
                this.perm[0],
                this.perm[1],
                this.perm[2],
                this.perm[3]
        };
    }

    private static ExpansionSettings fromInts(List<Integer> values) {
        ExpansionSettings settings = new ExpansionSettings();
        if (values != null && values.size() >= FIELD_COUNT) {
            settings.pages = values.get(0);
            settings.baseRow = values.get(1);
            settings.wrap = values.get(2) != 0;
            settings.indicator = values.get(3) != 0;
            settings.labelX = values.get(4);
            settings.labelY = values.get(5);
            settings.lift = values.get(6);
            settings.currentRow = values.get(7);
            for (int i = 0; i < ROWS; i++) {
                settings.perm[i] = values.get(8 + i);
            }
        }
        settings.normalize();
        return settings;
    }

    private List<Integer> toInts() {
        int[] raw = ints();
        List<Integer> out = new ArrayList<>(FIELD_COUNT);
        for (int value : raw) {
            out.add(value);
        }
        return out;
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }
}
