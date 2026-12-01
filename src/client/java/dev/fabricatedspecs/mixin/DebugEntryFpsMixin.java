package dev.fabricatedspecs.mixin;

import dev.fabricatedspecs.config.FabricatedSpecsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryFps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DebugEntryFps.class)
public class DebugEntryFpsMixin {
    @Redirect(
            method = "display",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getFps()I")
    )
    private int fabricatedspecs$displayFps(Minecraft minecraft) {
        return FabricatedSpecsConfig.get().displayFps(minecraft.getFps());
    }
}
