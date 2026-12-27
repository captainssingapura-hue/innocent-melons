package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's seat stands on, as pieces, the right one's: two boxes under the floor, a base on that, a frame with
 * the seat's tracks on, and what moves between those two ({@link TruckStandMoving}).
 *
 * @param at how high and how far along everything is
 */
record TruckStandMade(TruckStandLevels at) {

    static final String TRACKS = "seat tracks";
    private static final String BEARER = " seat bearer";
    private static final String BASE = "seat base";
    private static final String FRAME = "seat frame";
    private static final int ROUND = 24;
    /** How far off an arm the base's cheeks are, outside it, and the frame's, inside. */
    private static final double ROOM = 1.3;
    private static final double HAIR = 0.1;
    /** How far over the base's pins its cheeks go, and how far beyond a pin a cheek does. */
    private static final double OVER = 2.4;
    private static final double BEYOND = 1.6;
    /** Half as long as what an end of the damper is on, and how far off the middle that is. */
    private static final double LUG = 1.5;
    private static final double LUG_OFF = TruckStandMoving.BESIDE + TruckStandMoving.BODY + HAIR / 2;

    List<Piece> pieces() {
        final double side = is().bearer().half();
        final List<Piece> all = new ArrayList<>(List.of(bearer("inner", -side), bearer("outer", side),
                steel(BASE, new SeatParts.SeatBase(), base()),
                steel(FRAME, new SeatParts.SeatFrame(), frame()),
                steel(TRACKS, new SeatParts.SeatTrack(), tracks())));
        all.addAll(new TruckStandMoving(at).pieces());
        return all;
    }

    /** How they are joined, and to the cab's crossmembers, {@code cross}, and its {@code floor}. */
    List<Joint> joints(final String cross, final String floor) {
        final double side = is().bearer().half();
        final double back = at.room().from();
        final double middle = at.hips() + is().spring().ahead();
        final List<Joint> all = new ArrayList<>(List.of(
                new Joint(cross, "inner" + BEARER, at.at(-side, at.room().cross(), back)),
                new Joint(cross, "outer" + BEARER, at.at(side, at.room().cross(), back)),
                new Joint(floor, BASE, at.at(side, at.room().floor(), middle), Joining.BOLTED)));
        all.addAll(new TruckStandMoving(at).joints(BASE, FRAME));
        all.add(new Joint(FRAME, TRACKS, at.at(is().track().half(), at.under()
                + thick(new SeatParts.SeatFrame()), middle)));
        return all;
    }

    /** One {@code off} the middle, between the two crossmembers. */
    private Piece bearer(final String which, final double off) {
        final double wide = is().bearer().wide() / 2;
        final double half = at.room().deep() / 2;
        final double wall = thick(new SeatParts.SeatBearer());
        final double middle = at.middle() + off;
        return new Piece(which + BEARER, new SeatParts.SeatBearer(), true, Material.ALUMINIUM,
                new Blocks().upright(box(middle, at.room().cross(), wide, half), List.of(box(middle, at.room().cross(),
                        wide - wall, half - wall)), at.room().from(), at.room().to()));
    }

    /** Its plate; its cheeks, with the pins the arms turn on in them; and what the damper's foot is on. */
    private Mesh base() {
        final TruckSeatStand.Arm arm = is().arm();
        final double thick = thick(new SeatParts.SeatBase());
        final double in = arm.half() + ROOM;
        final double from = arm.half() + thick(new SeatParts.SeatArm()) + HAIR / 2;
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> all = new ArrayList<>(List.of(at.plate(at.room().floor(), thick, at.hips()),
                at.box(LUG_OFF, thick, at.deck(), at.deck() + TruckStandMoving.EYE + 1,
                        at.hips() + TruckStandMoving.HIND - LUG, at.hips() + TruckStandMoving.HIND + LUG)));
        for (final int side : List.of(-1, 1)) {
            all.add(at.box(side < 0 ? -in - thick : in, thick, at.deck(), at.low() + OVER,
                    at.hips() + arm.rear() - BEYOND - 1, at.hips() + arm.front() + BEYOND));
            for (final double pin : List.of(arm.front(), arm.rear())) {
                all.add(shapes.drum(at.at(side * from, at.low(), at.hips() + pin),
                        at.at(side * in, at.low(), at.hips() + pin), TruckStandMoving.PIN));
            }
        }
        return new Blocks().joined(all);
    }

    private Mesh tracks() {
        return new SeatForms(at.seat().seat(), at.walls()).tracks(is().track(),
                at.under() + thick(new SeatParts.SeatFrame()), at.carried() + is().plate().back() + 1,
                at.carried() + is().plate().front() - 1);
    }

    /** The plate over the arms, a tab down inside each arm's end, and what the damper's top is on. */
    private Mesh frame() {
        final TruckSeatStand.Arm arm = is().arm();
        final double thick = thick(new SeatParts.SeatFrame());
        final double in = arm.half() - HAIR - thick;
        final List<Mesh> all = new ArrayList<>(List.of(at.plate(at.under(), thick, at.carried()),
                at.box(LUG_OFF, thick, at.under() - TruckStandMoving.EYE - 1, at.under(),
                        at.carried() + TruckStandMoving.FORE - LUG, at.carried() + TruckStandMoving.FORE + LUG)));
        for (final double pin : List.of(arm.front(), arm.rear())) {
            final double along = at.hips() + pin - at.reach();
            all.add(at.box(in, thick, at.high() - BEYOND, at.under(), along - BEYOND, along + BEYOND));
            all.add(at.box(-in - thick, thick, at.high() - BEYOND, at.under(), along - BEYOND, along + BEYOND));
        }
        return new Blocks().joined(all);
    }

    private List<Spot> box(final double on, final double up, final double wide, final double high) {
        return List.of(new Spot(on - wide, up - high), new Spot(on + wide, up - high), new Spot(on + wide, up + high),
                new Spot(on - wide, up + high));
    }

    private TruckSeatStand is() {
        return at.is();
    }

    private double thick(final Leaf<?> part) {
        return at.walls().of(part);
    }

    private Piece steel(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }
}
