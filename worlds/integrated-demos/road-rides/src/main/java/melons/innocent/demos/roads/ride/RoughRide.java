package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import java.io.IOException;
import java.util.Optional;
import melons.innocent.core.offroad.Rough;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Outing;
import melons.innocent.grounds.works.WorksPlace;
import melons.innocent.physics.existences.Contacts;

/**
 * A base driven over in the car the run asks for ({@link CarAsked}), moved by the off-road engine: set down on a way
 * over its roads, and from there free to go wherever its wheels will take it. What is under each wheel, a road or the
 * land or a bridge, is asked of the base's own solids, and how it holds there of the table of touches. The roads' map
 * is in a window beside it, as beside any ride.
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
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final CarRiding riding = new CarRiding(road);
        final Around around = new Around(setting::scene, new Touches().table(), new Contacts.OffRoadTyre());
        final RoughCars cars = new RoughCars(riding, around, now -> map.at(fix(now)), base.over().apply(new Underneath(
                setting, -30_000)));
        final Walk walk = new Walk(base.title() + ", driven off the road", (card, look) -> new WorksPlace(card, look,
                composed, setting, Optional.empty(), Optional.of(base.said()), base.called()), cars);
        return new Outing(walk, map.beside());
    }

    private Fix fix(final Rough now) {
        return new Fix(now.nought().across() * 100, now.nought().along() * 100, now.nought().up() * 100 + road.datum(),
                Math.toDegrees(Math.atan2(now.ahead().across(), now.ahead().along())));
    }
}
