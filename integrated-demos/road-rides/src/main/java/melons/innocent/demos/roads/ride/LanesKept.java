package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Way;

/**
 * By which lane each section of a way is gone: told from the last back to the first, each as the next one wants it, so
 * whoever is to leave a road is in the lane for that before; and by the rightmost, where nothing wants another.
 *
 * @param map    the roads
 * @param course the sections gone through
 */
record LanesKept(MapWorks map, MapWorks.Course course) {

    List<Way> ways() {
        final List<Way> ways = new ArrayList<>();
        int lane = Integer.MAX_VALUE;
        for (final MapWorks.Course.Step step : course.steps().reversed()) {
            final int wanted = lane;
            final Way way = map.works().get(step.section()).ways().stream().filter(one -> one.comes().equals(step
                    .comes()) && one.goes().equals(step.goes())).min(Comparator.<Way>comparingInt(one -> Math.abs(one
                            .out() - wanted)).thenComparing(Comparator.comparingInt(Way::in).reversed())).orElseThrow(
                                    () -> new IllegalArgumentException("no way through " + step));
            lane = way.in();
            ways.add(way);
        }
        return ways.reversed();
    }
}
