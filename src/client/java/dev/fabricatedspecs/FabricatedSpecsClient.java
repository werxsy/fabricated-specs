package dev.fabricatedspecs;

import com.mojang.blaze3d.platform.InputConstants;
import dev.fabricatedspecs.config.FabricatedSpecsConfig;
import dev.fabricatedspecs.gui.FabricatedSpecsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class FabricatedSpecsClient implements ClientModInitializer {
    public static final String MOD_ID = "fabricatedspecs";

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        FabricatedSpecsConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fabricatedspecs.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F6,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.setScreen(new FabricatedSpecsScreen(client.screen));
            }
        });
    }
}
