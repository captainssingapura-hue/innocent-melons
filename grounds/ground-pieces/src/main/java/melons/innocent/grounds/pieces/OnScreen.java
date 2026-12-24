package melons.innocent.grounds.pieces;

/**
 * How large a square block of land is on a picture, seen from so far off and so many degrees over level: as wide as it
 * is across, and as tall as its ground squashed by the angle with what stands on it seen over that. The block is taken
 * for small beside how far off it is, its ground for level, and what stands on it for one even height all over.
 *
 * @param across how far across it is each way, in metres
 * @param high   how high what stands on it is, in metres; nothing, for bare ground
 */
public record OnScreen(double across, double high) {

    /** How many times a distance is halved in looking for one: enough for any to come out as exactly as it is kept. */
    private static final int HALVINGS = 200;

    public OnScreen {
        if (!(across > 0) || !(high >= 0)) {
            throw new IllegalArgumentException("a block is some way across and some height or none: " + across + ", "
                    + high);
        }
    }

    /** How tall it looks from {@code angle} degrees over level, in metres square on: h cos a + s sin a. */
    public double upright(final double angle) {
        if (!(angle >= 0 && angle <= 90)) {
            throw new IllegalArgumentException("seen from level or from above: " + angle + " degrees");
        }
        final double over = Math.toRadians(angle);
        // the cosine of ninety degrees as it is kept is not quite nothing, and it is
        return high * (angle == 90 ? 0 : Math.cos(over)) + across * Math.sin(over);
    }

    /** How many pixels wide it is from so many metres off. */
    public double wide(final double metres, final Pixel pixel) {
        return across / (metres * pixel.angle());
    }

    /** How many pixels tall. */
    public double tall(final double metres, final double angle, final Pixel pixel) {
        return upright(angle) / (metres * pixel.angle());
    }

    /** How many pixels it covers: s (h cos a + s sin a) / (d p)^2. */
    public double pixels(final double metres, final double angle, final Pixel pixel) {
        if (!(metres > 0)) {
            throw new IllegalArgumentException("seen from some way off: " + metres);
        }
        return wide(metres, pixel) * tall(metres, angle, pixel);
    }

    /** How far off it covers {@code pixels}, in metres: sqrt(s (h cos a + s sin a) / N) / p. */
    public double metres(final double pixels, final double angle, final Pixel pixel) {
        if (!(pixels > 0)) {
            throw new IllegalArgumentException("it covers some pixels: " + pixels);
        }
        return Math.sqrt(across * upright(angle) / pixels) / pixel.angle();
    }

    /**
     * How far off it covers {@code pixels} for an eye {@code eye} metres over its ground, who sees it from hardly over
     * level, and the more nearly level the further off: the one distance at which that angle and it agree.
     */
    public double afoot(final double pixels, final double eye, final Pixel pixel) {
        if (!(eye > 0)) {
            throw new IllegalArgumentException("an eye some way over the ground: " + eye);
        }
        double near = eye;
        double far = metres(pixels, 90, pixel) + metres(pixels, 0, pixel) + eye;
        for (int halving = 0; halving < HALVINGS; halving++) {
            final double between = (near + far) / 2;
            // the nearer, the more it covers, by both the distance and the angle
            if (pixels(between, over(between, eye), pixel) > pixels) {
                near = between;
            } else {
                far = between;
            }
        }
        return (near + far) / 2;
    }

    /** How many degrees over level an eye {@code eye} metres over the ground is, seen from {@code metres} off. */
    public double over(final double metres, final double eye) {
        return Math.toDegrees(Math.asin(Math.min(1, eye / metres)));
    }
}
