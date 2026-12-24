package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A tree grown in rings ({@link Whorls}): one trunk, clear for its first stretch and then running on up through the
 * crown, a ring of boughs leaving it at each step; each bough running out nearly level, sagging a little and turning
 * up at its end; side boughs leaving it left and right by turns over its outer part, flat with it, the shorter the
 * nearer its end; and twigs leaving those the same way, tilted up, a tuft of needles round the end of each. So the
 * foliage of a bough is one flat pad, a fan as seen from above, and the bough's inner part is bare.
 *
 * <p>It is grown whole when it is made, its boughs and its tufts together, by the number of the tree: the same habit
 * and number are the same tree.
 */
final class Whorled {

    private static final double FULL = 2 * Math.PI;
    /** Turning on by this much from ring to ring, no bough stands right over the one below it. */
    private static final double GOLDEN = 2.399963;
    /** How thick a bough is where it leaves the trunk, of how long it is; and how thin where it ends. */
    private static final double STOUT = 0.0125;
    private static final double THIN = 0.7;
    /** Beyond what share of a bough its side boughs begin, and how far apart they and their twigs are. */
    private static final double BARE = 0.3;
    private static final double SIDES = 26;
    private static final double TWIGS = 16;
    /** How far a twig is tilted up out of its pad, as a share of the way up; and how long it is. */
    private static final double TILTED = 0.55;
    private static final double TWIG = 26;
    /** How many short boughs close its top. */
    private static final int CLOSING = 3;
    /** How far a tuft's needles reach. */
    private static final double TUFT = 20;
    /** How much deeper in the crown a tuft at a pad's inner end is than one at its outer end, in centimetres. */
    private static final double INNER = 26;

    private final Habit habit;
    private final Whorls whorls;
    private final Random chance;
    private final List<Bough> boughs = new ArrayList<>();
    private final List<Tuft> tufts = new ArrayList<>();
    private int sides;

    Whorled(final Habit habit, final Whorls whorls, final long number) {
        this.habit = habit;
        this.whorls = whorls;
        this.chance = new Random(number);
        grown();
    }

    /** Every bough, the trunk first, each after the bough it forks from. */
    List<Bough> boughs() {
        return List.copyOf(boughs);
    }

    /** The needles at the ends of its twigs. */
    List<Tuft> tufts() {
        return List.copyOf(tufts);
    }

    /** A number between {@code least} and {@code most}, by chance. */
    private double between(final double least, final double most) {
        return least + chance.nextDouble() * (most - least);
    }

    /** The trunk, and then its rings from the lowest up. */
    private void grown() {
        final double crown = habit.step() * (whorls.count() - 1);
        final List<Vec3> points = new ArrayList<>();
        final List<Double> thick = new ArrayList<>();
        final double leans = between(0, FULL);
        final int clear = 4;
        Vec3 at = new Vec3(0, 0, 0);
        Vec3 heading = new Vec3(Math.cos(leans) * habit.wander() / 2, 1, Math.sin(leans) * habit.wander() / 2).unit();
        points.add(at);
        thick.add(habit.trunkThick() * habit.flare());
        for (int piece = 1; piece < clear + whorls.count(); piece++) {
            final double far = piece <= clear ? habit.trunkTall() / clear : habit.step() * between(0.72, 1.28);
            heading = heading.plus(new Vec3(between(-1, 1) * habit.wander(), 0.12, between(-1, 1) * habit.wander()))
                    .unit();
            at = at.plus(heading.times(far));
            points.add(at);
            final double up = Math.max(0, at.y() - habit.trunkTall()) / Math.max(1, crown);
            thick.add(habit.trunkThick() * (piece <= clear ? 1 - 0.12 * piece / clear
                    : 0.88 - 0.72 * Math.min(1, up)));
        }
        boughs.add(new Bough(points, thick, 0, -1));
        for (int ring = 0; ring < whorls.count(); ring++) {
            final double up = whorls.count() == 1 ? 1 : (double) ring / (whorls.count() - 1);
            for (int one = 0; one < whorls.many(); one++) {
                final double round = ring * GOLDEN + (one + between(-0.28, 0.28)) * FULL / whorls.many();
                final double length = whorls.reach(up) * between(0.78, 1.12);
                final Vec3 from = points.get(clear + ring).plus(new Vec3(0, between(-0.2, 0.2) * habit.step(), 0));
                if (chance.nextDouble() >= whorls.lost()) {
                    bough(ring, from, round, length, Math.toRadians(whorls.rises(up) + between(-7, 7)));
                }
            }
        }
        // its leader ends as a few short boughs climbing, which close its top
        for (int one = 0; one < CLOSING; one++) {
            bough(whorls.count(), points.getLast(), (one + between(-0.3, 0.3)) * FULL / CLOSING,
                    whorls.reach(1) * between(0.4, 0.6), Math.toRadians(between(42, 66)));
        }
    }

    /** One bough of ring number {@code ring}, {@code length} long, going {@code round} and rising by {@code rises}. */
    private void bough(final int ring, final Vec3 from, final double round, final double length, final double rises) {
        final int pieces = 9;
        final List<Vec3> points = new ArrayList<>(List.of(from));
        final List<Double> thick = new ArrayList<>();
        final double base = STOUT * length + 0.4;
        thick.add(base);
        Vec3 at = from;
        double way = round;
        for (int piece = 1; piece <= pieces; piece++) {
            final double far = (double) piece / pieces;
            way += between(-1, 1) * habit.wander() * 2;
            // it sags as it runs, and turns up toward the light near its end
            final double climbs = rises - habit.droop() * Math.sin(Math.PI * Math.min(1, far * 1.4))
                    + habit.rising() * Math.max(0, far - 0.55) / 0.45;
            at = at.plus(new Vec3(Math.cos(way) * Math.cos(climbs), Math.sin(climbs), Math.sin(way) * Math.cos(climbs))
                    .times(length / pieces));
            points.add(at);
            thick.add(base + (THIN - base) * Math.pow(far, 0.8));
        }
        final int number = boughs.size();
        final Bough grown = new Bough(points, thick, 1, 0);
        boughs.add(grown);
        int hand = chance.nextBoolean() ? 1 : -1;
        for (double run = BARE * length * between(0.85, 1.15); run < length - 12; run += SIDES * between(0.75, 1.25)) {
            final double left = 1 - run / length;
            side(grown, run / length, number, ring, hand, 34 + 0.42 * length * Math.pow(left, 0.7) * between(0.8, 1.15));
            hand = -hand;
        }
        tuft(points.getLast(), ends(points), 0, sides++, number, ring);
    }

    /** A side bough leaving {@code from} so far along it, to its left or right, with its twigs and their tufts. */
    private void side(final Bough from, final double far, final int parent, final int ring, final int hand,
                      final double length) {
        final Vec3 ahead = along(from, Math.min(1, far + 0.03)).minus(along(from, Math.max(0, far - 0.03))).unit();
        final Vec3 across = new Vec3(0, 1, 0).cross(ahead).unit().times(hand);
        final double turned = Math.toRadians(habit.spread() * between(0.8, 1.2));
        Vec3 heading = ahead.times(Math.cos(turned)).plus(across.times(Math.sin(turned)));
        final int pieces = 4;
        final List<Vec3> points = new ArrayList<>(List.of(along(from, far)));
        final double base = 0.55 + 0.006 * length;
        final List<Double> thick = new ArrayList<>(List.of(base));
        for (int piece = 1; piece <= pieces; piece++) {
            heading = heading.plus(new Vec3(0, 0.07, 0)).plus(ahead.times(0.12))
                    .plus(new Vec3(between(-1, 1), between(-1, 1), between(-1, 1)).times(habit.wander())).unit();
            points.add(points.getLast().plus(heading.times(length / pieces)));
            thick.add(base + (habit.twig() - base) * piece / pieces);
        }
        final int number = boughs.size();
        final Bough grown = new Bough(points, thick, 2, parent);
        boughs.add(grown);
        final int side = sides++;
        final double within = INNER * (1 - far);
        int twigs = hand;
        for (double run = TWIGS * between(0.4, 1); run < length - 8; run += TWIGS * between(0.8, 1.2)) {
            final Vec3 begins = along(grown, run / length);
            final Vec3 on = along(grown, Math.min(1, run / length + 0.05)).minus(begins).unit();
            final Vec3 aside = new Vec3(0, 1, 0).cross(on).unit().times(twigs * between(0.55, 0.9));
            final Vec3 way = on.times(0.75).plus(aside).plus(new Vec3(0, TILTED * between(0.5, 1.5), 0)).unit();
            final Vec3 ends = begins.plus(way.times(TWIG * between(0.7, 1.2)));
            boughs.add(new Bough(List.of(begins, ends), List.of(habit.twig(), habit.twig() * 0.7), 3, number));
            tuft(ends, way, within + 8 * (1 - run / length), side, parent, ring);
            twigs = -twigs;
        }
        tuft(points.getLast(), ends(points), within * 0.6, side, parent, ring);
    }

    /** The needles round a twig's end, pointing on the way it goes and a little up. */
    private void tuft(final Vec3 at, final Vec3 way, final double deep, final int side, final int bough,
                      final int ring) {
        tufts.add(new Tuft(at, way.plus(new Vec3(0, 0.45, 0)).unit(), TUFT * between(0.85, 1.15), deep, side, bough,
                ring));
    }

    /** The way a line of points ends. */
    private Vec3 ends(final List<Vec3> points) {
        return points.getLast().minus(points.get(points.size() - 2)).unit();
    }

    /** The spot so far along {@code bough}, from nothing where it begins to one where it ends. */
    private Vec3 along(final Bough bough, final double far) {
        final double at = Math.clamp(far, 0, 1) * (bough.points().size() - 1);
        final int piece = Math.min((int) at, bough.points().size() - 2);
        return bough.points().get(piece).plus(bough.points().get(piece + 1).minus(bough.points().get(piece))
                .times(at - piece));
    }
}
