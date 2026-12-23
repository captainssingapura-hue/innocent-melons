package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.rear.Flange;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.axles.Stood;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What of a driven frame is seen to turn as it runs, and with which shaft: the pulleys the belt runs round, each as
 * much faster than the crank's as it is smaller, and the other way where the belt's back is on it; the radiator's fans;
 * the propeller shafts; and each wheel, its hub and its brake's disc. The belt, the half shafts and the tyres go round
 * too, but are as round one way as another, so they are left as they are.
 *
 * @param frame the frame
 */
public record TurningParts(DrivenFrame frame) {

    /** The shafts it goes by, as what turns them says them; a wheel's own is called as the wheel is. */
    public static final String CRANK = "crank";
    public static final String FAN = "fan";
    private static final List<String> ON_A_HUB = List.of("hub", "brake disc", "wheel");
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** All that turns as it is, where it stands; but not the propeller shafts, which bend as they turn. */
    public List<Spinning> spinning() {
        final List<Spinning> all = new ArrayList<>(pulleys());
        final Vec3 fan = new Fans(new Cooling(new BeltDriven(frame.engine())).support().radiator()).motor();
        all.add(new Spinning("right " + Fans.FAN, new Hinge(fan, AHEAD), FAN, 1));
        all.add(new Spinning("left " + Fans.FAN, new Hinge(new Vec3(-fan.x(), fan.y(), fan.z()), AHEAD), FAN, -1));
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

    /** What the belt runs round: the crank turns to the right at its top, as seen from ahead of it. */
    private List<Spinning> pulleys() {
        final BeltLayout layout = new BeltDriven(frame.engine()).layout();
        final Map<String, BeltLayout.Turned> all = new LinkedHashMap<>();
        all.put(BeltDriven.CRANK, layout.crank());
        all.put(Accessories.IDLER, layout.idler());
        all.put(BeltDriven.ALTERNATOR, layout.alternator());
        all.put(Accessories.UPPER_IDLER, layout.upperIdler());
        all.put(BeltDriven.PUMP, layout.pump());
        all.put(BeltDriven.COMPRESSOR, layout.compressor());
        all.put(BeltDriven.TENSIONER, layout.tensioner());
        final Vec3 way = frame.engine().ahead().way(OnTheFront.AHEAD);
        return all.entrySet().stream().map(e -> new Spinning(e.getKey(), new Hinge(middle(e.getValue().at()), way),
                CRANK, -layout.faster(e.getValue()))).toList();
    }

    private Vec3 middle(final Spot at) {
        return frame.engine().ahead().at(new Vec3(at.u(), at.v(), BeltLayout.AHEAD));
    }

    /**
     * Its propeller shafts with so many {@code turns} made, against where it stands.
     *
     * @param back  how far up its rear wheels are
     * @param turns the turns made
     */
    public Posture shafts(final DrivenFrame.Wheels back, final Turns turns) {
        final Flange axle = frame.rolling().rear().flange(back.left(), back.right());
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        all.put(RearDrive.SHAFT, new Posture.Placed(frame.drive().shaft().mesh(axle, angle(turns, RearDrive.SHAFT))));
        // from the transfer case ahead: the same turn is the other way seen along it
        final PropellerShaft ahead = frame.front().shaft();
        all.put(FrontDrive.SHAFT, new Posture.Placed(ahead.mesh(ahead.to(), -angle(turns, FrontDrive.SHAFT))));
        return new Posture(all);
    }

    private double angle(final Turns turns, final String shaft) {
        return 2 * Math.PI * Math.IEEEremainder(turns.of(shaft), 1);
    }
}
