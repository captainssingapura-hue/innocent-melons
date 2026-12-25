package melons.innocent.grounds.pictures;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * The dots someone has put on a picture to say where spots of it are: one red, one blue, one green, each a small
 * patch of a strong colour. Each is found as the largest patch of its colour and said by its middle.
 *
 * @param picture the picture
 */
public record Dots(Picture picture) {

    /** The colours a dot may be. */
    public enum Hue { RED, BLUE, GREEN }

    /** A dot: its colour, its middle, and how many points it is. */
    public record Dot(Hue hue, double across, double down, int points) {
    }

    /** The fewest points a patch is to be taken for a dot. */
    private static final int LEAST = 12;

    /** The dot of {@code hue}, if the picture has one. */
    public Optional<Dot> of(final Hue hue) {
        final boolean[] seen = new boolean[picture.colour().length];
        Dot largest = null;
        for (int at = 0; at < seen.length; at++) {
            if (!seen[at] && is(hue, picture.colour()[at])) {
                final Dot patch = patch(hue, at, seen);
                if (patch.points() >= LEAST && (largest == null || patch.points() > largest.points())) {
                    largest = patch;
                }
            }
        }
        return Optional.ofNullable(largest);
    }

    /** Every dot the picture has, red first. */
    public List<Dot> all() {
        final List<Dot> all = new ArrayList<>();
        for (final Hue hue : Hue.values()) {
            of(hue).ifPresent(all::add);
        }
        return all;
    }

    private Dot patch(final Hue hue, final int from, final boolean[] seen) {
        final Deque<Integer> going = new ArrayDeque<>(List.of(from));
        seen[from] = true;
        double across = 0;
        double down = 0;
        int points = 0;
        while (!going.isEmpty()) {
            final int at = going.removeFirst();
            across += at % picture.wide();
            down += at / picture.wide();
            points++;
            for (final int beside : new int[] {at - 1, at + 1, at - picture.wide(), at + picture.wide()}) {
                if (beside >= 0 && beside < seen.length && !seen[beside] && Math.abs(beside % picture.wide() - at
                        % picture.wide()) <= 1 && is(hue, picture.colour()[beside])) {
                    seen[beside] = true;
                    going.addLast(beside);
                }
            }
        }
        return new Dot(hue, across / points, down / points, points);
    }

    private boolean is(final Hue hue, final int colour) {
        final int red = colour >> 16 & 255;
        final int green = colour >> 8 & 255;
        final int blue = colour & 255;
        return switch (hue) {
            case RED -> red - green > 110 && red - blue > 110;
            case BLUE -> blue - red > 90 && blue - green > 50;
            case GREEN -> green - red > 60 && green > 80 && red < 90;
        };
    }
}
