package dev.erdragh.palettifikator.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.file.Path;

@Mixin(NativeImage.class)
public abstract class NativeImageMixin {
    @WrapOperation(method = "read(Lcom/mojang/blaze3d/platform/NativeImage$Format;Ljava/nio/ByteBuffer;)Lcom/mojang/blaze3d/platform/NativeImage;", at = @At(value = "INVOKE", target = "Lorg/lwjgl/stb/STBImage;stbi_load_from_memory(Ljava/nio/ByteBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;I)Ljava/nio/ByteBuffer;"))
    private static ByteBuffer palettifikator$modifyStbLoadedImage(ByteBuffer buffer, IntBuffer x, IntBuffer y, IntBuffer channels_in_file, int desired_channels, Operation<ByteBuffer> original, NativeImage.Format format) {
        final var loadedImage = original.call(buffer, x, y, channels_in_file, desired_channels);
        int width = x.get(0);
        int height = y.get(0);
        int components = channels_in_file.get(0);

        if (width > 16 || height > 16) return loadedImage;

        System.out.println("Width: " + width + " Height: " + height + " Components: " + components + " Desired Channels: " + desired_channels + " Format: " + format);

        for (int i = 0; i < width * height; i++) {
            int index = i * desired_channels;

            loadedImage.put(index, (byte) 255);
        }

        return loadedImage;
    }

    @Inject(method = "read(Lcom/mojang/blaze3d/platform/NativeImage$Format;Ljava/nio/ByteBuffer;)Lcom/mojang/blaze3d/platform/NativeImage;", at = @At("RETURN"))
    private static void palettifikator$debugSaveTextures(NativeImage.Format format, ByteBuffer textureData, CallbackInfoReturnable<NativeImage> cir) {
        final var image = cir.getReturnValue();
        if (image.getWidth() > 16 || image.getHeight() > 16) return;
        try {
            image.writeToFile(Path.of(".", "palettifikator", image.hashCode() + ".png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
