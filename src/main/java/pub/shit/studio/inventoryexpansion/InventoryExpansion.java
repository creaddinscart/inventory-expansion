package pub.shit.studio.inventoryexpansion;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class InventoryExpansion implements ModInitializer {
    public static final String MOD_ID = "inventory_expansion";
    public static final Logger LOGGER = LoggerFactory.getLogger("Inventory Expansion");

    public static final AttachmentType<ExpansionSettings> SETTINGS =
            AttachmentRegistry.createPersistent(id("settings"), ExpansionSettings.CODEC);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(ExpansionPayloads.ScrollPayload.TYPE, ExpansionPayloads.ScrollPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExpansionPayloads.SavePayload.TYPE, ExpansionPayloads.SavePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ExpansionPayloads.SyncPayload.TYPE, ExpansionPayloads.SyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ExpansionPayloads.ScrollPayload.TYPE, (payload, context) ->
                context.server().execute(() -> ExpansionService.scroll(context.player(), payload.delta())));

        ServerPlayNetworking.registerGlobalReceiver(ExpansionPayloads.SavePayload.TYPE, (payload, context) ->
                context.server().execute(() -> ExpansionService.apply(context.player(), payload.pages(), payload.baseRow(),
                        payload.wrap(), payload.indicator(), payload.labelX(), payload.labelY(), payload.lift())));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> ExpansionService.join(handler.player)));

        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
                ExpansionCommand.register(dispatcher));

        LOGGER.info("Inventory Expansion online");
    }
}
