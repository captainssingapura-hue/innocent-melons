package melons.innocent.workspace.model;

/**
 * Where a window stands and how big it is, as the screens are measured by whoever shows it.
 *
 * @param x      how far across its left edge is
 * @param y      how far down its top is
 * @param width  how wide it is
 * @param height how high it is
 */
public record Stand(int x, int y, int width, int height) {

    public Stand {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("a window has some width and some height: " + width + ", " + height);
        }
    }
}
