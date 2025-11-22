package dev.erdragh.palettifikator.config;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

public class WeightedMedianCutConfig {
    private final int k;

    public WeightedMedianCutConfig(@Nullable JsonObject json) {
        if (json == null) {
            k = 12;
        } else {
            this.k = json.get("k").getAsInt();
        }
    }

    public int getK() {
        return this.k;
    }
}
