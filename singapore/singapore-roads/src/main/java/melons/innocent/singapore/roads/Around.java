package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Part of a network: every road that comes within {@code reach} of a place, all of each, with those it starts from,
 * and the forks and crossings there are among them. A road that ended on one left out ends free. In centimetres.
 *
 * @param x     where, across
 * @param z     and along
 * @param reach how far round it
 */
public record Around(double x, double z, double reach) implements StatelessFunctionalObject {

    /** How far apart a road is looked at. */
    private static final double STEP = 2_000;

    /** That part of what {@code layout} has laid out. */
    public Network of(final Layout layout) {
        final Network whole = layout.network();
        final Set<String> names = new LinkedHashSet<>();
        for (final Road road : whole.roads()) {
            if (near(layout.lines().get(road.name()))) {
                chained(whole, road, names);
            }
        }
        final List<Fork> forks = whole.forks().stream().filter(fork -> names.contains(fork.road())
                && whole.at(fork.name(), Fork.GATE).filter(road -> names.contains(road.name())).isPresent()).toList();
        return new Network(whole.governed(), whole.roads().stream().filter(road -> names.contains(road.name()))
                .map(road -> ended(road, forks)).toList(), List.of(), forks, whole.separations().stream()
                .filter(crossing -> names.contains(crossing.upper()) && names.contains(crossing.lower())).toList(),
                List.of());
    }

    private boolean near(final Alignment line) {
        for (double s = 0; s <= line.road().length(); s += STEP) {
            final Pose at = line.at(s);
            if (Math.hypot(at.x() - x, at.z() - z) < reach) {
                return true;
            }
        }
        return false;
    }

    /** {@code road} and every road its start hangs from, taken. */
    private void chained(final Network whole, final Road road, final Set<String> names) {
        if (names.add(road.name()) && road.start() instanceof End.Gate gate) {
            whole.fork(gate.piece()).flatMap(fork -> whole.road(fork.road()))
                    .ifPresent(other -> chained(whole, other, names));
        }
    }

    private Road ended(final Road road, final List<Fork> forks) {
        final boolean kept = !(road.finish() instanceof End.Gate)
                || forks.stream().anyMatch(fork -> fork.gate().equals(road.finish()));
        return kept ? road : new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                road.start(), new End.Free(), road.sections(), road.crossings(), road.carried());
    }
}
