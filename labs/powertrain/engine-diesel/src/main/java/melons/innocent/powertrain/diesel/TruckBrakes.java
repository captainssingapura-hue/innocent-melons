package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.BrakeRocker;
import melons.innocent.powertrain.parts.BrakeSolenoid;
import melons.innocent.powertrain.parts.RockerSpacer;
import melons.innocent.powertrain.parts.SpringBar;
import melons.innocent.powertrain.parts.Stepped;
import melons.innocent.powertrain.parts.ValveSpring;

import java.util.List;

/**
 * The brakes of the diesels a truck may have ({@link TruckDiesels}).
 *
 * <p>Published for the six of 14.8 litres: a brake with two rockers a cylinder on the exhausts' side, the brake's with
 * a lobe of its own; a piston in each of those that oil pushes out, and return springs on a bar on the camshafts'
 * housing; two valves for the oil, on the first cap and the last, one for the front three cylinders and one for the
 * rear three; a tool 4.6 mm thick to set the brakes' gap by. Measured from its maker's photograph of the exhausts'
 * shaft with its rockers on, scaled by the bolts through it: the brake's screw 28 mm behind the exhaust rocker's, so
 * over the rear valve; its roller 22 mm wide and 42 behind; a ring between the two rockers and a sleeve ahead of them.
 * When it opens the valve and how far, and every other size, are not to be found, and are estimated here.
 */
public record TruckBrakes() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made PLASTIC = new Made(Material.PLASTIC, false);
    private static final int SMALL = 24;
    /** How far either side of a cylinder's middle its valves are; how far round a rocker's hole is. */
    private static final double APART = 2.95;
    private static final double HOLE = 1.38;

    /** The six of 14.8 litres's. */
    public BrakeFigures six() {
        return new BrakeFigures(new ValveTimes(622, 738, 0.28), 0.46, 0.44, 2.2, rocker(), 0.16,
                new Stepped(List.of(new Spot(0.5, 0.4), new Spot(0.76, 1.6)), SMALL, STEEL),
                new Stepped(List.of(new Spot(0.42, 0.76), new Spot(0.85, 0.7), new Spot(0.42, 0.5)), SMALL, STEEL),
                0.74,
                new Stepped(List.of(new Spot(0.8, 0.15), new Spot(0.5, 1.5)), SMALL, STEEL), 0.53,
                new ValveSpring(0.62, 0.12, 5, 2.9, STEEL), new SpringBar(new Spot(2, 0.7), new Spot(1.5, 2),
                new Spot(0.42, 0.8), SMALL, STEEL), new Spot(11.45, 0.25),
                new RockerSpacer(HOLE, 1.75, new Spot(0, 0), SMALL, PLASTIC),
                new RockerSpacer(HOLE, 1.6, new Spot(0.2, 0.25), SMALL, PLASTIC),
                new BrakeSolenoid(new Spot(1.4, 2.6), new Spot(0.8, 0.5), new Spot(2.4, 0.8), 0.4, new Spot(0.5, 0.4),
                        new Vec3(1.2, 1, 1), SMALL, STEEL));
    }

    private BrakeRocker rocker() {
        return new BrakeRocker(new BrakeRocker.Hub(2, HOLE, 5.1, -4.75),
                new BrakeRocker.Cup(-APART, 1.1, 0.8, 2, 2.6, 0.45, new Spot(0.75, 1.5)),
                new BrakeRocker.Boss(1.95, 0.85, new Spot(-6.9, -2.1)),
                new BrakeRocker.Fork(-4.4, 0.9, new Spot(1.45, 0.6), new Spot(1.1, 2), 0.45),
                new BrakeRocker.Pad(new Spot(2.9, 0.5), new Spot(1.7, 0.8)), SMALL, STEEL);
    }
}
