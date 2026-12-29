package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;

import melons.innocent.core.driving.four.Gripped;
import melons.innocent.driving.guidance.Fix;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Outing;
import melons.innocent.grounds.works.WorksPlace;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

/**
 * A way over a base's roads driven in the car the run asks for ({@link CarAsked}), moved by the car's engine (the
 * core's balance of forces), over the base as its walk has it; the roads' map in a window beside it, unless it is
 * filmed or {@code -Dmap=false}. It is heard, its engine and its turbocharger where it has one ({@link CarDriven}).
 * The car keeps to the road's line from end to end, within its edges: it takes no fork of its own. With
 * {@code -Dride.engine=offroad} it is moved by the off-road engine instead, and goes wherever it is driven
 * ({@link RoughRide}).
 *
 * @param base  the base
 * @param road  the way over its roads
 * @param title what the map's window is called
 */
public record CarRide(Base base, Ridable road, String title) {

    public void driven() throws IOException {
        if ("offroad".equals(System.getProperty("ride.engine"))) {
            new RoughRide(new BaseWalk(base), road, title).driven();
        } else {
            outing(new CarRiding(road)).run();
        }
    }

    /** It made ready to go: in the retro saloon where {@code saloon}, else in the large SUV. */
    public Outing outing(final boolean saloon) {
        return outing(new CarRiding(road, road.read(), new GlmCar(saloon)));
    }

    private Outing outing(final CarRiding riding) {
        final MapBeside map = new MapBeside(road, title);
        final Composed composed = new Composed(base);
        final InScene setting = new InScene(composed.scene(), false);
        final Set<String> bears = composed.bears();
        final Cars cars = new Cars(riding, now -> map.at(fix(now)), base.over().apply(new Underneath(setting,
                -30_000)), new InItsWay(setting::scene, name -> !bears.contains(name)));
        final Walk walk = new Walk(base.title() + ", driven", (card, look) -> new WorksPlace(card, look, composed,
                setting, Optional.empty(), Optional.of(base.said()), base.called()), cars);
        return new Outing(walk, map.beside());
    }

    private Fix fix(final Gripped now) {
        return new Fix(now.going().at().across(), now.going().at().along(), now.going().at().up() + road.datum(), now
                .going().heading());
    }
}
