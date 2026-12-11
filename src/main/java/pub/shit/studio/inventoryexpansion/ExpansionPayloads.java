package pub.shit.studio.inventoryexpansion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ExpansionPayloads {
    private ExpansionPayloads() {
    }

    public record ScrollPayload(int delta) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ScrollPayload> TYPE =
                new CustomPacketPayload.Type<>(InventoryExpansion.id("scroll"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ScrollPayload> CODEC = StreamCodec.of(
                (RegistryFriendlyByteBuf buffer, ScrollPayload value) -> buffer.writeVarInt(value.delta),
                (RegistryFriendlyByteBuf buffer) -> new ScrollPayload(buffer.readVarInt()));

        @Override
        public CustomPacketPayload.Type<ScrollPayload> type() {
            return TYPE;
        }
    }

    public record SavePayload(int pages, int baseRow, boolean wrap, boolean indicator,
                              int labelX, int labelY, int lift) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SavePayload> TYPE =
                new CustomPacketPayload.Type<>(InventoryExpansion.id("save"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SavePayload> CODEC = StreamCodec.of(
                (RegistryFriendlyByteBuf buffer, SavePayload value) -> {
                    buffer.writeVarInt(value.pages);
                    buffer.writeVarInt(value.baseRow);
                    buffer.writeBoolean(value.wrap);
                    buffer.writeBoolean(value.indicator);
                    buffer.writeVarInt(value.labelX);
                    buffer.writeVarInt(value.labelY);
                    buffer.writeVarInt(value.lift);
                },
                (RegistryFriendlyByteBuf buffer) -> new SavePayload(
                        buffer.readVarInt(),
                        buffer.readVarInt(),
                        buffer.readBoolean(),
                        buffer.readBoolean(),
                        buffer.readVarInt(),
                        buffer.readVarInt(),
                        buffer.readVarInt()));

        @Override
        public CustomPacketPayload.Type<SavePayload> type() {
            return TYPE;
        }
    }

    public record SyncPayload(int pages, int baseRow, int currentRow, boolean wrap, boolean indicator,
                              int labelX, int labelY, int lift) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SyncPayload> TYPE =
                new CustomPacketPayload.Type<>(InventoryExpansion.id("sync"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC = StreamCodec.of(
                (RegistryFriendlyByteBuf buffer, SyncPayload value) -> {
                    buffer.writeVarInt(value.pages);
                    buffer.writeVarInt(value.baseRow);
                    buffer.writeVarInt(value.currentRow);
                    buffer.writeBoolean(value.wrap);
                    buffer.writeBoolean(value.indicator);
                    buffer.writeVarInt(value.labelX);
                    buffer.writeVarInt(value.labelY);
                    buffer.writeVarInt(value.lift);
                },
                (RegistryFriendlyByteBuf buffer) -> new SyncPayload(
                        buffer.readVarInt(),
                        buffer.readVarInt(),
                        buffer.readVarInt(),
                        buffer.readBoolean(),
                        buffer.readBoolean(),
                        buffer.readVarInt(),
                        buffer.readVarInt(),
                        buffer.readVarInt()));

        @Override
        public CustomPacketPayload.Type<SyncPayload> type() {
            return TYPE;
        }
    }
}
