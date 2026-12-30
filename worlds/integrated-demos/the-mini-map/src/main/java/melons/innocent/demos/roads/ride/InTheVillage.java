package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Lie;
import melons.innocent.figures.walked.Picked;
import melons.innocent.grounds.works.Opened;
import melons.innocent.grounds.works.Outing;
import melons.innocent.grounds.works.Within;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A village gone about on foot, on the GLM motorcycle and in both its cars in one run, over all that stands on the
 * village's map: the rides' own machines and their own run of several ({@link Together}), set down where this says. It
 * is in the rides' package because what it puts together is theirs and is had nowhere else.
 *
 * @param opened     the map, open
 * @param road       its road
 * @param motorcycle how far along the road the motorcycle stands, in the middle of the lane, in metres; the figure
 *                   stands beside it
 * @param suv        and where the large car is parked, by the lane's right edge
 * @param saloon     and the saloon
 * @param cover      how the rider is covered, chosen in the window
 * @param there      which of the machines are there
 */
public record InTheVillage(Opened opened, Ridable road, double motorcycle, double suv, double saloon,
                           Cover cover, Set<Machine> there) implements Roamer {

    /** How far in from the edge a car is parked; how far beside each one who gets out is set down, in centimetres. */
    private static final double IN = 0.3;
    private static final double BESIDE = 90;
    private static final double OUT = 70;
    private static final double METRE = 100;
    /** How high what is below is said to be where there is nothing. */
    private static final double NOTHING = -30_000;

    /** With all three machines, the rider covered as the rides have it to begin with. */
    public InTheVillage(final Opened opened, final Ridable road, final double motorcycle, final double suv,
                        final double saloon) {
        this(opened, road, motorcycle, suv, saloon, new Machines().onRoads());
    }

    /** With the machines that are {@code there}, the rider covered as the rides have it to begin with. */
    public InTheVillage(final Opened opened, final Ridable road, final double motorcycle, final double suv,
                        final double saloon, final Set<Machine> there) {
        this(opened, road, motorcycle, suv, saloon, new Cover(), there);
    }

    /** It made ready to go. */
    public Outing outing() {
        return new Outing(new Walk(opened.base().title(), (card, look) -> new Covered(opened.place(card, look), cover
                .dials()), this));
    }

    /** The map as it is, with the rider's own lists after its lists in the window. */
    private static final class Covered extends Within {

        private final Place map;
        private final List<Dial> more;

        private Covered(final Place map, final List<Dial> more) {
            super(map);
            this.map = map;
            this.more = more;
        }

        @Override
        public List<Dial> dials() {
            return Stream.concat(map.dials().stream(), more.stream()).toList();
        }
    }

    @Override
    public Runnable aside() {
        final Runnable scene = opened.setting().aside();
        final Runnable legs = opened.walking().aside();
        return () -> {
            legs.run();
            scene.run();
        };
    }

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return going(source, keeping, Optional.of(skies));
    }

    /** The run told by {@code source}, kept by {@code keeping}, moving {@code skies} on. */
    Going going(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies) {
        final Below below = opened.base().over().apply(new Underneath(opened.setting(), NOTHING));
        final Relay relay = new Relay();
        final Riding riding = new Riding(road);
        final Ridden bike = new Ridden(relay, Optional.empty(), Optional.empty(), riding, new Aboard(cover), riding
                .first(motorcycle), now -> { }, below, inItsWay());
        final Mount ridden = new RoadMount("THE MOTORCYCLE", bike, bike::now, BESIDE, bike::held, bike.filled());
        final List<GlmCar> cars = List.of(new GlmCar(false), new GlmCar(true));
        final List<Mount> mounts = Stream.of(Machine.values()).filter(there::contains).map(one -> switch (one) {
            case MOTORCYCLE -> ridden;
            case SUV -> parked("THE SUV", new CarRiding(road, riding.read(), cars.get(0)), suv, relay, below);
            case SALOON -> parked("THE SALOON", new CarRiding(road, riding.read(), cars.get(1)), saloon, relay, below);
            default -> throw new IllegalArgumentException(one.called()
                    + " is on no road");
        }).toList();
        final Vec3 feet = ridden.beside(0);
        final int gear = new Aloft(feet, 0, 0).gearFor(Double.parseDouble(System.getProperty("bench.flight.speed",
                "12.5")));
        final Pedestrian figure = new Pedestrian(new Flown(relay, Optional.empty(), Optional.empty(), below, new Bot(
                new Afoot.Said(System.getProperty("bench.bot", "man")).build()), new Aloft(feet, ridden.heading(),
                gear), new KeptOut(opened.setting()), opened.walking(), new Picked(System.getProperty("figure", "bot"))
                        .flier()), opened.walking());
        figure.setDown(feet.plus(new Vec3(0, OUT, 0)), ridden.heading());
        return new Going(new Together(source, keeping, skies, relay, figure, mounts, new Parked(opened
                .setting())), Optional.of(riding.bike()).filter(
                machine -> there.contains(Machine.MOTORCYCLE)), Stream.of(Machine.SUV, Machine.SALOON).filter(
                        there::contains).map(one -> cars.get(one == Machine.SUV ? 0 : 1)).toList());
    }

    private Mount parked(final String name, final CarRiding riding, final double along, final Relay relay,
                         final Below below) {
        final Lie lie = riding.read().sampled().at(along);
        final double reach = riding.car().car().reach();
        final CarDriven driven = new CarDriven(relay, Optional.empty(), Optional.empty(), riding, riding.first(along,
                Math.max(0, lie.rightmost(reach) - IN)), now -> { }, below, inItsWay());
        return new RoadMount(name, driven, driven::now, reach * METRE + OUT, driven::held, driven.filled());
    }

    /** What is in one machine's way: all that stands on the map but what bears it. */
    private InItsWay inItsWay() {
        final Set<String> bears = opened.composed().bears();
        return new InItsWay(opened.setting()::scene, name -> !bears.contains(name));
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, a figure and the machines it may take:",
                "  T: on foot beside a machine, take it; in it, at a stand, get out",
                "  on foot: as on any map (W S A D, Space, F its jets, mouse to turn)",
                "  on the motorcycle or in a car: W throttle, S brake, A D steer, Space the back brake or the"
                        + " handbrake, E Q gears, R onto the road's middle, V the view from the seat",
                "  Left, Right: look round; C: back behind; scroll: the camera nearer or further");
    }
}
