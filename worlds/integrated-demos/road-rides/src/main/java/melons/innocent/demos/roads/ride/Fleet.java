package melons.innocent.demos.roads.ride;

import java.util.function.DoubleFunction;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.Panel;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Below;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * Runs with a figure on foot and any vehicles and aircraft standing by, for a walk to move ({@link Together}): the
 * first where a drive would begin, an aeroplane at the end of a strip where there is one, the figure behind it; the
 * others in a row to its right, or where there is a road before it on that, each on the nearest spot that it can be
 * driven on from.
 *
 * @param begins   where a drive would begin
 * @param cars     them, in their order
 * @param controls what can be set of the one in hand, in the console
 * @param strips   what there is there for aeroplanes
 * @param high     how high the land is
 * @param setting  what they all go about in
 * @param engines  what walks the figure
 * @param below    what lies below the figure
 * @param drawn    a figure that draws itself, drawn in place of the bot: none, unless said
 * @param moves    what moves there of itself, moved on by a step
 * @param road     how one lies on the road so many metres on from the first; nothing, where there is none
 */
record Fleet(SetDown begins, List<Called> cars, Controls controls, Strips strips, DoubleBinaryOperator high,
             InScene setting, Engines engines, Below below, Optional<SelfDrawn> drawn, Runnable moves,
             Optional<DoubleFunction<Frame>> road)
        implements Roamer {

    private static final double CM = 100;
    /** How far apart they stand, and how far from a strip's edge, in metres. */
    private static final double APART = 4;
    /** From how far off a strip the row keeps clear of it, in metres. */
    private static final double NEAR = 60;
    /** How far over where it is set down the figure is dropped from, in centimetres. */
    private static final double DROPPED = 60;

    /**
     * One of them.
     *
     * @param name what it is called, as the hints over the picture say it
     * @param car  it
     */
    record Called(String name, Driveable car) {
    }

    @Override
    public Roamer again() {
        final Controls anew = controls.anew();
        return new Fleet(begins.on(anew), cars, anew, strips, high, setting, engines, below, drawn, moves, road);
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
    public Panel panel() {
        return controls.panel();
    }

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return together(source, keeping, Optional.of(skies));
    }

    /** The run told by {@code source}, kept by {@code keeping}, moving {@code skies} on. */
    Together together(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies) {
        final Relay relay = new Relay();
        final Parked parked = new Parked(setting);
        final List<Boardable> mounts = stood(relay, parked);
        final Boardable first = mounts.getFirst();
        final Vec3 feet = first.toward(DROPPED);
        // its jets as fast as any walk's flight
        final int gear = new Aloft(feet, 0, 0).gearFor(Double.parseDouble(System.getProperty("bench.flight.speed",
                "12.5")));
        final Pedestrian figure = new Pedestrian(new Flown(relay, Optional.empty(), Optional.empty(),
                skies.<Below>map(sky -> new Sited(below, sky)).orElse(below), new Bot(
                new Afoot.Said(System.getProperty("bench.bot", "man")).build()), new Aloft(feet, first.heading(),
                        gear), new KeptOut(setting), engines, drawn), engines);
        figure.setDown(feet, first.heading());
        return new Together(source, keeping, skies, relay, figure, List.copyOf(mounts), parked, step -> {
            moves.run();
            final Step told = controls.with(step);
            controls.others(told).forEach((place, other) -> mounts.get(place).becomes(other, parked));
            return told;
        });
    }

    /** Each stood where it is to be, in the way of those after it. */
    private List<Boardable> stood(final Relay relay, final Parked parked) {
        final List<Boardable> all = new ArrayList<>();
        final Spot at = begins.from().at().times(1 / CM);
        final Frame line = cars.getFirst().car().lines(at).orElse(begins.from());
        double off = 0;
        for (final Called one : cars) {
            final double half = half(one.car());
            off += all.isEmpty() ? 0 : APART + half;
            final Boardable mount = new Boardable(one.name(), new RoughDriven(relay, begins.at(one.car(), beside(line,
                    off)).drivable(), controls), setting);
            parked.told(mount, true);
            all.add(mount);
            off = all.size() == 1 && road.isEmpty() ? Math.max(half, clear(line)) : off + half;
        }
        return all;
    }

    /** So far to the right of the first, in metres, on the land. */
    private Frame beside(final Frame line, final double off) {
        if (off > 0 && road.isPresent()) {
            return road.get().apply(off);
        }
        final Spot there = line.outward(new Spot(off * CM, 0, 0));
        return off == 0 ? line : new Frame(new Spot(there.across(), high.applyAsDouble(there.across(), there.along()),
                there.along()), line.turned());
    }

    /** How far to the right of {@code line} the edge of the strip is that it is on; nothing, on none. */
    private double clear(final Frame line) {
        final Spot at = line.at().times(1 / CM);
        return strips.nearest(at).filter(way -> strips.stands(way).minus(at).length() < NEAR).map(way -> way.of()
                .wide() / 2 - way.beside(at)).orElse(0.0);
    }

    /** How far to either side it reaches, its rotors too, in metres; on a road, before it and behind it. */
    private double half(final Driveable car) {
        if (road.isPresent()) {
            return Math.max(car.open(), Math.max(-car.sheet().least().along() - car.trailing().map(trails -> trails.it()
                    .sheet().least().along()).orElse(0.0), car.sheet().most().along()));
        }
        return Math.max(car.open(), Math.max(-car.sheet().least().across(), car.sheet().most().across()));
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, a figure, and vehicles and aircraft it may get into:",
                "  T, or a controller's Back button: on foot beside one, get in; in it, down and at a stand, get out",
                "  on foot: W S A D, Space, F its jets, mouse to turn; a controller's sticks, A and Y",
                "  in a vehicle: W throttle, S brake and back, A D steer, Space the handbrake",
                "  in an aeroplane: W S climb, A D turn, Up Down speed, P the autopilot, twice a whole flight",
                "  in a helicopter: W S up and down, A D turn, the arrows go, P by itself, H its hook",
                "  in any: R upright, N the nearest good spot, B where it stood, V the view, C ahead again",
                "  Esc, or a controller's menu button: the game stopped, and on again;"
                        + " stopped, an aircraft's dashboard is worked by the mouse",
                "  where there is one of each type: any other of its type chosen in the console's Vehicle tab");
    }
}
