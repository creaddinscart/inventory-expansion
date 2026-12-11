package pub.shit.studio.inventoryexpansion.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractItemHotbar", at = @At("HEAD"))
    private void inventoryexpansion$liftHotbar(GuiGraphicsExtractor extractor, DeltaTracker delta, CallbackInfo info) {
        int lift = ClientView.lift();
        if (lift != 0) {
            extractor.pose().pushMatrix();
            extractor.pose().translate(0.0F, lift);
        }
    }

    @Inject(method = "extractItemHotbar", at = @At("RETURN"))
    private void inventoryexpansion$hotbarDecorations(GuiGraphicsExtractor extractor, DeltaTracker delta, CallbackInfo info) {
        if (ClientView.lift() != 0) {
            extractor.pose().popMatrix();
        }
        this.inventoryexpansion$drawLabel(extractor);
    }

    private void inventoryexpansion$drawLabel(GuiGraphicsExtractor extractor) {
        int pages = ClientView.pages();
        if (pages <= 1 || !ClientView.indicator() || this.minecraft.font == null || this.minecraft.player == null) {
            return;
        }
        int page = ClientView.currentRow() - ClientView.baseRow() + 1;
        String text = page + " / " + pages;
        Font font = this.minecraft.font;
        int x = extractor.guiWidth() / 2 + 91 - font.width(text) + ClientView.labelX();
        int y = extractor.guiHeight() - 24 - 9 + ClientView.labelY();
        extractor.text(font, text, x, y, 0xFFFFFFFF);
    }
}
