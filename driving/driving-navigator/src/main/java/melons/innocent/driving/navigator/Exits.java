package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Road;

import java.util.List;
import java.util.function.Predicate;

/**
 * Which exit off a roundabout a route takes: counted arm by arm round each of its junctions the way traffic goes round,
 * from the arm it comes in by to the one it goes out by, each arm a road leaves by that does not go on round being an
 * exit; the one taken the last.
 *
 * @param layout the roads
 * @param circle whether a road, by name, goes on round from one of the roundabout's junctions to the next
 */
record Exits(Layout layout, Predicate<String> circle) implements Scalar {

    /** Which exit {@code route} takes, coming in by its {@code k}th leg and going out by its {@code out}th. */
    int taken(final Route route, final int k, final int out) {
        final List<Leg> legs = route.legs();
        // round with the clock, as arms are listed, or against it
        final double turned = layout.lines().get(legs.get(k + 1).road()).road().turned(layout.lines().get(legs
                .get(k + 1).road()).road().length());
        final int step = turned > 0 ? 1 : -1;
        int exits = 0;
        for (int j = k; j < out; j++) {
            final Junction junction = layout.network().junction(route.via().get(j)).orElseThrow();
            final int from = arm(junction, layout.network().road(legs.get(j).road()).orElseThrow().finish());
            final int to = arm(junction, layout.network().road(legs.get(j + 1).road()).orElseThrow().start());
            final int count = junction.arms().size();
            for (int a = Math.floorMod(from + step, count); a != to && a != from; a = Math.floorMod(a + step, count)) {
                exits += exit(junction, junction.arms().get(a)) ? 1 : 0;
            }
        }
        return exits + 1;
    }

    /** Which of {@code junction}'s arms {@code end} is at. */
    private int arm(final Junction junction, final End end) {
        final String mouth = ((End.Gate) end).gate();
        return junction.arms().indexOf(junction.arm(mouth).orElseThrow());
    }

    /** Whether a road leaves {@code junction} by {@code arm} that does not go on round. */
    private boolean exit(final Junction junction, final Arm arm) {
        final List<String> mouths = arm.mouths().stream().map(Mouth::name).toList();
        return layout.network().roads().stream().filter(road -> road.start() instanceof End.Gate gate && gate.piece()
                .equals(junction.name()) && mouths.contains(gate.gate())).map(Road::name).anyMatch(circle.negate());
    }
}
