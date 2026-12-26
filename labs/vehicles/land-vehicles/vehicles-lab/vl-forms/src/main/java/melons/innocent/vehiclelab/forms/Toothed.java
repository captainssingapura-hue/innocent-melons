package melons.innocent.vehiclelab.forms;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The toothed rim of a gear, so that two cut alike roll on one another: each tooth's sides the curve a taut string's
 * end draws as it comes off a drum, pressed on at 20 degrees where the two gears' pitch rounds touch. Its teeth run
 * straight along it, or lean round it as they go. Inside it is a round bore; what fills that is made apart.
 *
 * @param teeth  how many teeth
 * @param module how far across its pitch round is for each tooth, seen along its axis
 * @param lean   how far round its pitch round a tooth goes for each step along, the way {@code u} turns to {@code v}
 * @param slack  how much thinner a tooth is than half of what it has, so two do not bind
 * @param bore   how far round its bore is
 * @param round  how many flat sides that is round in
 */
public record Toothed(int teeth, double module, double lean, double slack, double bore, int round) {

    private static final double PRESSED = Math.toRadians(20);
    /** How far a tooth stands over the pitch round and goes under it, in modules; how wide a corner its foot has. */
    private static final double OVER = 1;
    private static final double UNDER = 1.25;
    private static final double CORNER = 0.15;
    /** The fewest teeth that still stand on something; of fewer than 17 the feet are really cut away a little. */
    private static final int FEWEST = 10;
    /** How far a leaning tooth turns, at most, in one straight piece. */
    private static final double PIECE = 0.06;

    public Toothed {
        if (teeth < FEWEST || module <= 0 || bore <= 0 || bore >= (teeth - 2 * UNDER) * module / 2 || slack < 0) {
            throw new IllegalArgumentException(teeth + " teeth of " + module + " round a bore of " + bore);
        }
    }

    /** How far from its middle it rolls on another. */
    public double pitch() {
        return teeth * module / 2;
    }

    /** How far from its middle its teeth reach. */
    public double tip() {
        return pitch() + OVER * module;
    }

    /** How far from its middle the bottom between two teeth is. */
    public double root() {
        return pitch() - UNDER * module;
    }

    /**
     * It, about the line through {@code datum} square to {@code u} and {@code v}, from {@code from} to {@code to}
     * along that, a tooth's middle {@code turned} round from {@code u} toward {@code v} where the line is at nought.
     */
    public Mesh mesh(final Vec3 datum, final Vec3 u, final Vec3 v, final double from, final double to,
                     final double turned) {
        final Forming forming = new Forming(datum);
        final Vec3 way = u.cross(v).unit();
        final List<Polar> outline = outline();
        final int pieces = Math.max(1, (int) Math.ceil(Math.abs(lean) * (to - from) / pitch() / PIECE));
        for (int p = 0; p < pieces; p++) {
            final double a = from + (to - from) * p / pieces;
            final double b = from + (to - from) * (p + 1) / pieces;
            sides(forming, outline, new End(datum.plus(way.times(a)), u, v, turned + a * lean / pitch()),
                    new End(datum.plus(way.times(b)), u, v, turned + b * lean / pitch()));
        }
        face(forming, outline, new End(datum.plus(way.times(from)), u, v, turned + from * lean / pitch()),
                way.times(-1));
        face(forming, outline, new End(datum.plus(way.times(to)), u, v, turned + to * lean / pitch()), way);
        bored(forming, new End(datum.plus(way.times(from)), u, v, 0), new End(datum.plus(way.times(to)), u, v, 0));
        return forming.formed();
    }

    /** A place so far round and so far out. */
    private record Polar(double turn, double out) {
    }

    /** One end of it, or of a piece of it, turned so far. */
    private record End(Vec3 middle, Vec3 u, Vec3 v, double turned) {
        Vec3 way(final double turn) {
            return u.times(Math.cos(turned + turn)).plus(v.times(Math.sin(turned + turn)));
        }

        Vec3 at(final Polar spot) {
            return middle.plus(way(spot.turn()).times(spot.out()));
        }
    }

    /** Its outline, always on round to the left. */
    private List<Polar> outline() {
        final double low = Math.max(pitch() * Math.cos(PRESSED), root() + CORNER * module);
        final List<Polar> right = List.of(new Polar(half(low) + CORNER * module / pitch(), root()),
                new Polar(half(low), low), new Polar(half(pitch()), pitch()),
                new Polar(half((pitch() + tip()) / 2), (pitch() + tip()) / 2), new Polar(half(tip()), tip()));
        final List<Polar> all = new ArrayList<>();
        for (int k = 0; k < teeth; k++) {
            final double middle = 2 * Math.PI * k / teeth;
            right.forEach(s -> all.add(new Polar(middle - s.turn(), s.out())));
            right.reversed().forEach(s -> all.add(new Polar(middle + s.turn(), s.out())));
        }
        return all;
    }

    /** How far round half a tooth is, {@code out} from the gear's middle. */
    private double half(final double out) {
        final double base = Math.min(1, pitch() * Math.cos(PRESSED) / out);
        return Math.PI / (2 * teeth) - slack / (2 * pitch()) + rolled(PRESSED) - rolled(Math.acos(base));
    }

    private double rolled(final double angle) {
        return Math.tan(angle) - angle;
    }

    private void sides(final Forming forming, final List<Polar> outline, final End a, final End b) {
        for (int k = 0; k < outline.size(); k++) {
            final Polar here = outline.get(k);
            final Polar next = outline.get((k + 1) % outline.size());
            final Vec3 along = b.middle().minus(a.middle());
            final Vec3 outA = a.at(next).minus(a.at(here)).cross(along).unit();
            final Vec3 outB = b.at(next).minus(b.at(here)).cross(along).unit();
            final int p = forming.point(a.at(here), outA);
            final int q = forming.point(a.at(next), outA);
            final int r = forming.point(b.at(next), outB);
            final int s = forming.point(b.at(here), outB);
            forming.faced(p, q, r);
            forming.faced(p, r, s);
        }
    }

    /** One of its two faces: each tooth, across from side to side, and what they stand on, round to its bore. */
    private void face(final Forming forming, final List<Polar> outline, final End end, final Vec3 out) {
        final int each = outline.size() / teeth;
        final List<Polar> feet = new ArrayList<>();
        for (int k = 0; k < teeth; k++) {
            final List<Polar> tooth = outline.subList(k * each, (k + 1) * each);
            feet.add(tooth.getFirst());
            feet.add(tooth.getLast());
            for (int i = 0; i + 1 < each / 2; i++) {
                final int p = forming.point(end.at(tooth.get(i)), out);
                final int q = forming.point(end.at(tooth.get(i + 1)), out);
                final int r = forming.point(end.at(tooth.get(each - 2 - i)), out);
                final int s = forming.point(end.at(tooth.get(each - 1 - i)), out);
                forming.faced(p, q, r);
                forming.faced(p, r, s);
            }
        }
        ring(forming, feet, end, out);
    }

    /** From the teeth's {@code feet} in to the bore, going round: on to the next foot, or on round the bore. */
    private void ring(final Forming forming, final List<Polar> feet, final End end, final Vec3 out) {
        final double each = 2 * Math.PI / round;
        final int first = (int) Math.floor((end.turned() + feet.getFirst().turn()) / each);
        final End still = new End(end.middle(), end.u(), end.v(), 0);
        int i = 0;
        int j = 0;
        while (i < feet.size() || j < round) {
            final int foot = forming.point(end.at(feet.get(i % feet.size())), out);
            final int inner = forming.point(still.at(new Polar((first + j) * each, bore)), out);
            final double next = feet.get((i + 1) % feet.size()).turn() + 2 * Math.PI * ((i + 1) / feet.size());
            if (j == round || i < feet.size() && next + end.turned() <= (first + j + 1) * each) {
                i++;
                forming.faced(foot, forming.point(end.at(feet.get(i % feet.size())), out), inner);
            } else {
                j++;
                forming.faced(foot, forming.point(still.at(new Polar((first + j) * each, bore)), out), inner);
            }
        }
    }

    private void bored(final Forming forming, final End a, final End b) {
        for (int k = 0; k < round; k++) {
            final Polar here = new Polar(2 * Math.PI * k / round, bore);
            final Polar next = new Polar(2 * Math.PI * ((k + 1) % round) / round, bore);
            final Vec3 inHere = a.way(here.turn()).times(-1);
            final Vec3 inNext = a.way(next.turn()).times(-1);
            final int p = forming.point(a.at(here), inHere);
            final int q = forming.point(a.at(next), inNext);
            final int r = forming.point(b.at(next), inNext);
            final int s = forming.point(b.at(here), inHere);
            forming.faced(p, q, r);
            forming.faced(p, r, s);
        }
    }
}
