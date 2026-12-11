//? if MC_26_3
package me.cortex.voxy.client.iris;

import net.irisshaders.iris.backend.IrisImage;
import net.irisshaders.iris.gl.texture.TextureType;

import java.nio.ByteBuffer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

public final class IrisVulkanInterop {
    private IrisVulkanInterop() {}

    public record VulkanTextureImage(LongSupplier view, IntSupplier width, IntSupplier height) implements IrisImage {
        @Override
        public TextureType getType() {
            return TextureType.TEXTURE_2D;
        }

        @Override
        public int getWidth() {
            return this.width.getAsInt();
        }

        @Override
        public int getHeight() {
            return this.height.getAsInt();
        }

        @Override
        public int getDepth() {
            return 1;
        }

        @Override
        public long getView() {
            return this.view.getAsLong();
        }

        @Override
        public void upload(ByteBuffer pixels) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void close() {}
    }
}
//? endif