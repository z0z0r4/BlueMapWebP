package de.bluecolored.bluemap.addon.webp;

import com.luciad.imageio.webp.WebPImageReaderSpi;
import com.luciad.imageio.webp.WebPImageWriterSpi;
import com.luciad.imageio.webp.WebPWriteParam;
import de.bluecolored.bluemap.core.logger.Logger;
import de.bluecolored.bluemap.core.map.lowres.LowresFormat;
import de.bluecolored.bluemap.core.util.Key;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class BlueMapWebpAddon implements Runnable {

    public static final String NAMESPACE = "bluemap-webp";

    private static final WebPImageWriterSpi WRITER_SPI = new WebPImageWriterSpi();
    private static final WebPImageReaderSpi READER_SPI = new WebPImageReaderSpi();

    @Override
    public void run() {
        LowresFormat.REGISTRY.register(new LosslessWebpFormat(new Key(NAMESPACE, "webp")));
        LowresFormat.REGISTRY.register(new LosslessWebpFormat(new Key(NAMESPACE, "lossless")));
        Logger.global.logInfo("Registered lossless WebP lowres format as bluemap-webp:webp / bluemap-webp:lossless.");
    }

    private static final class LosslessWebpFormat implements LowresFormat {
        private final Key key;

        private LosslessWebpFormat(Key key) {
            this.key = key;
        }

        @Override
        public Key getKey() {
            return key;
        }

        @Override
        public String getId() {
            return "webp";
        }

        @Override
        public String getFileSuffix() {
            return ".webp";
        }

        @Override
        public String getMimeType() {
            return "image/webp";
        }

        @Override
        public void write(BufferedImage image, OutputStream out) throws IOException {
            // Directly instantiate via SPI to stay safe under BlueMap's child URLClassLoader
            ImageWriter writer = WRITER_SPI.createWriterInstance();
            try (ImageOutputStream ios = ImageIO.createImageOutputStream(out)) {
                if (ios == null) {
                    throw new IOException("Failed to create ImageOutputStream for WebP");
                }
                WebPWriteParam writeParam = new WebPWriteParam(writer.getLocale());
                writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                // MUST be lossless: lossy WebP corrupts the bit-packed 16-bit heightmap in the bottom half!
                writeParam.setCompressionType(writeParam.getCompressionTypes()[WebPWriteParam.LOSSLESS_COMPRESSION]);
                writer.setOutput(ios);
                writer.write(null, new IIOImage(image, null, null), writeParam);
                ios.flush();
            } finally {
                writer.dispose();
            }
        }

        @Override
        public BufferedImage read(InputStream in) throws IOException {
            // Directly instantiate via SPI to stay safe under BlueMap's child URLClassLoader
            ImageReader reader = READER_SPI.createReaderInstance();
            try (ImageInputStream iis = ImageIO.createImageInputStream(in)) {
                if (iis == null) {
                    throw new IOException("Failed to create ImageInputStream for WebP");
                }
                reader.setInput(iis, true, true);
                BufferedImage image = reader.read(0);
                if (image == null) {
                    throw new IOException("Failed to decode WebP lowres tile");
                }
                return image;
            } finally {
                reader.dispose();
            }
        }
    }

}
