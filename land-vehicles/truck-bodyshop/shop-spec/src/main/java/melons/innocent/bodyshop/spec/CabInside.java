package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.extended.controls.SteeringLines;
import melons.innocent.extended.controls.SteeringSizes;
import melons.innocent.extended.seats.TruckSeatLines;
import melons.innocent.extended.seats.TruckSeatRoom;

import java.util.List;

/**
 * What is inside a truck's cab, as far as it is said: two seats alike, and what the driver steers and drives by; from
 * where the driver sits. In the cab's own frame, in centimetres.
 *
 * @param cell     the cab's safety cell, how thick everything's walls are among its figures
 * @param driver   where the driver sits
 * @param seat     their seat; the other one is its mirror
 * @param steering what they steer by
 * @param pedals   what they have their feet on
 */
public record CabInside(SafetyCell cell, DriverPlace driver, TruckSeatLines seat, SteeringLines steering,
                        PedalLines pedals) {

    /** That of the cab {@code cell} is of. */
    public CabInside(final SafetyCell cell) {
        this(cell, new DriverPlace(cell));
    }

    private CabInside(final SafetyCell cell, final DriverPlace driver) {
        this(cell, driver, new TruckSeatLines(new Vec3(driver.hip().across(),
                driver.hip().up(), driver.hip().along())), new SteeringSizes()
                .truck(new Vec3(driver.wheel().across(), driver.wheel().up(), driver.wheel().along())),
                new PedalLines(driver.heel()));
    }

    /** The same with its seats moved along their tracks and up on their springs. */
    public CabInside moved(final double along, final double up) {
        return new CabInside(cell, driver, seat.moved(along, up), steering, pedals);
    }

    /** How high the floor's top is. */
    public double floor() {
        return new FrontWall(cell).floor() + 0.05 + thick(new CabParts.FloorPanel());
    }

    /** How far along the cowl beam's middle is, {@code out} from the cab's: straight to its bend, back beyond that. */
    public double beam(final double out) {
        final CrossLines.Bowed cowl = cell.across().cowl();
        final double end = cell.crossing().postIn();
        return cowl.side() + cowl.by() * Math.min(1, (end - out) / (end - cowl.half()));
    }

    /** How high the crossmembers' middles are, that what bears a seat is between. */
    public double under() {
        return cell.under().crossUp();
    }

    /** What its seats stand in: each is borne between the two crossmembers furthest ahead. */
    public TruckSeatRoom room() {
        final List<Double> across = cell.floor().across();
        final double half = cell.sections().across().wide() / 2;
        return new TruckSeatRoom(floor(), driver.heel().up(), under(), cell.sections().across().deep(),
                across.get(across.size() - 2) + half, across.getLast() - half);
    }

    /** How thick the walls of {@code part} are. */
    public double thick(final Leaf<?> part) {
        return cell.thick().of(part);
    }
}
