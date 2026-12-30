package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.four.Gripped;

/**
 * Runs of the road in which a figure and three machines are at once, for a walk to move ({@link Together}): the GLM
 * motorcycle on the road's middle so far along it as {@code -Dride.at=} says, in metres (200 unless said), where a ride
 * begins; the large SUV parked {@code SUV} metres further along and the retro saloon {@code SALOON}, each on the right
 * of the road's line, as near its edge as it may be and a little in; and the figure on foot beside the motorcycle, on
 * its left, facing as it does: the map's walk's figure, the bot unless {@code -Dfigure=shelled} or {@code framed}.
 *
 * @param riding  what the motorcycle is ridden with
 * @param aboard  its rider
 * @param below   what lies below, which the cameras' eyes are kept over and the figure flies over
 * @param setting what the figure goes about in
 * @param engines what walks it
 * @param drawn   a figure that draws itself, drawn in place of the bot: none, unless said
 * @param there   which of the machines are there, each where it would be with all of them
 * @param bears   the names of what of the scene bears a machine, and is in no machine's way
 */
record Everyone(Riding riding, Aboard aboard, Below below, InScene setting, Engines engines,
                Optional<SelfDrawn> drawn, Set<Machine> there, Set<String> bears) implements Roamer {

    /** How far along the motorcycle the two cars are parked, in metres. */
    private static final double SUV = 20;
    private static final double SALOON = 32;
    /** How far in from the edge the cars are parked, and how far beside a motorcycle one is set down, in metres. */
    private static final double IN = 0.3;
    private static final double BESIDE = 0.9;
    private static final double OUT = 0.7;
    private static final double CM = 100;

    /** With all three machines. */
    Everyone(final Riding riding, final Aboard aboard, final Below below, final InScene setting, final Engines engines,
             final Optional<SelfDrawn> drawn, final Set<String> bears) {
        this(riding, aboard, below, setting, engines, drawn, new Machines().onRoads(), bears);
    }

    @Override
    public Runnable aside() {
        final Runnable scene = setting.aside();
        final Runnable legs = engines.aside();
        return () -> {
            legs.run();
            scene.run();
        };
    }

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return together(source, keeping, Optional.of(skies));
    }

    /** The run told by {@code source}, kept by {@code keeping}, moving {@code skies} on. */
    Together together(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies) {
        final double along = Double.parseDouble(System.getProperty("ride.at", "200"));
        final Relay relay = new Relay();
        final Balanced first = riding.first(along);
        final Ridden bike = new Ridden(relay, Optional.empty(), Optional.empty(), riding, aboard, first, now -> { },
                below, inItsWay());
        final Mount motorcycle = new RoadMount("THE MOTORCYCLE", bike, bike::now, BESIDE * CM, bike::held, bike
                .filled());
        final List<Mount> mounts = Stream.of(Machine.values()).filter(there::contains).map(one -> switch (one) {
            case MOTORCYCLE -> motorcycle;
            case SUV -> car("THE SUV", new CarRiding(riding.road(), riding.read(), new GlmCar(false)), along + SUV,
                    relay);
            // the last, for the glass it has: see how they are drawn
            case SALOON -> car("THE SALOON", new CarRiding(riding.road(), riding.read(), new GlmCar(true)), along
                    + SALOON, relay);
            default -> throw new IllegalArgumentException(one.called()
                    + " is on no road");
        }).toList();
        final Vec3 feet = motorcycle.beside(0);
        // its jets as fast as any walk's flight: slower than that it flew slower than it runs
        final int gear = new Aloft(feet, 0, 0).gearFor(Double.parseDouble(System.getProperty("bench.flight.speed",
                "12.5")));
        final Flown flown = new Flown(relay, Optional.empty(), Optional.empty(), below, new Bot(new Afoot.Said(System
                .getProperty("bench.bot", "man")).build()), new Aloft(feet, motorcycle.heading(), gear),
                new KeptOut(setting), engines, drawn);
        final Pedestrian figure = new Pedestrian(flown, engines);
        figure.setDown(feet.plus(new Vec3(0, OUT * CM, 0)), motorcycle.heading());
        return new Together(source, keeping, skies, relay, figure, mounts, new Parked(setting));
    }

    /** {@code riding}'s car parked {@code along} metres along the road, on the right of its line. */
    private Mount car(final String name, final CarRiding riding, final double along, final Relay relay) {
        final Lie lie = riding.read().sampled().at(along);
        final double reach = riding.car().car().reach();
        final Gripped first = riding.first(along, Math.max(0, lie.rightmost(reach) - IN));
        final CarDriven driven = new CarDriven(relay, Optional.empty(), Optional.empty(), riding, first, now -> { },
                below, inItsWay());
        return new RoadMount(name, driven, driven::now, (reach + OUT) * CM, driven::held, driven.filled());
    }

    /** What is in one machine's way: all of the scene but what bears it. */
    private InItsWay inItsWay() {
        return new InItsWay(setting::scene, name -> !bears.contains(name));
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, a figure and the machines it may take:",
                "  T: on foot beside a machine, take it; in it, at a stand, get out",
                "  on foot: as the map's walk (W S A D, Space, F its jets, mouse to turn)",
                "  on the motorcycle or in a car: W throttle, S brake, A D steer, Space the back brake or the"
                        + " handbrake, E Q gears, R onto the road's middle, V the view from the seat",
                "  Left, Right: look round; C: back behind; scroll: the camera nearer or further");
    }
}
