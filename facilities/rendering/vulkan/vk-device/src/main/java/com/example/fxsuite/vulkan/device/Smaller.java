package com.example.fxsuite.vulkan.device;

import java.util.Optional;

import static org.lwjgl.vulkan.VK13.vkDeviceWaitIdle;

/**
 * What a window's frame is drawn on where it is drawn on fewer pixels than the window has: a picture of colours and
 * the depths drawn against, made when first wanted and made again when wanted at another size.
 */
final class Smaller implements AutoCloseable {

    private final Reach reach;
    private Optional<Ground> made = Optional.empty();
    private Optional<Sheet> colours = Optional.empty();

    Smaller(final Reach reach) {
        this.reach = reach;
    }

    /** It, {@code width} pixels by {@code height}. */
    Ground ground(final int width, final int height) {
        if (made.isEmpty() || made.get().width() != width || made.get().height() != height) {
            close();
            final Sheet drawn = new Sheet(reach, "a smaller picture's colours", Paper.COLOUR, width, height);
            colours = Optional.of(drawn);
            made = Optional.of(new Ground(drawn.image(), drawn.view(), new Sheet(reach, "a smaller picture's depths",
                    Paper.DEPTH, width, height), width, height));
        }
        return made.get();
    }

    /** What it was drawn on let go, once the card has done with it. */
    @Override
    public void close() {
        if (colours.isPresent()) {
            new Checked("vkDeviceWaitIdle").of(vkDeviceWaitIdle(reach.device()));
            made.ifPresent(ground -> ground.depths().close());
            colours.ifPresent(Sheet::close);
            made = Optional.empty();
            colours = Optional.empty();
        }
    }
}
