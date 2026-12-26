package melons.innocent.demos.resort;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Sited;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.machine.Lifts;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.walk.Halls;
import melons.innocent.ropeways.station.Station;
import melons.innocent.ropeways.walk.RopewayBeside;
import melons.innocent.towers.core.Generic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The resort's lifts, each a ropeway between the two ends the map has for it, on the land as it lies: its lower end
 * whichever is lower there. A gondola is the gondola lift of cabins for eight; a chairlift one whose chairs let go of
 * the rope in its stations where it is 700 m long or more, and a fixed one where shorter, the map saying neither. Its
 * towers hold its carriers {@code -Dresort.lifts.clear=} metres over the land, 25 unless said, which is over the
 * trees; and a carrier passes every {@code -Dresort.lifts.every=} seconds, 30 for cabins and 15 for chairs unless said.
 *
 * @param place the resort
 * @param land  its land
 */
public record ResortLifts(Place place, Relief land) {

    private static final double LONG = 70_000;

    /** The lifts whose names begin with any of {@code named}; all of them, where "all" is among those. */
    public List<Besides> beside(final List<String> named) throws IOException {
        return new ArrayList<>(ropeways(named));
    }

    /** Those lifts' stations as buildings to be sited on the land, two to a lift, the lower first. */
    public List<Sited.Asked> stations(final List<String> named) throws IOException {
        final List<Sited.Asked> all = new ArrayList<>();
        for (final RopewayBeside one : ropeways(named)) {
            all.addAll(new Halls(one.in()).asked());
        }
        return all;
    }

    /** The kinds of building a station is. */
    public List<Generic> kinds() {
        return List.of(new Station(true), new Station(false));
    }

    private List<RopewayBeside> ropeways(final List<String> named) throws IOException {
        final List<RopewayBeside> all = new ArrayList<>();
        int number = 0;
        for (final MappedPistes.Mapped lift : new MappedPistes(place).of(MappedPistes.Sort.LIFT)) {
            final boolean cabins = lift.kind().equals("gondola");
            if (!cabins && !lift.kind().equals("chair_lift")) {
                continue;
            }
            number++;
            if (!named.contains("all") && named.stream().noneMatch(lift.name()::startsWith)) {
                continue;
            }
            final Spot first = spot(lift.points().getFirst());
            final Spot last = spot(lift.points().getLast());
            final Spot lower = first.up() <= last.up() ? first : last;
            final Spot upper = lower == first ? last : first;
            final double far = upper.minus(lower).length();
            final Lift made = cabins ? new Lifts().gondola() : far >= LONG ? new Lifts().detachableChair()
                    : new Lifts().fixedChair();
            // over the trees, and a carrier only so often: as the options say, else as suits this resort
            final Lift kind = made.cleared(100 * Double.parseDouble(System.getProperty("resort.lifts.clear", "25")))
                    .every(Double.parseDouble(System.getProperty("resort.lifts.every", cabins ? "30" : "15")));
            all.add(new RopewayBeside(lift.name().isEmpty() ? "lift " + number : lift.name(), new Ropeway(kind, lower,
                    upper, land::high), paint(number)));
        }
        return all;
    }

    private Spot spot(final MappedWaters.At at) {
        final double across = (at.east() - place.east()) * place.eastward() * 100;
        final double along = (at.north() - place.north()) * place.northward() * 100;
        return new Spot(across, land.high(across, along), along);
    }

    /** A cabin's colour, one lift's unlike the next's. */
    private Vec3 paint(final int number) {
        return switch (number % 4) {
            case 0 -> new Vec3(0.78, 0.10, 0.09);
            case 1 -> new Vec3(0.10, 0.30, 0.62);
            case 2 -> new Vec3(0.92, 0.62, 0.08);
            default -> new Vec3(0.12, 0.45, 0.30);
        };
    }
}
