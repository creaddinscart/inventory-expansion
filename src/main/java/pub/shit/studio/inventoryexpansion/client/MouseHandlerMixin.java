package pub.shit.studio.inventoryexpansion.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pub.shit.studio.inventoryexpansion.ExpansionPayloads;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void inventoryexpansion$onScroll(long window, double xOffset, double yOffset, CallbackInfo info) {
        Minecraft client = this.minecraft;
        if (client == null || client.player == null || client.gui == null) {
            return;
        }
        if (client.gui.screen() != null) {
            return;
        }
        if (ClientView.pages() <= 1 || yOffset == 0.0D) {
            return;
        }
        if (ClientPlayNetworking.canSend(ExpansionPayloads.ScrollPayload.TYPE)) {
            ClientPlayNetworking.send(new ExpansionPayloads.ScrollPayload(yOffset > 0.0D ? -1 : 1));
        }
        info.cancel();
    }
}
