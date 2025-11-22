# Palettifikator

Simple mod that interjects the texture loading process in Blaze3D's `NativeImage` to run filters on the loaded textures.

The idea stems from a conversation on the NeoForge Discord, where a user asked for a mod reducing the palettes used by modded blocks.

## Status

Right now, it just runs a weighted median cut on the colors in the texture and reassigns them. The default `k` is 4, meaning textures will have at most 4 different colors (not counting the alpha channel).

## Plans

Weighted Median Cut is a fairly simplistic algorithm, more advanced filters that preserve texture continuity (for example between grass and dirt blocks), could be implemented in the future.

The mod is architectured to allow configuring which filter to use, although right now the only one available is `palettifikator:weighted_median_cut`.

## The config file

Due to mixing into a fairly fundamental part of Minecraft, the config is not managed using Neo's APIs, but rather implemented manually by parsing the JSON.
Hence, no default config file will be generated, although here's the expected layout:

```json
{
  "enabled": true,
  "quantizer": "palettifikator:weighted_median_cut",
  "weightedMedianCut": {
    "k": 4
  }
}
```