package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

/**
 * The empty ground within a perimeter, found tile by tile: a tile is empty if a picture from above shows it as not
 * mostly trees, most of it being smooth where trees are rough, and if the land under it is about as high as the empty
 * ground at the perimeter's heart, a level place being wanted and not the slope that falls away from it. Without a
 * picture only the land's height is asked. The largest part of what is found that hangs together is the answer.
 *
 * @param picture the picture from above and where it lies, if there is one
 * @param land    how high the land is so far east and north, in metres
 * @param side    how long a tile's side is, in metres
 * @param band    how far over or under the level a tile's land may be, in metres
 * @param wooded  how much of a tile may be rough before it is taken for trees, of one
 */
public record Emptied(Optional<Lying> picture, DoubleBinaryOperator land, double side, double band, double wooded) {

    /** A picture and where it lies on the ground. */
    public record Lying(Picture picture, Pin pin) {
    }

    /** How far the brightness about a spot is spread before it is rough, and how dark a spot of trees is, of 255. */
    private static final double ROUGH = 14;
    private static final double DARK = 95;
    /** How far apart the spots of ground looked at are, in metres. */
    private static final double SPOT = 0.5;

    /** Tiles of 2.5 m, within 5 m of the level, a tile wooded where over half of it is trees. */
    public Emptied(final Optional<Lying> picture, final DoubleBinaryOperator land) {
        this(picture, land, 2.5, 5, 0.5);
    }

    /** The empty ground within {@code perimeter}. */
    public Tiled within(final Perimeter perimeter) {
        final double[] box = perimeter.box();
        final List<List<Integer>> open = new ArrayList<>();
        final List<Double> heights = new ArrayList<>();
        for (int east = (int) Math.floor(box[0] / side); east * side < box[1]; east++) {
            for (int north = (int) Math.floor(box[2] / side); north * side < box[3]; north++) {
                final double x = (east + 0.5) * side;
                final double y = (north + 0.5) * side;
                if (perimeter.holds(x, y) && rough(east, north) <= wooded) {
                    open.add(List.of(east, north));
                    heights.add(land.applyAsDouble(x, y));
                }
            }
        }
        if (open.isEmpty()) {
            return new Tiled(side, Set.of());
        }
        // the level is the land's at the shape's heart, where whoever drew it began: not the slopes its edge takes in
        final Perimeter heart = perimeter.heart();
        final List<Double> within = new ArrayList<>();
        for (int at = 0; at < open.size(); at++) {
            if (heart.holds((open.get(at).get(0) + 0.5) * side, (open.get(at).get(1) + 0.5) * side)) {
                within.add(heights.get(at));
            }
        }
        final List<Double> said = (within.isEmpty() ? heights : within).stream().sorted().toList();
        final double level = said.get(said.size() / 2);
        final Set<List<Integer>> level2 = new HashSet<>();
        for (int at = 0; at < open.size(); at++) {
            if (Math.abs(heights.get(at) - level) <= band) {
                level2.add(open.get(at));
            }
        }
        return new Tiled(side, level2).largest();
    }

    /**
     * How much of a tile the picture shows as trees, of one: nothing where there is no picture or it does not reach.
     * It is looked at every half metre of ground, however large the picture's points are: a spot is of trees if it is
     * dark, as evergreens are whatever the season, or if the brightness of the ground within a metre of it is spread
     * wide, as bare boughs over snow are. Measured over ground and not over points, a picture enlarged past what it
     * holds is not taken for smooth all over.
     */
    double rough(final int east, final int north) {
        if (picture.isEmpty()) {
            return 0;
        }
        int trees = 0;
        int all = 0;
        for (double y = north * side + SPOT / 2; y < (north + 1) * side; y += SPOT) {
            for (double x = east * side + SPOT / 2; x < (east + 1) * side; x += SPOT) {
                final double here = bright(x, y);
                if (here >= 0) {
                    trees += here < DARK || spread(x, y) > ROUGH ? 1 : 0;
                    all++;
                }
            }
        }
        return all == 0 ? 0 : (double) trees / all;
    }

    /** How far the brightness of the ground within a metre of a spot is spread. */
    private double spread(final double east, final double north) {
        double sum = 0;
        double squares = 0;
        int all = 0;
        for (int along = -2; along <= 2; along++) {
            for (int beside = -2; beside <= 2; beside++) {
                final double bright = bright(east + beside * SPOT, north + along * SPOT);
                if (bright >= 0) {
                    sum += bright;
                    squares += bright * bright;
                    all++;
                }
            }
        }
        return all == 0 ? 0 : Math.sqrt(Math.max(0, squares / all - sum / all * (sum / all)));
    }

    /** How bright the picture is at a spot of the ground, of 255; less than nothing where it does not reach. */
    private double bright(final double east, final double north) {
        final Picture shown = picture.get().picture();
        final int across = (int) Math.round(picture.get().pin().across(east));
        final int down = (int) Math.round(picture.get().pin().down(north));
        if (!shown.has(across, down)) {
            return -1;
        }
        final int colour = shown.colour()[down * shown.wide() + across];
        return 0.3 * (colour >> 16 & 255) + 0.59 * (colour >> 8 & 255) + 0.11 * (colour & 255);
    }
}
