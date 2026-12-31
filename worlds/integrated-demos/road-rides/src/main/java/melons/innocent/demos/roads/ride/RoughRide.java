package melons.innocent.demos.roads.ride;

import java.util.Set;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;
import java.util.Optional;

/**
 * A base driven over in what the run asks for ({@link CarAsked}), moved by the off-road engine: set down on a way
 * over its roads, and from there free to go wherever its wheels will take it. What is under each wheel, a road or the
 * land or a bridge, is asked of the base's own solids, and how it holds there of the table of touches. The roads' map
 * is in a window beside it, as beside any ride. It is set down so far along the road as {@code -Dride.at=} says, in
 * metres, and as many to the right of it as {@code -Dride.beside=} says (none unless said), on the
 * land there.
 *
 * @param over  the base, as it is walked
 * @param road  the way over its roads it is set down on
 * @param title what the map's window is called
 * @param at    how far along the road it is set down unless the run says, in metres
 */
public record RoughRide(BaseWalk over, Ridable road, String title, double at) {

    private static final double AT = 200;

    /** Set down where rides begin. */
    public RoughRide(final BaseWalk over, final Ridable road, final String title) {
        this(over, road, title, AT);
    }

    /** The run, in a window, until it is closed or ends of itself. */
    public void driven() throws IOException {
        outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        final MapBeside map = new MapBeside(road, title);
        final double along = Double.parseDouble(System.getProperty("ride.at", String.valueOf(at)));
        final double beside = Double.parseDouble(System.getProperty("ride.beside", "0"));
        final Frame middle = new Lying().frame(road.read().sampled().at(along));
        return new Outing(new OverBase(over, Optional.empty(), new Garage(new CarAsked()), now -> map.at(fix(now)))
                .walk(new Frame(middle.outward(new Spot(beside * 100, 0, 0)), middle.turned()), beside == 0
                        ? OverBase.Begins.LYING : OverBase.Begins.STOOD), map.beside());
    }

    /**
     * With a figure on foot beside the road and one machine of each type standing by, those {@code asked} for to begin
     * with: free to go anywhere, and with no map in a window.
     */
    public Outing slots(final Set<Machine> asked) {
        final Slots slots = new Slots(asked, new Strips());
        final double along = Double.parseDouble(System.getProperty("ride.at", String.valueOf(at)));
        return new Outing(new OverBase(over, Optional.empty(), new Garage(new Strips(), slots), now -> { }).afoot(
                new Lying().frame(road.read().sampled().at(along)), slots.cars(), Optional.of(on -> new
                        Lying().frame(road .read().sampled().at(along + on)))));
    }

    private Fix fix(final Rough now) {
        return new Fix(now.nought().across() * 100, now.nought().along() * 100, now.nought().up() * 100 + road.datum(),
                Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along())));
    }
}
