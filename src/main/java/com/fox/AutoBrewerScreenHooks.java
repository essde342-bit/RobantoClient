package com.fox;

import com.fox.module.AutoBrewer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BrewingStandScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Adds a small K-opened toggle to the existing brewing-stand screen.
 */
public final class AutoBrewerScreenHooks {
    private AutoBrewerScreenHooks() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof BrewingStandScreen)) {
                return;
            }

            ButtonWidget toggleButton = ButtonWidget.builder(toggleLabel(), button -> {
                AutoBrewer.setEnabled(!AutoBrewer.isEnabled());
                button.setMessage(toggleLabel());
                button.visible = false;
            }).position(scaledWidth - 156, 8).size(148, 20).build();

            toggleButton.visible = false;
            Screens.getButtons(screen).add(toggleButton);

            ScreenKeyboardEvents.afterKeyPress(screen).register((Screen currentScreen, int key, int scancode, int modifiers) -> {
                if (key == GLFW.GLFW_KEY_K) {
                    toggleButton.setMessage(toggleLabel());
                    toggleButton.visible = !toggleButton.visible;
                }
            });
        });
    }

    private static Text toggleLabel() {
        return Text.literal(AutoBrewer.isEnabled()
            ? "Выключить автозельевар"
            : "Включить автозельевар");
    }
}
