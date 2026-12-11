package pub.shit.studio.inventoryexpansion.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import pub.shit.studio.inventoryexpansion.ExpansionPayloads;

public final class InventoryExpansionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ExpansionPayloads.SyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientView.update(payload)));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientView.clear());
    }
}
