package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.MakesGo;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.SharedAir;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.axles.TruckRiding;
import melons.innocent.frame.gearbox.TruckGearboxes;
import melons.innocent.frame.running.TruckHaul;
import melons.innocent.frame.spec.Edges;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.TruckTurning;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.parts.moving.Turns;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.powertrain.diesel.running.DieselMotor;
import melons.innocent.powertrain.diesel.running.DieselRuns;
import melons.innocent.rack.loads.Axle;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * A truck's chassis on the rack, a road tractor's or a rigid one's: two wheels in front and two pairs on each driven
 * axle, a pair one foot, and held by its rails behind the front springs and behind the last axle. Loaded, a tractor
 * carries the front of a trailer on its coupling; the rest of the trailer is not there, but is as heavy to get going
 * and to keep rolling as if it were. A rigid one carries a body and what is in it, all of it.
 *
 * <p>Its driven axles turn together, as they do with the lock between them in; that they can turn unevenly is not
 * worked out. What its parts and its works are is found once and kept.
 */
public final class TruckOnRack implements Running {

    /**
     * How much of a trailer's weight the tractor carries: what is left where both are as heavy as the law lets them.
     */
    public static final double CARRIED = 0.45;
    /** Heavy tyres roll easier than a car's: as the hauling model has it. */
    private static final double GRAVITY = 9.81;
    private static final double ROLLS = 0.06 / GRAVITY;
    private static final double METRE = 100;

    private final TruckChassis.Made made;
    private final TruckFigures figures;
    private final TruckTurning turning;
    private final TruckRiding riding;
    private final Stance stance;
    private final Weighed weighed;
    private final EngineRuns<?> engine;
    private final MakesGo works;

    /** {@code made} on the rack. */
    public TruckOnRack(final TruckChassis.Made made) {
        this.made = made;
        this.figures = new TruckFigures().of(made.frame());
        this.turning = made.truck().turning();
        this.riding = made.truck().riding();
        this.stance = new Stance("The " + made.title(), feet(), List.of(hold("front", figures.frontHold(),
                true), hold("rear", figures.rearHold(), false)));
        this.weighed = weighing();
        this.engine = new DieselRuns(new TruckBuilds().six(), new DieselMotor().motor());
        this.works = new TruckHaul().works(engine, new TruckGearboxes().twelve().teeth().back(1));
    }

    /** Each axle's wheels: both of a pair one foot, as wide as from the one's outer side to the other's inner. */
    private List<Foot> feet() {
        final List<Stood> wheels = made.truck().rolling().wheels();
        final List<Foot> feet = new ArrayList<>();
        for (final String axle : riding.axles()) {
            final List<Stood> its = wheels.stream().filter(w -> w.name().startsWith(axle)).toList();
            final Vec3 one = its.getFirst().middle();
            final Vec3 other = its.getLast().middle();
            feet.add(new Foot(axle, (one.x() + other.x()) / 2, one.z(), one.y(), Math.abs(other.x() - one.x())
                    + its.getFirst().size().wide()));
        }
        return feet;
    }

    /** Under the rail {@code along}, and round its flange where nothing is bolted beside that. */
    private Hold hold(final String name, final double along, final boolean round) {
        final TruckFrame frame = made.frame();
        final Edges across = frame.across();
        final double near = across.at(along).near();
        final double far = across.at(along).far();
        return new Hold(name, (near + far) / 2, along, frame.ground(), round ? far - near : 0);
    }

    private Weighed weighing() {
        final List<Axle> axles = new ArrayList<>();
        final Foot front = stance.feet().getFirst();
        axles.add(new Axle(front.out(), front.along(), figures.front(), figures.frontWheel(), figures.tyre(),
                riding::frontSprings));
        for (int k = 1; k < stance.feet().size(); k++) {
            final Foot foot = stance.feet().get(k);
            final int which = k - 1;
            axles.add(new Axle(foot.out(), foot.along(), figures.driven(), figures.drivenWheels(), 2 * figures.tyre(),
                    standing -> riding.drivenSprings(which)));
        }
        final SharedAir air = riding.air(axles.getLast().standing());
        return new Weighed(axles, figures.high()).on(air);
    }

    /** The front of a trailer, that heavy where its pin is, on the coupling; or a body, that heavy with its load. */
    @Override
    public Weighed.Cargo laden(final double kilograms) {
        return new Weighed.Cargo(kilograms, figures.load(), figures.loadHigh());
    }

    @Override
    public Stance stance() {
        return stance;
    }

    @Override
    public Platform platform() {
        return made.platform();
    }

    @Override
    public Assembled assembled() {
        return made.assembled();
    }

    @Override
    public Weighed weighed() {
        return weighed;
    }

    @Override
    public Posture posed(final Resting resting) {
        return made.truck().posed(lifted(resting));
    }

    private List<Lifted> lifted(final Resting resting) {
        return IntStream.range(0, resting.left().size()).mapToObj(k -> new Lifted(resting.left().get(k).travel(),
                resting.right().get(k).travel())).toList();
    }

    @Override
    public MakesGo works() {
        return works;
    }

    @Override
    public EngineRuns<?> engine() {
        return engine;
    }

    @Override
    public double air() {
        return new TruckHaul().air();
    }

    @Override
    public double moves(final Weighed.Cargo cargo) {
        return weighed.kilograms() + cargo.kilograms() / figures.carried();
    }

    @Override
    public double rolls() {
        return ROLLS;
    }

    /** Both of the rear ones, always. */
    @Override
    public boolean drives(final int axle, final Axles axles) {
        return axle > 0;
    }

    @Override
    public List<Spinning> spinning() {
        return turning.spinning();
    }

    @Override
    public Posture shafts(final Resting resting, final Turns turns) {
        return turning.shafts(lifted(resting), turns);
    }

    @Override
    public Map<String, Double> speeds(final Turning at) {
        final Map<String, Double> all = new LinkedHashMap<>();
        all.put(TruckTurning.CRANK, at.revs());
        all.put(TruckTurning.FAN, turning.fans(at.revs()));
        all.put(TruckTurning.SHAFT, at.propeller());
        return all;
    }

    /**
     * How hard pressed the air in its springs is, in bar, each driven axle's wheel pushed down as {@code resting}.
     */
    public double bar(final Resting resting) {
        final int last = resting.left().size() - 1;
        final double pressed = (resting.left().get(last).load() + resting.right().get(last).load()) / 2;
        return riding.pressure(Math.max(0, pressed - figures.drivenWheels()) * GRAVITY);
    }
}
