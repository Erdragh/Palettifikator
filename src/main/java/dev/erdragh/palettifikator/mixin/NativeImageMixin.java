package dev.erdragh.palettifikator.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import dev.erdragh.palettifikator.config.PalettifikatorConfig;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.awt.*;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

@Mixin(NativeImage.class)
public abstract class NativeImageMixin {
    @WrapOperation(method = "read(Lcom/mojang/blaze3d/platform/NativeImage$Format;Ljava/nio/ByteBuffer;)Lcom/mojang/blaze3d/platform/NativeImage;", at = @At(value = "INVOKE", target = "Lorg/lwjgl/stb/STBImage;stbi_load_from_memory(Ljava/nio/ByteBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;I)Ljava/nio/ByteBuffer;"))
    private static ByteBuffer palettifikator$modifyStbLoadedImage(ByteBuffer buffer, IntBuffer x, IntBuffer y, IntBuffer channels_in_file, int desired_channels, Operation<ByteBuffer> original, NativeImage.Format format) {
        final var loadedImage = original.call(buffer, x, y, channels_in_file, desired_channels);
        int width = x.get(0);
        int height = y.get(0);

        // collect colors used in texture
        final var usedColors = new Object2IntOpenHashMap<Color>();
        for (int i = 0; i < width * height; i++) {
            int index = i * desired_channels;

            int r = loadedImage.get(index) & 0xFF;
            int g = loadedImage.get(index + 1) & 0xFF;
            int b = loadedImage.get(index + 2) & 0xFF;

            if (desired_channels > 3) {
                int a = loadedImage.get(index + 3) & 0xFF;
                if (a == 0) continue;
            }

            usedColors.computeInt(new Color(r, g, b), (c, oldCount) -> (oldCount == null ? 0 : oldCount) + 1);
        }

        // remap colors into palette
        final var remapped = PalettifikatorConfig.CONFIG.getColorQuantizer().quantize(usedColors);

        for (int i = 0; i < width * height; i++) {
            int index = i * desired_channels;

            int r = loadedImage.get(index) & 0xFF;
            int g = loadedImage.get(index + 1) & 0xFF;
            int b = loadedImage.get(index + 2) & 0xFF;

            Color remappedColor = remapped.get(new Color(r, g, b));
            if (remappedColor == null) {
                continue;
            }

            loadedImage.put(index + 0, (byte) remappedColor.getRed());
            loadedImage.put(index + 1, (byte) remappedColor.getGreen());
            loadedImage.put(index + 2, (byte) remappedColor.getBlue());
        }

        return loadedImage;
    }

//    @Inject(method = "read(Lcom/mojang/blaze3d/platform/NativeImage$Format;Ljava/nio/ByteBuffer;)Lcom/mojang/blaze3d/platform/NativeImage;", at = @At("RETURN"))
//    private static void palettifikator$debugSaveTextures(NativeImage.Format format, ByteBuffer textureData, CallbackInfoReturnable<NativeImage> cir) {
//        final var image = cir.getReturnValue();
//        try {
//            image.writeToFile(Path.of(".", "palettifikator", image.hashCode() + ".png"));
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
}
