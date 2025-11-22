package dev.erdragh.palettifikator;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = PalettifikatorClient.MODID, dist = Dist.CLIENT)
public class PalettifikatorClient {
    public static final String MODID = "palettifikator";
    public static final ColorQuantizer quantizer = new WeightedMedianCut(12);
}
