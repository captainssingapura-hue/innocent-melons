package melons.innocent.houses.core;

import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * How tiles come out on a roof, from the tile and how it is asked to be laid: columns as nearly so far apart as goes
 * evenly over the roof's width, the outermost covers' edges over its verges; courses as nearly so exposed as goes
 * evenly from the eaves to the ridge; each cover clear of the pans under it and of the pan that laps those; and the
 * row along the ridge clear of both slopes' uppermost covers.
 */
record Tiling(Roofline line, SmallTile tile, Coursing asked, Clay clay) {

    private static final int SETTLED = 40;
    /** How far short of the ridge the uppermost course ends, and how far a cover on the ridge is kept off the rest. */
    private static final double SHORT = 0.5;
    private static final double CLEAR = 0.3;
    private static final double LEANS = 1.1;
    private static final int LOOKED = 400;
    /** How many of the uppermost courses may reach under the row along the ridge. */
    private static final int UPPERMOST = 8;

    Tiled tiled() {
        final Arc arc = new Arc(tile);
        final double span = 2 * (line.wide() - arc.reach());
        int pans = Math.max(1, (int) Math.round(span / asked.apart()));
        while (pans > 1 && span / pans < 2 * arc.reach() + 0.1) {
            pans--;
        }
        final double apart = span / pans;
        if (apart > 2 * tile.wide() - 2) {
            throw new IllegalArgumentException("pans " + apart + " cm apart are too far for a cover " + tile.wide()
                    + " cm wide to lap them both");
        }
        final Courses up = courses(arc, -asked.projects(), line.length() - SHORT);
        if (!(up.tilt() < Math.asin(line.sine()))) {
            throw new IllegalArgumentException("tiles tilted " + Math.toDegrees(up.tilt()) + " degrees back would hold"
                    + " the rain on this roof");
        }
        // a tilted tile's crown leans past its upper end's edges by a little of how high it stands over them
        final Courses along = courses(arc, 0, 2 * line.wide() - (tile.rise() + tile.thick()) * arc.lift()
                / asked.exposed() * LEANS);
        final double covers = arc.rests(apart) + over(up) * arc.lift();
        final Bed front = new Bed(line.eave(), new Spot(1, 0, 0), new Spot(0, line.sine(), -line.cosine()),
                new Spot(0, line.cosine(), line.sine()));
        final Bed back = new Bed(new Spot(0, line.eave().up(), -line.eave().along()), new Spot(-1, 0, 0),
                new Spot(0, line.sine(), line.cosine()), new Spot(0, line.cosine(), -line.sine()));
        final double caps = -arc.inner() * Math.cos(arc.half());
        final Tiled bare = new Tiled(arc, clay, List.of(front, back), ridge(0), pans, apart, up, along, covers, caps);
        return new Tiled(arc, clay, List.of(front, back), ridge(cap(bare) - caps * Math.cos(along.tilt())), pans, apart,
                up, along, covers, caps);
    }

    /** What the row along the ridge is laid on: the level its edges are at, {@code high} over the ridge of the deck. */
    private Bed ridge(final double high) {
        return new Bed(new Spot(-line.wide(), line.ridge() + high, 0), new Spot(0, 0, 1), new Spot(1, 0, 0),
                new Spot(0, 1, 0));
    }

    /** How many courses lie over a tile's upper end: each lifts what must clear them all by one thickness more. */
    private int over(final Courses courses) {
        return (int) Math.ceil(tile.length() / (courses.exposed() * Math.cos(courses.tilt())) - 1e-9) - 1;
    }

    /** The courses from a lower end at {@code first} to an upper end at {@code to}, showing no more than is asked. */
    private Courses courses(final Arc arc, final double first, final double to) {
        // the flatter a tile lies the further it reaches: as many as are enough were each tilted as far as may be
        final double least = tile.length() * Math.cos(Math.asin(Math.min(1, arc.lift() / asked.exposed())));
        final int count = Math.max(2, (int) Math.ceil((to - first - least) / asked.exposed()) + 1);
        double tilt = 0;
        double exposed = asked.exposed();
        // how much shows goes by how far they tilt, and that by how much shows
        for (int turn = 0; turn < SETTLED; turn++) {
            exposed = (to - first - tile.length() * Math.cos(tilt)) / (count - 1);
            if (!(exposed > 2 * arc.lift())) {
                throw new IllegalArgumentException("tiles that show " + exposed + " cm would stand on end");
            }
            tilt = Math.asin(arc.lift() / exposed);
        }
        return new Courses(count, exposed, tilt, first);
    }

    /** How high over the deck's ridge the middle of the arc of a cover along it is, clear of the slopes' covers. */
    private double cap(final Tiled bare) {
        final Arc arc = bare.arc();
        final double foot = line.ridge();
        // tilted, a tile stands that much less high over any spot
        final double less = Math.cos(bare.along().tilt());
        double middle = -Double.MAX_VALUE;
        for (int course = Math.max(0, bare.up().count() - UPPERMOST); course < bare.up().count(); course++) {
            final LaidTile cover = bare.cover(0, 0, course);
            for (int step = 0; step <= LOOKED; step++) {
                final Spot top = cover.at(0, tile.length() * step / LOOKED, tile.thick());
                final double out = Math.abs(top.along());
                if (out < tile.wide() / 2) {
                    middle = Math.max(middle, top.up() - foot - less * Math.sqrt(arc.inner() * arc.inner() - out
                            * out));
                } else if (out < arc.reach() + CLEAR) {
                    middle = Math.max(middle, top.up() - foot - less * out / Math.tan(arc.half()));
                }
            }
        }
        return middle + CLEAR;
    }
}
