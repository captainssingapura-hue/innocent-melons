package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.flight.Below;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.free.Moves;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A vehicle in trouble is set down on the nearest spot that it can be driven on from. */
class NearestTest {

    private static final double CM = 100;
    private final Driveable quad = new UsualVehicle(new Vehicles.Quad());
    private final Driveable bus = new UsualVehicle(new Vehicles.Bus());

    private SetDown down(final Driveable car, final Scene scene, final Below below) {
        final Controls controls = new Controls(new Garage(car));
        return new SetDown(car, new Frame(new Spot(50_000, 0, 0)), false, new Around(() -> scene, new Touches().table(),
                controls, new GroundIs("dry")), below);
    }

    /** One stood at nought, heading as many degrees from along as {@code heading}. */
    private Rough at(final SetDown down, final double heading) {
        final Rough first = down.first();
        final Turn turned = new Turn(new Spot(0, 1, 0), Math.toRadians(heading));
        final Spot up = new Spot(0, down.high(new Spot(0, 0, 0), 5).orElse(0), 0);
        return new Rough(first.build(), new Moves(up.plus(turned.turned(first.build().middle())), turned), first
                .wheels(), 0, first.asked(), 0, first.gravity(), first.round(), first.through());
    }

    private double off(final Rough there) {
        return Math.hypot(there.nought().across(), there.nought().along());
    }

    @Test
    void whereItCanBeDrivenItStaysWhereItIs() {
        final SetDown down = down(bus, new Scene(), (x, z) -> 0);
        final Rough there = down.nearest(at(down, 30));
        assertEquals(0, off(there), 1e-6);
        assertEquals(30, Math.toDegrees(Math.atan2(there.ahead().across(), there.ahead().along())), 1e-6);
    }

    @Test
    void onItsRoofItIsSetOnItsWheels() {
        final SetDown down = down(quad, new Scene(), (x, z) -> 0);
        final Rough stood = at(down, 0);
        final Rough over = new Rough(stood.build(), new Moves(new Spot(0, 0.7, 0), new Turn(new Spot(0, 0, 1), Math
                .PI)),
                stood.wheels(), 0, stood.asked(), 0, stood.gravity(), stood.round(), stood.through());
        assertEquals(1, down.nearest(over).over().up(), 1e-6);
        assertTrue(off(down.nearest(over)) < 1.5, "close by");
    }

    @Test
    void whatGoesStraightUpIsSetDownWhereNoTreeReachesOverIt() {
        final Driveable helicopter = new CarAsked().offRoad("helicopter");
        final SetDown bare = down(helicopter, new Scene(), (x, z) -> 0);
        final SetDown under = new SetDown(helicopter, new Frame(), false, bare.around(), (x, z) -> 0, (x, z) -> false,
                List.of(), (x, z) -> Math.hypot(x, z) < 20 * CM ? 15 * CM : 0);
        assertTrue(off(under.nearest(at(under, 0))) > 26, "its rotor clear of them as well");
        assertEquals(0, off(new SetDown(quad, new Frame(), false, bare.around(), (x, z) -> 0, (x, z) -> false, List
                .of(), (x, z) -> 15 * CM).nearest(at(down(quad, new Scene(), (x, z) -> 0), 0))), 1e-6);
    }

    @Test
    void outOfADitchItIsSetBesideIt() {
        // two metres deep and six wide, its bottom level; the vehicle across it
        final SetDown down = down(quad, new Scene(), (x, z) -> Math.abs(z) < 300 ? -200 : 0);
        final Rough there = down.nearest(at(down, 0));
        assertEquals(0, there.nought().up(), 0.3, () -> "it is out of it: " + there.nought() + there.over());
        assertTrue(off(there) < 8, () -> "and no further than it need be: " + there.nought());
    }

    @Test
    void offAHillsideTooSteepToDriveItIsSetWhereItIsNot() {
        // forty degrees to its right, and level from twelve metres to its left
        final SetDown down = down(quad, new Scene(), (x, z) -> Math.max(0, x + 1_200) * Math.tan(Math.toRadians(40)));
        final Rough there = down.nearest(at(down, 0));
        assertTrue(there.over().up() > Math.cos(Math.toRadians(25)), () -> "it leans " + there.over());
        assertTrue(there.nought().across() < -11 && there.nought().across() > -20, () -> "at " + there.nought());
    }

    @Test
    void nothingStandsInItWhereItIsSetDown() {
        // a post thinner than what is under it is looked at, and in no height that is told
        final Bounds post = new Bounds(new Spot(20, 0, -170), new Spot(32, 300, -158));
        final Scene scene = new Scene().changes().rooted("post", new Plain(post), new Frame()).scene();
        final Rough there = down(bus, scene, (x, z) -> 0).nearest(at(down(bus, scene, (x, z) -> 0), 0));
        final Bounds bodywork = there.build().fills().round();
        final Spot from = there.moves().at().times(CM);
        assertTrue(!new Bounds(bodywork.least().plus(from), bodywork.most().plus(from)).overlaps(post), () -> "at "
                + there.nought());
        assertTrue(off(there) > 0.5 && off(there) < 15, () -> "it has moved off it: " + there.nought());
    }

    @Test
    void begunOverALakeItIsSetOnTheShoreWithNoWaterOnItsWay() {
        // a lake that goes on for 300 m ahead of it and behind, its bed as level as its shore
        final SetDown over = new SetDown(quad, new Frame(new Spot(0, 6_000, 0)), false, down(quad, new Scene(), (x,
                z) -> 0).around(), (x, z) -> 0, (across, along) -> Math.abs(along) < 30_000, List.of());
        final Rough there = over.drivable().first();
        assertTrue(Math.abs(there.nought().along()) > 300 && off(there) < 600, () -> "at " + there.nought());
        assertEquals(0, there.nought().up(), 0.3);
        assertEquals(there.nought(), over.drivable().first().nought(), "there each time it is gone back to");
    }

    @Test
    void whereNoneIsNearItIsSetWhereItBegan() {
        // ledges too high for any wheel, but where it began
        final SetDown down = down(quad, new Scene(), (x, z) -> x > 40_000 ? 0 : Math.floorMod(Math.round(x / 50), 2)
                * 200);
        assertEquals(500, down.nearest(at(down, 0)).nought().across(), 1e-6);
    }
}
