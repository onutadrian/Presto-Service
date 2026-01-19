package ro.newtab.menteno.core.common.utilities;

import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

public class ImageUtils {
    public static byte[] resizeAndCompressImage(byte[] imageData, int maxSize) throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
        String outputFormat = determineImageFormat(inputStream);

        inputStream.reset();

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        BufferedImage originalImage = ImageIO.read(inputStream);

        int cropSize = 0;
        if (originalImage.getHeight() >= originalImage.getWidth()) {
            cropSize = originalImage.getWidth();
        } else {
            cropSize = originalImage.getHeight();
        }

        BufferedImage resizedImage = Thumbnails.of(originalImage)
                .size(cropSize, cropSize)
                .sourceRegion(Positions.CENTER, cropSize, cropSize)
                .asBufferedImage();

        Thumbnails.of(resizedImage)
                .size(maxSize, maxSize)
                .outputFormat(outputFormat)
                .outputQuality(1)
                .toOutputStream(os);

        return os.toByteArray();

    }

    private static String determineImageFormat(ByteArrayInputStream inputStream) throws IOException {
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream)) {
            Iterator<ImageReader> imageReaders = ImageIO.getImageReaders(imageInputStream);

            if (!imageReaders.hasNext()) {
                throw new IOException("Cannot determine image format");
            }

            ImageReader reader = imageReaders.next();
            return reader.getFormatName();
        }
    }
}

