package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * The lines of a truck's front bumper, a sheet that goes across its front and round both corners to its wheels, in
 * centimetres in the truck's frame. A place on it is said by how far round it is from the middle, to the right, or,
 * less than nought, to the left, and by how high. From the side it is as the reference's side drawing has it; from over
 * it,
 * and so how wide it is, chosen, to follow the bonnet's wings.
 *
 * @param across how far out it is, by how far round
 * @param along  how far ahead of the front axle
 * @param top    how high its upper edge is, by how far round
 * @param set    how far it is set back, by how far up it is of all its height
 * @param low    how high its lower edge is
 * @param ends   its edge by the wheel, up from the lower one, by how far along and how high
 * @param mouth  the opening in its middle
 * @param fog    where the middle of the opening for the right fog lamp is
 * @param round  and how far round that is
 */
public record BumperLines(Flowing across, Flowing along, Flowing top, Flowing set, double low, List<Place> ends,
                          Traced mouth, Place fog, double round) {

    private static final double APART = 5;
    private static final double LEAST = 0.01;
    private static final int TIMES = 40;
    private static final int CORNERS = 32;

    public BumperLines {
        ends = List.copyOf(ends);
    }

    /** The day cab's. */
    BumperLines() {
        this(new Flowing(List.of(-30.0, 0.0, 30.0, 50.0, 66.3, 81.2, 95.4, 110.6, 125.6, 140.6, 155.5, 171.5),
                        List.of(-30.0, 0.0, 30.0, 50.0, 66.0, 80.0, 92.0, 103.0, 112.0, 118.5, 122.0, 123.3)),
                new Flowing(List.of(-30.0, 0.0, 30.0, 50.0, 66.3, 81.2, 95.4, 110.6, 125.6, 140.6, 155.5, 171.5),
                        List.of(130.6, 131.0, 130.6, 129.2, 126.2, 121.0, 113.5, 103.0, 91.0, 77.5, 63.0, 47.0)),
                new Flowing(List.of(45.0, 81.0, 104.0, 127.0, 171.0), List.of(82.5, 85.0, 89.0, 91.3, 92.7)),
                new Flowing(List.of(0.0, 0.17, 0.3, 0.72, 0.87, 1.0), List.of(3.0, 0.2, 0.0, 0.0, 1.1, 4.0)), 33.7,
                List.of(new Place(0, 33.7, 61.1), new Place(0, 50, 61.1), new Place(0, 65.2, 58.8),
                        new Place(0, 92.7, 48)), new Traced(-47, 47, 59, 74).rounded(3), new Place(104, 59.5, 0), 5.2);
    }

    /** Where it is, {@code far} round and {@code up}. */
    public Place at(final double far, final double up) {
        final double from = Math.abs(far);
        final Place on = plan(from);
        final Place way = plan(from + LEAST).minus(plan(from - LEAST)).unit();
        final double back = set.of((up - low) / (top.of(from) - low));
        final Place place = new Place(on.across() + way.along() * back, up, on.along() - way.across() * back);
        return far < 0 ? place.mirrored() : place;
    }

    /** Its outline, by how far round and how high: along its lower edge to the right, and back over its upper one. */
    public Traced outline() {
        final List<Double> on = new ArrayList<>();
        final List<Double> up = new ArrayList<>();
        ends.forEach(p -> {
            on.add(round(p.along()));
            up.add(p.up());
        });
        for (double far = on.getLast() - APART; far > 0; far -= APART) {
            on.add(far);
            up.add(top.of(far));
        }
        final List<Double> left = on.reversed().stream().map(x -> -x).toList();
        final List<Double> likewise = List.copyOf(up.reversed());
        on.addAll(left);
        up.addAll(likewise);
        return new Traced(on, up);
    }

    /** The opening for the right fog lamp. */
    public Traced lamp() {
        final List<Double> on = new ArrayList<>();
        final List<Double> up = new ArrayList<>();
        for (int k = 0; k < CORNERS; k++) {
            final double turn = 2 * Math.PI * k / CORNERS;
            on.add(fog.across() + round * Math.cos(turn));
            up.add(fog.up() + round * Math.sin(turn));
        }
        return new Traced(on, up);
    }

    /** How far round it is so far {@code ahead}, at its side. */
    private double round(final double ahead) {
        double less = across.at().get(3);
        double more = across.at().getLast();
        for (int k = 0; k < TIMES; k++) {
            final double middle = (less + more) / 2;
            if (along.of(middle) > ahead) {
                less = middle;
            } else {
                more = middle;
            }
        }
        return (less + more) / 2;
    }

    private Place plan(final double far) {
        return new Place(across.of(far), 0, along.of(far));
    }
}
