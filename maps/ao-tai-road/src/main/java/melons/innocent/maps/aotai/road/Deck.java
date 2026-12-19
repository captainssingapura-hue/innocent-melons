package melons.innocent.maps.aotai.road;

import melons.innocent.maps.land.Course;
import melons.innocent.maps.land.Plan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoublePredicate;

/**
 * A carriageway against the land it goes over, told at places some ten metres apart, the way it goes.
 *
 * @param name  what it is called
 * @param stops the places
 */
public record Deck(String name, List<Stop> stops) {

    /** How far its height as it is drawn may be from what it is, in metres. */
    private static final double DRAWN = 4;

    /**
     * A place along it, the middle of its lane, in metres.
     *
     * @param gone   how far along it
     * @param x      where it is, east of the map's middle
     * @param z      and north
     * @param up     how high the road is there, over the sea
     * @param ground and the ground right under it
     */
    public record Stop(double gone, double x, double z, double up, double ground) {

        /** How far the road is over the ground: in it, less than nothing. */
        public double over() {
            return up - ground;
        }
    }

    public Deck {
        stops = List.copyOf(stops);
    }

    public double length() {
        return stops.getLast().gone();
    }

    /** How much of it is so far over the ground as {@code asked}, in metres. */
    public double where(final DoublePredicate asked) {
        double all = 0;
        for (int k = 1; k < stops.size(); k++) {
            all += asked.test(stops.get(k).over()) ? stops.get(k).gone() - stops.get(k - 1).gone() : 0;
        }
        return all;
    }

    /** Where it goes. */
    public Course course() {
        return new Course(name, stops.stream().map(stop -> new Course.Point(stop.x(), stop.z())).toList());
    }

    /** How high it goes, to be drawn over the ground along it: by as few heights as tell it. */
    public Plan plan() {
        return new Plan(name, few(0, stops.size() - 1));
    }

    private List<Plan.Level> few(final int first, final int last) {
        final Stop a = stops.get(first);
        final Stop b = stops.get(last);
        int farthest = first;
        double most = DRAWN;
        for (int k = first + 1; k < last; k++) {
            final Stop at = stops.get(k);
            final double off = Math.abs(a.up() + (b.up() - a.up()) * (at.gone() - a.gone()) / (b.gone() - a.gone()) - at
                    .up());
            if (off > most) {
                most = off;
                farthest = k;
            }
        }
        final List<Plan.Level> few = new ArrayList<>(List.of(new Plan.Level(a.gone(), a.up())));
        if (farthest > first) {
            few.addAll(few(first, farthest).stream().skip(1).toList());
            few.addAll(few(farthest, last).stream().skip(1).toList());
        } else {
            few.add(new Plan.Level(b.gone(), b.up()));
        }
        return few;
    }
}
