package melons.innocent.frame.truck;

import melons.innocent.extended.travel.Lifted;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.axles.RollingTruck;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Turns;
import melons.innocent.powertrain.diesel.DieselSoFar;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.powertrain.twelvespeed.TruckGearboxes;
import melons.innocent.powertrain.twelvespeed.TwelveSpeed;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's frame on its axles with what drives it in it, as far as that is made: its diesel, its gearbox, the shafts
 * from there to its driven axles, what keeps the engine cool, its exhaust, its tanks and its batteries; and, if it
 * draws a trailer, what by.
 *
 * @param rolling the frame on its axles
 * @param engine  its engine and its gearbox in it
 */
public record DrivenTruck(RollingTruck rolling, DieselInTruck engine) {

    /** The long sleeper tractor's. */
    public DrivenTruck() {
        this(new RollingTruck());
    }

    /** {@code rolling}, driven by the diesel through the gearbox of twelve gears. */
    public DrivenTruck(final RollingTruck rolling) {
        this(rolling, new DieselInTruck(rolling.frame(), new DieselSoFar(new TruckBuilds().six()),
                new TwelveSpeed(new TruckGearboxes().twelve())));
    }

    /** The shafts to its driven axles. */
    public TruckShafts shafts() {
        return new TruckShafts(rolling, engine.flange());
    }

    /** What keeps its engine cool. */
    public TruckCooler cooling() {
        return new TruckCooler(engine);
    }

    /** What takes its burnt gas away. */
    public TruckExhaust exhaust() {
        return new TruckExhaust(engine);
    }

    /** What it runs on: its tanks and its batteries. */
    public TruckTanks tanks() {
        return new TruckTanks(rolling.frame());
    }

    /** What it draws its trailer by. */
    public TruckCoupling coupling() {
        return new TruckCoupling(rolling.frame());
    }

    /** It on its springs. */
    public TruckRiding riding() {
        return new TruckRiding(rolling);
    }

    /** What of it turns as it runs. */
    public TruckTurning turning() {
        return new TruckTurning(this);
    }

    /** Where all that goes with its wheels has got to, each axle {@code lifted} so, from the front. */
    public Posture posed(final List<Lifted> lifted) {
        return riding().posed(lifted).with(turning().shafts(lifted, new Turns()));
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = rolling.platform();
        final List<Connection> joined = new ArrayList<>(bare.connections());
        final InFrame made = new InFrame(bare);
        final List<Connection> driving = engine.joined(made);
        joined.addAll(driving);
        final Part output = driving.stream().map(Connection::carried).filter(p -> p.name().endsWith(" output flange"))
                .findFirst().orElseThrow();
        joined.addAll(shafts().joined(made, output, TwelveSpeed.DRIVES));
        joined.addAll(cooling().joined(new Platform("so far", bare.root(), joined)));
        joined.addAll(exhaust().joined(new Platform("so far", bare.root(), joined)));
        joined.addAll(tanks().joined(bare));
        joined.addAll(coupling().joined(bare));
        return new Platform("The truck's frame, driven", bare.root(), joined);
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new TruckLadder(rolling.frame()).stood(platform());
    }
}
