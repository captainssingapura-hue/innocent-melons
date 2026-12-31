package melons.innocent.grounds.real;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.function.DoubleBinaryOperator;

/**
 * The running water of a real place as sheets to be drawn: each river and stream the map has, taken as a draft of
 * where it runs and then laid in our own land. A line is walked a few metres at a time; at each step the lowest ground
 * near, square to the line, is where the water is put, since the map's line lies on a hillside of ours for a tenth of
 * its length; the way it then runs is evened. Its top is a little over that ground, level across, and going up the
 * line it fills a hollow of ours no deeper than a small figure before it follows the land again. How wide and how deep
 * it is goes by what the map calls it, the map saying neither: rough figures. No bed is cut and nothing flows: a
 * first sight of the streams, not their model.
 *
 * @param place the place
 * @param all   the waters that run there
 */
record Streams(Place place, List<RunningWater> all) {

    /** How far apart a line is walked, how far to either side the lowest ground is looked for, and how finely. */
    private static final double STEP = 800;
    private static final double REACH = 6_000;
    private static final double TRIED = 500;
    /** How much a spot further off must be lower to be chosen, for each centimetre off. */
    private static final double STAYS = 0.02;
    /** How far over the ground the water's top is, and how deep a hollow it fills before it follows the land. */
    private static final double LIFT = 15;
    private static final double FILLS = 150;
    /** How many steps of a line are one sheet. */
    private static final int RUN = 1_000;

    /**
     * The streams, each where {@code high} says the land is, in centimetres from the land's middle and its base. They
     * take long on a large place, and are given up where the thread that works them out is told to stop.
     */
    List<Still.Lying> waters(final DoubleBinaryOperator high) {
        final List<Still.Lying> waters = new ArrayList<>();
        for (final RunningWater water : all) {
            for (final List<Spot> run : runs(water)) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new CancellationException("the streams of " + place.name() + " are not wanted any more");
                }
                waters.addAll(laid(settled(run, high), water.runs()));
            }
        }
        return waters;
    }

    /** Half the width a water is taken to have, by what it runs as, in centimetres. */
    double half(final RunningWater.Runs as) {
        return switch (as) {
            case RIVER -> 400;
            case STREAM -> 120;
            case DITCH -> 80;
        };
    }

    /** How deep its middle is taken to be. */
    double deep(final RunningWater.Runs as) {
        return as == RunningWater.Runs.RIVER ? 150 : 50;
    }

    /** A water's line within the place, a point every step, in as many runs as it leaves and enters the place. */
    private List<List<Spot>> runs(final RunningWater water) {
        final List<List<Spot>> runs = new ArrayList<>();
        List<Spot> run = new ArrayList<>();
        Spot before = null;
        double owed = 0;
        for (final Location at : water.line()) {
            final Spot here = new Spot((at.east() - place.east()) * place.eastward() * 100, 0, (at.north() - place
                    .north()) * place.northward() * 100);
            final boolean within = Math.abs(here.across()) < place.wide() * 50 - REACH && Math.abs(here.along())
                    < place.deep() * 50 - REACH;
            if (!within || before == null) {
                if (run.size() > 1) {
                    runs.add(run);
                }
                run = new ArrayList<>();
                owed = 0;
            } else {
                final double length = Math.hypot(here.across() - before.across(), here.along() - before.along());
                double gone = owed;
                for (; gone < length; gone += STEP) {
                    run.add(before.plus(here.minus(before).times(gone / length)));
                }
                owed = gone - length;
            }
            before = within ? here : null;
        }
        if (run.size() > 1) {
            runs.add(run);
        }
        return runs;
    }

    /** A run moved onto the lowest ground near it, evened, each point at the land's height there. */
    private List<Spot> settled(final List<Spot> run, final DoubleBinaryOperator high) {
        final double[] off = new double[run.size()];
        final Spot[] aside = new Spot[run.size()];
        for (int at = 0; at < run.size(); at++) {
            final Spot along = run.get(Math.min(run.size() - 1, at + 1)).minus(run.get(Math.max(0, at - 1)));
            final double length = Math.max(1e-9, Math.hypot(along.across(), along.along()));
            aside[at] = new Spot(along.along() / length, 0, -along.across() / length);
            double best = Double.MAX_VALUE;
            for (double tried = -REACH; tried <= REACH; tried += TRIED) {
                final Spot there = run.get(at).plus(aside[at].times(tried));
                final double found = high.applyAsDouble(there.across(), there.along()) + STAYS * Math.abs(tried);
                if (found < best) {
                    best = found;
                    off[at] = tried;
                }
            }
        }
        final double[] evened = evened(evened(off));
        final List<Spot> settled = new ArrayList<>();
        for (int at = 0; at < run.size(); at++) {
            final Spot there = run.get(at).plus(aside[at].times(evened[at]));
            settled.add(new Spot(there.across(), high.applyAsDouble(there.across(), there.along()), there.along()));
        }
        return settled;
    }

    /** Each figure as the mean of itself and the four before and after it. */
    private double[] evened(final double[] figures) {
        final double[] evened = new double[figures.length];
        for (int at = 0; at < figures.length; at++) {
            double sum = 0;
            int count = 0;
            for (int near = Math.max(0, at - 4); near <= Math.min(figures.length - 1, at + 4); near++) {
                sum += figures[near];
                count++;
            }
            evened[at] = sum / count;
        }
        return evened;
    }

    /** A settled run as sheets: its top worked out from its lower end up, then two strips of pieces either side. */
    private List<Still.Lying> laid(final List<Spot> run, final RunningWater.Runs as) {
        final double[] top = new double[run.size()];
        for (int at = run.size() - 1; at >= 0; at--) {
            final double own = run.get(at).up() + LIFT;
            top[at] = at == run.size() - 1 ? own : Math.max(own, Math.min(top[at + 1], own + FILLS));
        }
        final List<Still.Lying> laid = new ArrayList<>();
        for (int from = 0; from + 1 < run.size(); from += RUN) {
            final List<Still.Wet> pieces = new ArrayList<>();
            for (int at = from; at < Math.min(run.size() - 1, from + RUN); at++) {
                for (final double side : new double[] {-half(as), half(as)}) {
                    pieces.add(new Still.Wet(List.of(edge(run, top, at, side), edge(run, top, at, 0), edge(run, top,
                            at + 1, 0), edge(run, top, at + 1, side)), List.of(0.0, deep(as), deep(as), 0.0)));
                }
            }
            laid.add(new Still.Lying(edge(run, top, from, 0), pieces));
        }
        return laid;
    }

    /** A point of a run's top, so far to its side, square to the way it runs there. */
    private Spot edge(final List<Spot> run, final double[] top, final int at, final double side) {
        final Spot along = run.get(Math.min(run.size() - 1, at + 1)).minus(run.get(Math.max(0, at - 1)));
        final double length = Math.max(1e-9, Math.hypot(along.across(), along.along()));
        return new Spot(run.get(at).across() + side * along.along() / length, top[at], run.get(at).along() - side
                * along.across() / length);
    }
}
