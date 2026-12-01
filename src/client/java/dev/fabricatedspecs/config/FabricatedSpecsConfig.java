package dev.fabricatedspecs.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.fabricatedspecs.util.DynamicFps;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Small JSON config stored in {@code config/fabricatedspecs.json}.
 * An empty CPU/GPU value or an FPS value of 0 means "show the real value".
 */
public final class FabricatedSpecsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Logger LOGGER = LoggerFactory.getLogger("fabricatedspecs");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fabricatedspecs.json");
    private static final Path LEGACY_FILE = FabricLoader.getInstance().getConfigDir().resolve("fakepc.json");

    public static final int DEFAULT_FPS = 240;
    public static final int DEFAULT_FPS_MIN = 360;
    public static final int DEFAULT_FPS_MAX = 540;
    public static final String DEFAULT_CPU = "32x Intel(R) Core(TM) i9-14900K";
    public static final String DEFAULT_GPU = "NVIDIA GeForce RTX 5090/PCIe/SSE2";

    private static FabricatedSpecsConfig instance = new FabricatedSpecsConfig();

    public boolean enabled = true;
    public boolean dynamic = false;
    public int fps = DEFAULT_FPS;
    public int fpsMin = DEFAULT_FPS_MIN;
    public int fpsMax = DEFAULT_FPS_MAX;
    public String cpu = DEFAULT_CPU;
    public String gpu = DEFAULT_GPU;

    private FabricatedSpecsConfig() {
    }

    public static FabricatedSpecsConfig get() {
        return instance;
    }

    public static void load() {
        Path source = FILE;
        boolean migrated = false;
        if (!Files.isRegularFile(source) && Files.isRegularFile(LEGACY_FILE)) {
            source = LEGACY_FILE;
            migrated = true;
        }

        if (Files.isRegularFile(source)) {
            try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
                FabricatedSpecsConfig loaded = GSON.fromJson(reader, FabricatedSpecsConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception exception) {
                LOGGER.warn("Could not read {}", source, exception);
            }
        }

        instance.normalize();
        if (migrated) {
            instance.save();
        }
    }

    private void normalize() {
        if (cpu == null) {
            cpu = "";
        }
        if (gpu == null) {
            gpu = "";
        }
        if (fps < 0) {
            fps = 0;
        }
        if (fpsMin <= 0) {
            fpsMin = DEFAULT_FPS_MIN;
        }
        if (fpsMax <= 0) {
            fpsMax = DEFAULT_FPS_MAX;
        }
        if (fpsMin > fpsMax) {
            int swap = fpsMin;
            fpsMin = fpsMax;
            fpsMax = swap;
        }
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not save {}", FILE, exception);
        }
    }

    public void resetToDefaults() {
        enabled = true;
        dynamic = false;
        fps = DEFAULT_FPS;
        fpsMin = DEFAULT_FPS_MIN;
        fpsMax = DEFAULT_FPS_MAX;
        cpu = DEFAULT_CPU;
        gpu = DEFAULT_GPU;
    }

    public int displayFps(int realFps) {
        if (!enabled) {
            return realFps;
        }
        if (dynamic) {
            return DynamicFps.next(Math.min(fpsMin, fpsMax), Math.max(fpsMin, fpsMax));
        }
        return fps > 0 ? fps : realFps;
    }

    public String displayCpu(String realCpu) {
        return enabled && !cpu.isBlank() ? cpu : realCpu;
    }

    public String displayGpu(String realGpu) {
        return enabled && !gpu.isBlank() ? gpu : realGpu;
    }
}
