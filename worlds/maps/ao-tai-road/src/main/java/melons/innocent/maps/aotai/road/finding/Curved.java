package melons.innocent.maps.aotai.road.finding;

import java.util.ArrayList;
import java.util.List;

/**
 * A line by corners, gone round each as widely as there is room for, near enough: what its curves are eased by is not
 * drawn, only allowed for. In metres.
 *
 * @param places its corners, and its two ends
 * @param eases  how long a curve is eased, into it and out of it alike, times how far round it goes
 */
record Curved(List<Place> places, double eases) {

    /** Of each straight, how much the curves at its two ends may take. */
    private static final double SHARE = 0.49;
    /** How much wider than its easing must have it a bend is made. */
    private static final double EASY = 1.05;
    /** How much of the room there is it is to need at the most. */
    private static final double SPARE = 0.96;
    private static final double WIDEST = 100_000;
    private static final double APART = 20;

    /** A place on the map. */
    record Place(double x, double z) {

        double far(final Place other) {
            return Math.hypot(other.x - x, other.z - z);
        }

        Place toward(final Place other, final double metres) {
            final double share = metres / Math.max(far(other), 1e-6);
            return new Place(x + share * (other.x - x), z + share * (other.z - z));
        }
    }

    /** A place along it, and how far along that is. */
    record Gone(Place at, double along) {
    }

    Curved {
        places = List.copyOf(places);
    }

    /** How far it turns at its {@code k}th place, in radians. */
    double turned(final int k) {
        final Place a = places.get(k - 1);
        final Place b = places.get(k);
        final Place c = places.get(k + 1);
        return Math.abs(Math.IEEEremainder(Math.atan2(c.x() - b.x(), c.z() - b.z()) - Math.atan2(b.x() - a.x(), b.z()
                - a.z()), 2 * Math.PI));
    }

    /** How far round it goes there. */
    double round(final int k) {
        final double room = SHARE * Math.min(places.get(k - 1).far(places.get(k)), places.get(k).far(places.get(k +
                1)));
        final double half = Math.tan(Math.max(1e-6, turned(k) / 2));
        // it takes its arc's share and half its easing, that being the shorter the wider it goes
        final double left = room * room - 2 * eases * half;
        return left < 0 ? 1 : Math.min(WIDEST, (room + Math.sqrt(left)) / (2 * half));
    }

    /**
     * How many metres more of straight there would have to be beside it there for it to go round {@code tightest} at
     * the least, and for its easing in and out to turn no more than all of it.
     */
    double lacks(final int k, final double tightest) {
        final double turned = Math.max(1e-6, turned(k));
        final double round = Math.max(tightest, EASY * Math.sqrt(eases / turned));
        final double room = SHARE * Math.min(places.get(k - 1).far(places.get(k)), places.get(k).far(places.get(k +
                1)));
        return Math.max(0, round * Math.tan(turned / 2) + eases / (2 * round) - SPARE * room);
    }

    /** Places some 20 m apart along it, from its beginning to its end. */
    List<Gone> gone() {
        final List<Gone> gone = new ArrayList<>(List.of(new Gone(places.getFirst(), 0)));
        for (int k = 1; k < places.size() - 1; k++) {
            final Place corner = places.get(k);
            final double taken = Math.min(round(k) * Math.tan(turned(k) / 2), SHARE * Math.min(places.get(k -
                    1).far(corner), corner.far(places.get(k + 1))));
            final Place in = corner.toward(places.get(k - 1), taken);
            final Place out = corner.toward(places.get(k + 1), taken);
            on(gone, in);
            // between the two straights as a parabola is, that lies as good as on so slight an arc
            final int parts = Math.max(1, (int) (round(k) * turned(k) / APART));
            for (int j = 1; j <= parts; j++) {
                final double t = (double) j / parts;
                final double a = (1 - t) * (1 - t);
                final double b = 2 * t * (1 - t);
                final double c = t * t;
                on(gone, new Place(a * in.x() + b * corner.x() + c * out.x(), a * in.z() + b * corner.z() + c * out
                        .z()));
            }
        }
        on(gone, places.getLast());
        return gone;
    }

    private void on(final List<Gone> gone, final Place to) {
        final Gone last = gone.getLast();
        final double far = last.at().far(to);
        final int parts = (int) Math.ceil(far / APART);
        for (int j = 1; j <= parts; j++) {
            gone.add(new Gone(last.at().toward(to, far * j / parts), last.along() + far * j / parts));
        }
    }
}
