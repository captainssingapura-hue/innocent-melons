package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Stuffed;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's seat as pieces, the right one: a pan of sheet that slides on its tracks, the back's frame bolted to that,
 * a cushion of foam on either, and an arm rest on each side of the back; on its stand.
 *
 * @param lines its figures
 * @param room  what it stands in
 * @param walls how thick its sheet is
 */
public record TruckSeatMade(TruckSeatLines lines, TruckSeatRoom room, SeatWalls walls) {

    private static final String PAN = "seat pan";
    private static final String FRAME = "seat back frame";
    private static final String CUSHION = "seat cushion";
    private static final String BACK = "seat back cushion";
    private static final String INNER = "inner arm rest";
    private static final String OUTER = "outer arm rest";
    private static final int ROUND = 24;
    /** How far the pan goes on behind the cushion. */
    private static final double BEHIND = 9;
    /** How far off its frame's foot the back cushion begins. */
    private static final double FOOT = 2;
    /** The cheeks the back is bolted to the pan by: along the back, and ahead of it. */
    private static final List<Spot> CHEEK = List.of(new Spot(-4, 0), new Spot(14, 0), new Spot(14, 1.5),
            new Spot(3, 9), new Spot(-4, 9));
    /** An arm rest's pin: how far round, how far behind the back's front its middle is. */
    private static final double PIN = 0.9;
    private static final double AFT = 1;
    private static final double HAIR = 0.05;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** Its pieces. */
    public List<Piece> pieces() {
        final SeatForms forms = new SeatForms(seat(), walls);
        final List<Piece> all = new ArrayList<>(stand().pieces());
        all.addAll(List.of(
                steel(PAN, new SeatParts.SeatPan(), forms.pan(seat().back().wide() / 2, BEHIND,
                        lines.stand().track())),
                steel(FRAME, new SeatParts.SeatBackFrame(), forms.frame(CHEEK, List.of())),
                foam(CUSHION, new SeatParts.SeatCushion(), forms.cushion()),
                foam(BACK, new SeatParts.BackCushion(), forms.back(FOOT, seat().cushion().wide() / 2)),
                foam(INNER, new SeatParts.ArmRest(), rest(-1)),
                foam(OUTER, new SeatParts.ArmRest(), rest(1))));
        return all;
    }

    /** How they are joined, and to the piece the cab's crossmembers are, {@code cross}, and its {@code floor}. */
    public List<Joint> joints(final String cross, final String floor) {
        final SeatLines seat = seat();
        final Vec3 half = OUT.times(seat.back().wide() / 2);
        final Vec3 pin = seat.leant(lines.rest().up(), -AFT);
        final SeatLines.Track track = lines.stand().track();
        final List<Joint> all = new ArrayList<>(stand().joints(cross, floor));
        all.addAll(List.of(
                new Joint(TruckStandMade.TRACKS, PAN, seat.sat().minus(new Vec3(-track.half(), track.under(), 0)),
                        Joining.SLIDING),
                new Joint(PAN, CUSHION, seat.cushioned(seat.cushion().length() / 2, 0), Joining.SEATED),
                new Joint(PAN, FRAME, seat.cushioned(1 - BEHIND / 2, 0).plus(half), Joining.BOLTED),
                new Joint(FRAME, BACK, seat.leant(seat.back().high() / 2, 0), Joining.SEATED),
                new Joint(FRAME, INNER, pin.minus(half), Joining.HINGE),
                new Joint(FRAME, OUTER, pin.plus(half), Joining.HINGE)));
        return all;
    }

    /** The one on the inner side, -1, or the outer, 1: a pad straight ahead from its pin, level. */
    private Mesh rest(final int side) {
        final TruckSeatLines.Rest rest = lines.rest();
        final Vec3 pin = seat().leant(rest.up(), -AFT);
        final Vec3 middle = pin.plus(OUT.times(side * rest.out()));
        final double wide = rest.wide() / 2;
        final double deep = rest.deep() / 2;
        final double back = -deep;
        final double front = rest.length() - deep;
        final List<Stuffed.Stop> pad = List.of(
                new Stuffed.Stop(middle.plus(AHEAD.times(back)), 0.7 * wide, 0.7 * deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(back + 1)), wide, deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(front - 1.5)), wide, deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(front)), 0.7 * wide, 0.6 * deep));
        final double half = seat().back().wide() / 2 + HAIR;
        return new Blocks().joined(List.of(new Stuffed(OUT, UP, pad).mesh(), new Shapes(ROUND).drum(
                pin.plus(OUT.times(side * half)), pin.plus(OUT.times(side * (rest.out() - wide + HAIR))), PIN)));
    }

    private TruckStandMade stand() {
        return new TruckStandMade(new TruckStandLevels(lines, room, walls));
    }

    private SeatLines seat() {
        return lines.seat();
    }

    private Piece steel(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }

    private Piece foam(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.FOAM, form);
    }
}
