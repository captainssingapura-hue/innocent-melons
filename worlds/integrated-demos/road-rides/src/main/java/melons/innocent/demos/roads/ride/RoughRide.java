package melons.innocent.demos.roads.ride;

import java.io.IOException;
import java.util.List;
import melons.innocent.core.offroad.Rough;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Outing;

/**
 * A base driven over in the car the run asks for ({@link CarAsked}), moved by the off-road engine: set down on a way
 * over its roads, and from there free to go wherever its wheels will take it. What is under each wheel, a road or the
 * land or a bridge, is asked of the base's own solids, and how it holds there of the table of touches. The roads' map
 * is in a window beside it, as beside any ride. It is set down so far along the road as {@code -Dride.at=} says, in
 * metres (200 unless said), and as many to the right of it as {@code -Dride.beside=} says (none unless said), on the
 * land there.
 *
 * @param base  the base
 * @param road  the way over its roads it is set down on
 * @param title what the map's window is called
 */
public record RoughRide(Base base, Ridable road, String title) {

    /** The run, in a window, until it is closed or ends of itself. */
    public void driven() throws IOException {
        outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        final MapBeside map = new MapBeside(road, title);
        final CarRiding riding = new CarRiding(road);
        final double along = Double.parseDouble(System.getProperty("ride.at", "200"));
        final double beside = Double.parseDouble(System.getProperty("ride.beside", "0"));
        return new Outing(new OverBase(base, List.of(), new Garage(riding.car()), now -> map.at(fix(now)))
                .walk(riding.lying(along, beside), beside == 0), map.beside());
    }

    private Fix fix(final Rough now) {
        return new Fix(now.nought().across() * 100, now.nought().along() * 100, now.nought().up() * 100 + road.datum(),
                Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along())));
    }
}
