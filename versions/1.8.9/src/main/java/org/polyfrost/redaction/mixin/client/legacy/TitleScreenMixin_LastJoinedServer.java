package org.polyfrost.redaction.mixin.client.legacy;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.TitleScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.ServerListEntry;
import org.polyfrost.redaction.client.RedactionConfig;
import org.polyfrost.redaction.client.features.ServerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin_LastJoinedServer extends Screen {
    @Unique private static final int REDACTION_BUTTON_ID = 45678998;

    @Inject(method = "initWidgetsNormal", at = @At("TAIL"))
    private void onInitWidgetsNormal(int height, int offset, CallbackInfo ci) {
        if (ServerManager.showsButton()) {
            int j = this.height / 4 + 48;
            buttons.add(new ButtonWidget(REDACTION_BUTTON_ID, this.width / 2 - 50, j + 112, 100, 20, RedactionConfig.INSTANCE.getLastServerIP()));
        }
    }

    @Inject(method = "buttonClicked", at = @At("TAIL"))
    private void onButtonClicked(ButtonWidget button, CallbackInfo ci) {
        if (button.id == REDACTION_BUTTON_ID && ServerManager.showsButton()) {
            String ip = RedactionConfig.INSTANCE.getLastServerIP();
            ServerListEntry entry = new ServerListEntry(ip, ip, false);
            this.minecraft.openScreen(new ConnectScreen(this, this.minecraft, entry));
        }
    }
}
