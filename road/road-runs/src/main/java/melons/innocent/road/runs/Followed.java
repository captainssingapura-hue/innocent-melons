package melons.innocent.road.runs;

import java.util.ArrayList;
import java.util.List;

/**
 * A run specified as it follows the natural terrain: where its middle goes on the map and how wide it is, place by
 * place, and nothing of its heights or its grade, which are the land's own wherever it lies. Where a road is designed
 * to a grade and the land made to fit it, a run is found on a hillside and kept as it falls.
 *
 * @param name  what it is called
 * @param along its places, from its top to its foot
 */
public record Followed(String name, List<At> along) {

    /**
     * One place of it.
     *
     * @param east  its middle, so far east of the place's middle, in metres
     * @param north and north
     * @param wide  how wide it is there
     * @param edged whether both its edges are its own there: not, where it opens out into wider ground or meets
     *              another run, and no fence belongs
     */
    public record At(double east, double north, double wide, boolean edged) {
    }

    public Followed {
        along = List.copyOf(along);
        if (along.size() < 2) {
            throw new IllegalArgumentException("a run goes from one place to another: " + name);
        }
    }

    /** How long it is, seen from above, in metres. */
    public double length() {
        double length = 0;
        for (int at = 1; at < along.size(); at++) {
            length += Math.hypot(along.get(at).east() - along.get(at - 1).east(), along.get(at).north() - along.get(
                    at - 1).north());
        }
        return length;
    }

    /** Which way its left is at a place, east and north, as a unit: square to the way it goes there. */
    public double[] left(final int at) {
        final At before = along.get(Math.max(0, at - 1));
        final At after = along.get(Math.min(along.size() - 1, at + 1));
        final double length = Math.max(1e-9, Math.hypot(after.east() - before.east(), after.north() - before
                .north()));
        return new double[] {-(after.north() - before.north()) / length, (after.east() - before.east()) / length};
    }

    /**
     * The same run evened: each place's middle and width taken with those of so many places to each side, so many
     * times over, so its line bends gently and its edges do not step in and out.
     */
    public Followed evened(final int out, final int times) {
        List<At> now = along;
        for (int pass = 0; pass < times; pass++) {
            final List<At> next = new ArrayList<>();
            for (int at = 0; at < now.size(); at++) {
                double east = 0;
                double north = 0;
                double wide = 0;
                int all = 0;
                for (int near = Math.max(0, at - out); near <= Math.min(now.size() - 1, at + out); near++) {
                    east += now.get(near).east();
                    north += now.get(near).north();
                    wide += now.get(near).wide();
                    all++;
                }
                next.add(new At(east / all, north / all, wide / all, now.get(at).edged()));
            }
            now = next;
        }
        return new Followed(name, now);
    }
}
