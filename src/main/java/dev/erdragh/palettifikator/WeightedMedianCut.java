package dev.erdragh.palettifikator;

import dev.erdragh.palettifikator.config.PalettifikatorConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.awt.Color;
import java.util.*;

public class WeightedMedianCut implements ColorQuantizer {
    private record ColorCount(Color c, int count) {
        int getRed() {
            return c.getRed();
        }

        int getBlue() {
            return c.getBlue();
        }

        int getGreen() {
            return c.getGreen();
        }
    }

    private static final class Bucket {
        final List<ColorCount> items;
        int rMin = 255, rMax = 0, gMin = 255, gMax = 0, bMin = 255, bMax = 0;
        long totalWeight = 0;

        Bucket(List<ColorCount> items) {
            this.items = items;
            recompute();
        }

        void recompute() {
            totalWeight = 0;
            rMin = gMin = bMin = 255;
            rMax = gMax = bMax = 0;

            for (ColorCount c : items) {
                totalWeight += c.count;
                if (c.getRed() < rMin) rMin = c.getRed();
                if (c.getRed() > rMax) rMax = c.getRed();
                if (c.getGreen() < gMin) gMin = c.getGreen();
                if (c.getGreen() > gMax) gMax = c.getGreen();
                if (c.getBlue() < bMin) bMin = c.getBlue();
                if (c.getBlue() > bMax) bMax = c.getBlue();
            }
        }

        boolean splittable() {
            return items.size() > 1;
        }

        int longestDim() {
            int dr = rMax - rMin;
            int dg = gMax - gMin;
            int db = bMax - bMin;
            if (dr >= dg && dr >= db) return 0;
            if (dg >= dr && dg >= db) return 1;
            return 2;
        }
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    @Override
    public Map<Color, Color> quantize(Object2IntMap<Color> freqMap) {
        if (freqMap.isEmpty()) return Collections.emptyMap();
        final int k = PalettifikatorConfig.CONFIG.weightedMedianCut.getK();

        List<ColorCount> all = new ArrayList<>(freqMap.size());
        for (Color c : freqMap.keySet()) {
            int w = freqMap.getInt(c);
            if (w > 0) all.add(new ColorCount(c, w));
        }

        if (all.size() <= k) {
            // few enough colors for no quantization to be necessary
            final var res = new HashMap<Color, Color>();
            for (ColorCount c : all) {
                res.put(c.c, c.c);
            }
            return res;
        }

        // quantization necessary
        final var buckets = new ArrayList<Bucket>();
        buckets.add(new Bucket(all));

        while (buckets.size() < k) {
            int bestIndex = -1;
            int bestRange = -1;

            for (int i = 0; i < buckets.size(); i++) {
                final var bucket = buckets.get(i);
                if (!bucket.splittable()) continue;

                int range = Math.max(bucket.rMax - bucket.rMin, Math.max(bucket.gMax - bucket.gMin, bucket.bMax - bucket.bMin));

                if (range > bestRange) {
                    bestRange = range;
                    bestIndex = i;
                }
            }

            if (bestIndex < 0) break;

            final var bucket = buckets.remove(bestIndex);
            int dim = bucket.longestDim();

            Comparator<ColorCount> cmp =
                    (dim == 0) ? Comparator.comparingInt(ColorCount::getRed) :
                            (dim == 1) ? Comparator.comparingInt(ColorCount::getGreen) : Comparator.comparingInt(ColorCount::getBlue);

            final var sorted = new ArrayList<>(bucket.items);
            sorted.sort(cmp);

            long total = bucket.totalWeight;
            long half = total / 2;
            long acc = 0;
            int splitIndex = 0;

            for (int i = 0; i < sorted.size(); i++) {
                acc += sorted.get(i).count;
                if (acc >= half) {
                    splitIndex = i + 1;
                    break;
                }
            }

            if (splitIndex <= 0 || splitIndex >= sorted.size()) {
                splitIndex = sorted.size() / 2;
            }

            final var left = new ArrayList<>(sorted.subList(0, splitIndex));
            final var right = new ArrayList<>(sorted.subList(splitIndex, sorted.size()));

            buckets.add(new Bucket(left));
            buckets.add(new Bucket(right));
        }

        // calculate average colors of buckets
        Map<Color, Color> result = new HashMap<>();

        for (Bucket b : buckets) {
            long w = 0, rSum = 0, gSum = 0, bSum = 0;

            for (ColorCount c : b.items) {
                w += c.count;
                rSum += c.getRed() * c.count;
                gSum += c.getGreen() * c.count;
                bSum += c.getBlue() * c.count;
            }

            Color rep;

            if (w == 0) {
                int r = 0, g = 0, bl = 0;
                for (ColorCount cc : b.items) {
                    r += cc.getRed(); g += cc.getGreen(); bl += cc.getBlue();
                }
                int n = Math.max(1, b.items.size());
                rep = new Color(clamp(r/n), clamp(g/n), clamp(bl/n));
            } else {
                int rr = clamp((int)((rSum + w/2) / w));
                int gg = clamp((int)((gSum + w/2) / w));
                int bb = clamp((int)((bSum + w/2) / w));
                rep = new Color(rr, gg, bb);
            }

            for (ColorCount c : b.items) {
                result.put(c.c, rep);
            }
        }

        return result;
    }
}
