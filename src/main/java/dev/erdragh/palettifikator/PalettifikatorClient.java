package dev.erdragh.palettifikator;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod(value = PalettifikatorClient.MODID, dist = Dist.CLIENT)
public class PalettifikatorClient {
    public static final String MODID = "palettifikator";
    public static final Map<ResourceLocation, ColorQuantizer> colorQuantizers = new HashMap<>(Map.of(ResourceLocation.fromNamespaceAndPath(MODID, "weighted_median_cut"), new WeightedMedianCut()));
}
