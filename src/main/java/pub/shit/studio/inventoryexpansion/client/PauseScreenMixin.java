package pub.shit.studio.inventoryexpansion.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void inventoryexpansion$addButton(CallbackInfo info) {
        Button button = Button.builder(Component.translatable("inventory_expansion.pause_button"),
                        pressed -> this.minecraft.setScreenAndShow(new ExpansionScreen(this)))
                .bounds(8, this.height - 28, 150, 20)
                .build();
        this.addRenderableWidget(button);
    }
}
