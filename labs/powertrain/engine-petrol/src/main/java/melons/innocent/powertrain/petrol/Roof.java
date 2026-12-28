package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.form.Forming;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * A chamber's roof as it is cast in the head: as thick all over, and where it meets its bore over the deck, a wall
 * round that standing on the deck. It is one closed body that touches the deck and does not run into it, so it can be
 * weighed.
 *
 * @param chamber the chamber under it
 * @param placed  what carries it from its cylinder's own frame to where it is
 */
record Roof(Chamber chamber, UnaryOperator<Vec3> placed) {

    private static final double THICK = 0.4;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * A strip of its skin, all the way round.
     *
     * @param from   its one edge
     * @param to     its other
     * @param facing the way it faces, at each point round
     */
    private record Strip(List<Vec3> from, List<Vec3> to, List<Vec3> facing) {
    }

    /** It. */
    Mesh mesh() {
        final Forming forming = new Forming(placed.apply(new Vec3(0, 0, 0)));
        for (final Strip strip : strips()) {
            final int[] a = points(forming, strip.from(), strip.facing());
            final int[] b = points(forming, strip.to(), strip.facing());
            for (int j = 0; j < Chamber.ROUND; j++) {
                final int n = (j + 1) % Chamber.ROUND;
                forming.faced(a[j], b[j], b[n]);
                forming.faced(a[n], a[j], b[n]);
            }
        }
        return forming.formed();
    }

    /** Out under it, down to the deck, out over that, up, and back in on top. */
    private List<Strip> strips() {
        final List<Strip> all = new ArrayList<>();
        final double r = chamber.head().radius();
        for (int i = 0; i < Chamber.RINGS; i++) {
            final double from = r * i / Chamber.RINGS;
            final double to = r * (i + 1) / Chamber.RINGS;
            all.add(new Strip(under(from), under(to), level(-1)));
            all.add(new Strip(over(from), over(to), level(1)));
        }
        final List<Vec3> deck = round(r, HeadFigures.DECK, HeadFigures.DECK);
        final List<Vec3> foot = round(r + THICK, HeadFigures.DECK, HeadFigures.DECK);
        final List<Vec3> top = round(r + THICK, 0, HeadFigures.DECK);
        final List<Vec3> out = foot.stream().map(p -> new Vec3(p.x(), 0, p.z()).unit()).toList();
        all.add(new Strip(under(r), deck, across(out)));
        all.add(new Strip(deck, foot, level(-1)));
        all.add(new Strip(foot, top, out));
        all.add(new Strip(top, over(r), level(1)));
        return all;
    }

    /** Where the roof comes down past the deck's top its edge faces out, against the deck; where it does not, in. */
    private List<Vec3> across(final List<Vec3> out) {
        final List<Vec3> edge = under(chamber.head().radius());
        final List<Vec3> all = new ArrayList<>();
        for (int j = 0; j < Chamber.ROUND; j++) {
            all.add(out.get(j).times(edge.get(j).y() < HeadFigures.DECK ? 1 : -1));
        }
        return all;
    }

    private List<Vec3> under(final double reach) {
        final List<Vec3> all = new ArrayList<>();
        for (int j = 0; j < Chamber.ROUND; j++) {
            all.add(chamber.on(reach, j));
        }
        return all;
    }

    /** Its top, at its edge no lower than the deck's. */
    private List<Vec3> over(final double reach) {
        return reach < chamber.head().radius() ? under(reach).stream().map(p -> p.plus(UP.times(THICK))).toList()
                : round(reach, 0, HeadFigures.DECK);
    }

    /** Round it {@code reach} out, as high as its top is at its edge but no lower than {@code least}. */
    private List<Vec3> round(final double reach, final double high, final double least) {
        final double r = chamber.head().radius();
        return under(r).stream().map(p -> new Vec3(p.x() * reach / r, high > 0 ? high : Math.max(least, p.y() + THICK),
                p.z() * reach / r)).toList();
    }

    private List<Vec3> level(final int up) {
        return under(0).stream().map(p -> UP.times(up)).toList();
    }

    private int[] points(final Forming forming, final List<Vec3> at, final List<Vec3> facing) {
        final Vec3 nought = placed.apply(new Vec3(0, 0, 0));
        final int[] made = new int[Chamber.ROUND];
        for (int j = 0; j < Chamber.ROUND; j++) {
            made[j] = forming.point(placed.apply(at.get(j)), placed.apply(facing.get(j)).minus(nought));
        }
        return made;
    }
}
