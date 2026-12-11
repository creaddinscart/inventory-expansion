package pub.shit.studio.inventoryexpansion;

import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ExpansionService {
    private ExpansionService() {
    }

    public static ExpansionSettings settings(ServerPlayer player) {
        AttachmentTarget target = (AttachmentTarget) player;
        ExpansionSettings settings = target.getAttachedOrCreate(InventoryExpansion.SETTINGS, ExpansionSettings::new);
        settings.normalize();
        return settings;
    }

    public static void store(ServerPlayer player, ExpansionSettings settings) {
        ((AttachmentTarget) player).setAttached(InventoryExpansion.SETTINGS, settings);
    }

    public static void sync(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, ExpansionPayloads.SyncPayload.TYPE)) {
            return;
        }
        ExpansionSettings settings = settings(player);
        ServerPlayNetworking.send(player, new ExpansionPayloads.SyncPayload(
                settings.pages(),
                settings.baseRow(),
                settings.currentRow(),
                settings.wrap(),
                settings.indicator(),
                settings.labelX(),
                settings.labelY(),
                settings.lift()));
    }

    public static void join(ServerPlayer player) {
        ExpansionSettings settings = settings(player);
        if (!settings.contains(settings.currentRow())) {
            switchTo(player, settings, settings.baseRow());
        }
        store(player, settings);
        sync(player);
    }

    public static void scroll(ServerPlayer player, int delta) {
        ExpansionSettings settings = settings(player);
        if (delta == 0 || settings.pages() <= 1) {
            return;
        }

        int start = settings.windowStart();
        int end = settings.windowEnd();
        int current = settings.currentRow();
        int target;

        if (settings.wrap()) {
            int size = end - start + 1;
            int offset = Math.floorMod(current - start + delta, size);
            target = start + offset;
        } else {
            target = Math.max(start, Math.min(end, current + delta));
        }

        if (target != current) {
            switchTo(player, settings, target);
            player.sendOverlayMessage(Component.translatable("inventory_expansion.page.overlay",
                    settings.pageNumber(target), settings.pages()));
        }
        store(player, settings);
        sync(player);
    }

    public static void switchTo(ServerPlayer player, ExpansionSettings settings, int row) {
        int current = settings.currentRow();
        if (row == current) {
            return;
        }
        int block = settings.perm(row);
        if (block == 0) {
            settings.currentRow(row);
            return;
        }

        Inventory inventory = player.getInventory();
        swapBlocks(inventory, 0, block);
        settings.perm(row, 0);
        settings.perm(current, block);
        settings.currentRow(row);

        inventory.setChanged();
        player.inventoryMenu.broadcastFullState();
        player.containerMenu.broadcastChanges();
    }

    public static void apply(ServerPlayer player, int pages, int baseRow, boolean wrap, boolean indicator,
                             int labelX, int labelY, int lift) {
        ExpansionSettings settings = settings(player);
        settings.pages(pages);
        settings.baseRow(baseRow);
        settings.wrap(wrap);
        settings.indicator(indicator);
        settings.labelX(labelX);
        settings.labelY(labelY);
        settings.lift(lift);
        settings.normalize();

        if (!settings.contains(settings.currentRow())) {
            switchTo(player, settings, settings.baseRow());
        }

        store(player, settings);
        sync(player);
    }

    public static void jump(ServerPlayer player, int row) {
        ExpansionSettings settings = settings(player);
        if (!settings.contains(row)) {
            switchTo(player, settings, settings.baseRow());
        } else {
            switchTo(player, settings, row);
        }
        store(player, settings);
        sync(player);
    }

    public static void reset(ServerPlayer player) {
        ExpansionSettings settings = settings(player);
        settings.pages(1);
        settings.baseRow(0);
        settings.wrap(true);
        settings.indicator(true);
        settings.labelX(0);
        settings.labelY(0);
        settings.lift(0);
        settings.normalize();
        switchTo(player, settings, settings.baseRow());
        store(player, settings);
        sync(player);
    }

    private static void swapBlocks(Inventory inventory, int first, int second) {
        if (first == second) {
            return;
        }
        int left = first * ExpansionSettings.PAGE_SLOTS;
        int right = second * ExpansionSettings.PAGE_SLOTS;
        for (int i = 0; i < ExpansionSettings.PAGE_SLOTS; i++) {
            ItemStack a = inventory.getItem(left + i);
            ItemStack b = inventory.getItem(right + i);
            inventory.setItem(left + i, b);
            inventory.setItem(right + i, a);
        }
    }
}
