package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Sheets;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A length of the fence round the park: rails of timber one over another from post to post, going up and down with the
 * land. It is met as if there were no room between the rails.
 *
 * @param called what it is called
 * @param across how far across its first post is, in metres
 * @param along  and how far along
 * @param east   whether it goes east from there, and not north
 * @param spans  how many posts it has after the first
 */
record Boundary(String called, double across, double along, boolean east, int spans) implements Laying {

    /** How far it is from post to post, in metres. */
    static final double SPAN = 5;
    private static final double METRE = 100;
    // in centimetres
    private static final double HIGH = 150;
    private static final double DEEP = 60;
    private static final double POST = 7;
    /** How high the top of each rail is, how broad they are, and half of how thick. */
    private static final double[] RAILS = {55, 100, 145};
    private static final double BROAD = 14;
    private static final double THICK = 3;

    @Override
    public Stretch on(final Relief natural) {
        final List<Spot> feet = IntStream.rangeClosed(0, spans).mapToObj(post -> foot(natural, post)).toList();
        final Spot at = feet.getFirst();
        final List<List<Cast>> met = new ArrayList<>();
        final List<Patch> patches = new ArrayList<>();
        for (int k = 0; k <= spans; k++) {
            final Spot foot = feet.get(k).minus(at);
            patches.addAll(new Sheets().round(cast(foot.minus(way(POST)), foot.plus(way(POST)), POST, HIGH, HIGH
                    + DEEP)));
            if (k < spans) {
                final Spot next = feet.get(k + 1).minus(at);
                met.add(List.of(cast(foot, next, THICK, HIGH, HIGH + DEEP)));
                for (final double rail : RAILS) {
                    patches.addAll(new Sheets().round(cast(foot, next, THICK, rail, BROAD)));
                }
            }
        }
        return new Stretch(called, List.of(), new Stretch.Body(at, new Mass(List.of()).of(met), new Faces(List.of(),
                List .of(new Sheet(patches, new Cover(new Materials.Timber()))))), List.of());
    }

    private Spot foot(final Relief land, final int post) {
        final double x = (across + (east ? post * SPAN : 0)) * METRE;
        final double z = (along + (east ? 0 : post * SPAN)) * METRE;
        return new Spot(x, land.natural(x, z), z);
    }

    /** So far the way it goes. */
    private Spot way(final double far) {
        return east ? new Spot(far, 0, 0) : new Spot(0, 0, far);
    }

    /** From over one foot to over another, so far to either side, its top so high over them and it {@code tall}. */
    private Cast cast(final Spot from, final Spot to, final double half, final double high, final double tall) {
        final Spot up = new Spot(0, high, 0);
        final Spot aside = east ? new Spot(0, 0, half) : new Spot(-half, 0, 0);
        return new Cast(new Flat(List.of(from.minus(aside).plus(up), to.minus(aside).plus(up), to.plus(aside).plus(up),
                from.plus(aside).plus(up))), tall);
    }
}
