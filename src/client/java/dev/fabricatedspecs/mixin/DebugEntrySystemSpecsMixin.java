package dev.fabricatedspecs.mixin;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.systems.GpuDevice;
import dev.fabricatedspecs.config.FabricatedSpecsConfig;
import net.minecraft.client.gui.components.debug.DebugEntrySystemSpecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DebugEntrySystemSpecs.class)
public class DebugEntrySystemSpecsMixin {
    @Redirect(
            method = "display",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GLX;_getCpuInfo()Ljava/lang/String;")
    )
    private String fabricatedspecs$displayCpu() {
        return FabricatedSpecsConfig.get().displayCpu(GLX._getCpuInfo());
    }

    @Redirect(
            method = "display",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/GpuDevice;getRenderer()Ljava/lang/String;")
    )
    private String fabricatedspecs$displayGpu(GpuDevice device) {
        return FabricatedSpecsConfig.get().displayGpu(device.getRenderer());
    }
}
