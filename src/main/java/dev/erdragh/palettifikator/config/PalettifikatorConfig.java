package dev.erdragh.palettifikator.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.erdragh.palettifikator.ColorQuantizer;
import dev.erdragh.palettifikator.PalettifikatorClient;
import net.minecraft.Optionull;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLLoader;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;

public class PalettifikatorConfig {
    public static final PalettifikatorConfig CONFIG;
    private static final Logger logger = LoggerFactory.getLogger(PalettifikatorConfig.class);

    private ResourceLocation quantizer;

    public final WeightedMedianCutConfig weightedMedianCut;
    public final boolean enabled;

    private PalettifikatorConfig(@Nullable JsonObject json) {
        if (json == null) {
            enabled = true;
            quantizer = ResourceLocation.fromNamespaceAndPath(PalettifikatorClient.MODID, "weighted_median_cut");
            weightedMedianCut = new WeightedMedianCutConfig(null);
        } else {
            enabled = Optionull.mapOrDefault(json.get("enabled"), JsonElement::getAsBoolean, true);
            quantizer = ResourceLocation.tryParse(json.get("quantizer").getAsString());
            weightedMedianCut = new WeightedMedianCutConfig(json.getAsJsonObject("weightedMedianCut"));
        }
    }

    public ColorQuantizer getColorQuantizer() {
        return Objects.requireNonNull(PalettifikatorClient.colorQuantizers.get(this.quantizer), () -> this.quantizer.toString() + " cannot be resolved as a color quantizer.");
    }

    static {
        final var configPath = FMLLoader.getGamePath().resolve("config").resolve("palettifikator.json");
        JsonObject json;
        try {
            final var string = Files.readString(configPath);
            json = new Gson().fromJson(string, JsonObject.class);
        } catch (IOException e) {
            logger.warn("Failed to load config file!", e);
            json = null;
        }

        CONFIG = new PalettifikatorConfig(json);
    }
}
