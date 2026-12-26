package melons.innocent.ropeways.station;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Hollow;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * A station made from its sizes alone, all in its own frame. Its floor is the ground's own level. In it the bay: one
 * empty room sunk under the floor for everything that hangs from the rope, as wide as both of the rope's sides and
 * what passes on them, running from the open front back to a round end behind the wheel, floored dark. Round it the
 * platform, a way each side and behind, which riders step from, coming in to the bay's round end as a true curve. Steel posts along each side bear a flat roof; the
 * sides are solid to the waist and glass above; the back has a wide way in, with no step; the front is open, for the
 * line; and over the wheel, hung from the roof, is the housing of the drive or of the carriage that keeps the rope
 * taut. It bears on its posts' feet, and wants the bay's room dug under its foot.
 *
 * @param is the station's sizes
 */
public record HallMade(Hall is) {

    private static final double POST = 30;
    private static final double WALL = 18;
    private static final double WAIST = 110;
    private static final double ROOF = 35;
    private static final double DOOR = 420;
    private static final double BED = 20;
    /**
     * How far over its foot the platform's top is: a slab's lip over the ground its groundwork levels, which lies at
     * its foot's own height; at the very same height the two flash through each other as they are drawn.
     */
    private static final double TOP = 4;
    private static final double BEYOND = 300;
    /** How many pieces a quarter of the bay's round end is drawn and met in. */
    private static final int ROUND = 16;

    private Panel box(final double x0, final double x1, final double y0, final double y1, final double z0,
                      final double z1, final Cover cover) {
        return new Panel(new Bounds(new Spot(Math.min(x0, x1), y0, Math.min(z0, z1)), new Spot(Math.max(x0, x1), y1,
                Math.max(z0, z1))), cover);
    }

    /** Where the middle of the bay's round end is, along. */
    private double centre() {
        return is.hub() - is.turn();
    }

    private double back() {
        return -is.length() / 2;
    }

    private double front() {
        return is.length() / 2;
    }

    /** How its lines lie: its two sides, its two ends, its floor and its eaves. */
    public Skeleton skeleton() {
        return new Skeleton(List.of(-is.half(), is.half()), List.of(back(), front()), List.of(0.0, is.eaves()),
                new Bounds(new Spot(0, 0, 0), new Spot(0, 0, 0)));
    }

    /** Where a post stands along a side: the {@code post}th of them from the back. */
    private double post(final int post) {
        return back() + (is.length() - POST) * post / bays();
    }

    private int bays() {
        return Math.max(2, (int) Math.round(is.length() / 600));
    }

    /** Where it bears: under the foot of each post. */
    public Bearings bears() {
        final List<Bounds> feet = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post <= bays(); post++) {
                final double x = side * (is.half() - POST / 2);
                feet.add(new Bounds(new Spot(x - POST / 2, -30, post(post)), new Spot(x + POST / 2, 0, post(post)
                        + POST)));
            }
        }
        return new Bearings(feet);
    }

    /** The room it wants empty under its foot: the bay, and a little way on before its front where the line leaves. */
    public Hollow hollow() {
        return new Hollow(new Bounds(new Spot(-is.bay(), -is.deep() - BED, centre() - is.bay()), new Spot(is.bay(), 0,
                front() + BEYOND)));
    }

    /** Its pieces. */
    public Faces faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final Cover steel = new Cover(new Materials.BrushedSteel());
        final Cover dark = new Cover(new Materials.Gunmetal());
        final Cover glass = new Cover(new Materials.Glass());
        final double half = is.half();
        final double bay = is.bay();
        final double hub = is.hub();
        final double low = -Math.max(is.deep() + BED, is.under() + 30);
        final List<Panel> all = new ArrayList<>();
        // the bay's bed, dark; and round the bay the platform, solid down past the bay's depth
        all.add(box(-bay, bay, -is.deep() - BED, -is.deep(), centre() - bay, front() + BEYOND, new Cover(
                new Materials.Asphalt())));
        for (final int side : new int[] {-1, 1}) {
            all.add(box(side * bay, side * half, low, TOP, back(), front(), concrete));
        }
        all.add(box(-bay, bay, low, TOP, back(), centre() - bay, concrete));
        final double eaves = is.eaves();
        for (final int side : new int[] {-1, 1}) {
            final double wall = side * (half - WALL);
            for (int post = 0; post <= bays(); post++) {
                all.add(box(side * (half - POST), side * half, 0, eaves, post(post), post(post) + POST, dark));
            }
            all.add(box(wall, side * half, 0, WAIST, back(), front(), steel));
            all.add(box(wall + side * 6, side * half - side * 6, WAIST, eaves, back() + POST, front() - POST, glass));
        }
        // the back wall, with a way in at its middle, level with the ground outside
        all.add(box(-half, -DOOR / 2, 0, eaves, back(), back() + WALL, steel));
        all.add(box(DOOR / 2, half, 0, eaves, back(), back() + WALL, steel));
        all.add(box(-DOOR / 2, DOOR / 2, 260, eaves, back(), back() + WALL, steel));
        all.add(box(-half - 60, half + 60, eaves, eaves + ROOF, back() - 60, front() + 150, steel));
        // over the wheel, hung from the roof: the drive, or the carriage that keeps the rope taut
        final double housed = is.drives() ? 170 : 110;
        all.add(box(-housed, housed, is.rope() + 60, eaves, hub - housed, hub + housed * (is.drives() ? 1.6 : 1),
                dark));
        return new Faces(all, List.of(new Sheet(curved(), concrete)));
    }

    private double low() {
        return -Math.max(is.deep() + BED, is.under() + 30);
    }

    /** A spot of the bay's round end: so far round from its {@code side} toward its back, at a height. */
    private Spot round(final int side, final int step, final double high) {
        final double turned = Math.PI / 2 * step / ROUND;
        return new Spot(side * is.bay() * Math.cos(turned), high, centre() - is.bay() * Math.sin(turned));
    }

    /** The corner of the platform a side's wedges come in from: beside the bay, behind the wheel. */
    private Spot corner(final int side, final double high) {
        return new Spot(side * is.bay(), high, centre() - is.bay());
    }

    /**
     * The bay's round end as it is seen: its wall, facing the hub all the way round so that it is lit as one curve,
     * and the platform's top between that and the corner behind it, each side.
     */
    private List<Patch> curved() {
        final List<Patch> all = new ArrayList<>();
        final Spot up = new Spot(0, 1, 0);
        for (final int side : new int[] {-1, 1}) {
            for (int step = 0; step < ROUND; step++) {
                final Spot from = round(side, step, TOP);
                final Spot to = round(side, step + 1, TOP);
                final Spot facingFrom = new Spot(0, 0, centre()).minus(from).unit();
                final Spot facingTo = new Spot(0, 0, centre()).minus(to).unit();
                all.add(new Patch(List.of(round(side, step, -is.deep()), round(side, step + 1, -is.deep()), to, from),
                        List.of(facingFrom, facingTo, facingTo, facingFrom)));
                all.add(new Patch(List.of(corner(side, TOP), from, to, to), List.of(up, up, up, up)));
            }
        }
        return all;
    }

    /** Its own shape: its boxes, and the wedges of platform that come in to the bay's round end. */
    public HallSolid solid() {
        final List<List<List<Spot>>> wedges = new ArrayList<>();
        final double low = low();
        for (final int side : new int[] {-1, 1}) {
            for (int step = 0; step < ROUND; step++) {
                final List<Spot> top = List.of(corner(side, TOP), round(side, step, TOP), round(side, step + 1,
                        TOP));
                final List<Spot> foot = List.of(corner(side, low), round(side, step, low), round(side, step + 1,
                        low));
                wedges.add(List.of(top, foot, List.of(top.get(0), top.get(1), foot.get(1), foot.get(0)), List.of(
                        top.get(1), top.get(2), foot.get(2), foot.get(1)), List.of(top.get(2), top.get(0), foot.get(0),
                                foot.get(2))));
            }
        }
        return new HallSolid(faces().panels().stream().map(Panel::box).toList(), wedges);
    }
}
