package dev.erdragh.palettifikator;

import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.awt.*;
import java.util.Map;

public interface ColorQuantizer {
    Map<Color, Color> quantize(Object2IntMap<Color> freqMap);
}
