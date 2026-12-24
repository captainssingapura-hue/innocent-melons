package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.axles.Stood;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What of a driven frame is seen to turn as it runs, and with which shaft: what the belts on its engine's front run
 * round; the radiator's fans; the propeller shafts; the gears and the shafts in its live axles, where they are drawn;
 * and each wheel, its hub and its brake's disc. The belts, the half shafts and the tyres go round too, but are as round
 * one way as another, so they are left as they are.
 *
 * <p>The propeller shafts go round as the crank does, their tops to the vehicle's left.
 *
 * @param frame the frame
 */
public record TurningParts(DrivenPickup frame) {

    /** The shafts it goes by, as what turns them says them; a wheel's own is called as the wheel is. */
    public static final String CRANK = "crank";
    public static final String FAN = "fan";
    /** What goes after a wheel's side and its axle for the shaft in that, which its hub may be let go of. */
    public static final String INNER = " axle shaft";
    private static final List<String> ON_A_HUB = List.of("hub", "brake disc", "wheel");

    /** All that turns as it is, where it stands; but not what bends as it turns, {@link #shafts}. */
    public List<Spinning> spinning() {
        final List<Spinning> all = new ArrayList<>(frame.ahead());
        all.addAll(frame.rolling().turning(FrontDrive.SHAFT, RearDrive.SHAFT));
        for (final Stood wheel : frame.rolling().wheels()) {
            for (final String side : List.of("right ", "left ")) {
                final Vec3 at = wheel.middle();
                final Hinge axle = new Hinge("right ".equals(side) ? at : new Vec3(-at.x(), at.y(), at.z()),
                        new Vec3(1, 0, 0));
                ON_A_HUB.forEach(part -> all.add(new Spinning(side + wheel.name() + " " + part, axle,
                        side + wheel.name() + " wheel", 1)));
            }
        }
        return all;
    }

    /**
     * Its propeller shafts, and what is jointed in a live front axle, with so many {@code turns} made, against where it
     * stands.
     *
     * @param front how far up its front wheels are
     * @param back  and its rear ones
     * @param turns the turns made
     */
    public Posture shafts(final DrivenPickup.Wheels front, final DrivenPickup.Wheels back, final Turns turns) {
        final Flange axle = frame.rolling().rear().flange(back.left(), back.right());
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        // from the transfer case behind: the same turn is the other way seen along it
        all.put(RearDrive.SHAFT, new Posture.Placed(frame.drive().shaft().mesh(axle,
                -angle(turns, RearDrive.SHAFT))));
        all.put(FrontDrive.SHAFT, new Posture.Placed(frame.frontShaft(front, angle(turns, FrontDrive.SHAFT))));
        return new Posture(all).with(frame.rolling().frontShafts(front.left(), front.right(),
                angle(turns, "left front" + INNER), angle(turns, "right front" + INNER)));
    }

    private double angle(final Turns turns, final String shaft) {
        return 2 * Math.PI * Math.IEEEremainder(turns.of(shaft), 1);
    }
}
