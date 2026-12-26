package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What room a robot dog takes with its arms spread and its legs drawn up: its body, in three lengths, and a propeller
 * at the end of each of four arms, each as the box standing square to the world that holds it however it is turned and
 * leaning. It leans about its middle.
 *
 * @param size how big it is, of full size: a metre long without its arms, 138 cm wide and 120 long with them
 */
public record Rotors(double size) {

    /** Where a propeller's middle is, aside, over the feet and before or behind; and half of how big it is. */
    private static final double ASIDE = 44;
    private static final double HIGH = 66;
    private static final double BEFORE = 35;
    private static final double RADIUS = 25;
    private static final double THIN = 5;
    /** The body with its legs drawn up: half its width, from how high to how high, and each of its lengths' half. */
    private static final double WIDE = 17;
    private static final double UNDER = 25;
    private static final double OVER = 66;
    private static final double LENGTH = 17;
    private static final double APART = 33;
    /** How high over its feet it leans about. */
    private static final double MIDDLE = 50;

    /** The boxes it takes up as it is {@code now}. */
    public List<Bounds> boxes(final Hovering now) {
        final List<Bounds> boxes = new ArrayList<>();
        for (final int along : new int[] {-1, 0, 1}) {
            boxes.add(box(now, new Spot(0, (UNDER + OVER) / 2, along * APART),
                    new Spot(WIDE, (OVER - UNDER) / 2, LENGTH)));
        }
        for (final int aside : new int[] {-1, 1}) {
            for (final int along : new int[] {-1, 1}) {
                boxes.add(box(now, new Spot(aside * ASIDE, HIGH, along * BEFORE), new Spot(RADIUS, THIN, RADIUS)));
            }
        }
        return boxes;
    }

    /** Whether {@code room} has room for it as it is {@code now}. */
    public boolean fit(final Room room, final Hovering now) {
        return boxes(now).stream().allMatch(room::clear);
    }

    /** The box round a part of it, {@code at} from its feet and {@code half} as big each way, in its own frame. */
    private Bounds box(final Hovering now, final Spot at, final Spot half) {
        final Spot right = now.right();
        final Spot ahead = now.ahead();
        final Spot middle = now.feet().plus(new Spot(0, MIDDLE * size, 0)).plus(right.times(at.across() * size))
                .plus(now.up().times((at.up() - MIDDLE) * size)).plus(ahead.times(at.along() * size));
        final Spot reach = new Spot(
                reach(half, right.across(), now.up().across(), ahead.across()),
                reach(half, right.up(), now.up().up(), ahead.up()),
                reach(half, right.along(), now.up().along(), ahead.along()));
        return new Bounds(middle.minus(reach), middle.plus(reach));
    }

    private double reach(final Spot half, final double right, final double up, final double ahead) {
        return (Math.abs(right) * half.across() + Math.abs(up) * half.up() + Math.abs(ahead) * half.along()) * size;
    }
}
