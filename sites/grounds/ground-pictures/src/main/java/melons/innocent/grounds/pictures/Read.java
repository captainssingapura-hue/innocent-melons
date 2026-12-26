package melons.innocent.grounds.pictures;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * A picture read from a file that holds one, a PNG or a JPEG.
 *
 * @param file the file
 */
public record Read(Path file) {

    /** The picture. */
    public Picture picture() throws IOException {
        final BufferedImage image = ImageIO.read(file.toFile());
        if (image == null) {
            throw new IOException("no picture could be read from " + file);
        }
        return new Picture(image.getWidth(), image.getHeight(), image.getRGB(0, 0, image.getWidth(),
                image.getHeight(), null, 0, image.getWidth()));
    }
}
