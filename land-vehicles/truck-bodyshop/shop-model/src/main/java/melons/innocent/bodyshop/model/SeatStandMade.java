package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.bodyshop.spec.SeatStand;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Material;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's seat stands on, as pieces, the right one's: two boxes under the floor, a base on that, a frame with
 * the seat's tracks on, and what moves between those two ({@link SeatMoving}).
 *
 * @param inside the figures of the inside it is in
 */
record SeatStandMade(CabInside inside) {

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
    private static final double LUG_OFF = SeatMoving.BESIDE + SeatMoving.BODY + HAIR / 2;

    List<Piece> pieces() {
        final double side = is().bearer().half();
        final List<Piece> all = new ArrayList<>(List.of(bearer("inner", -side), bearer("outer", side),
                steel(BASE, new InsideParts.SeatBase(), base()),
                steel(FRAME, new InsideParts.SeatFrame(), frame()),
                steel(TRACKS, new InsideParts.SeatTrack(), tracks())));
        all.addAll(new SeatMoving(at()).pieces());
        return all;
    }

    List<Joint> joints() {
        final SeatLevels at = at();
        final double side = is().bearer().half();
        final double back = ends().getFirst();
        final double middle = at.hips() + is().spring().ahead();
        final List<Joint> all = new ArrayList<>(List.of(
                new Joint(SafetyCell.ROOT, "inner" + BEARER, at.at(-side, inside.under(), back)),
                new Joint(SafetyCell.ROOT, "outer" + BEARER, at.at(side, inside.under(), back)),
                new Joint(SkinMade.FLOOR, BASE, at.at(side, inside.floor(), middle), Joining.BOLTED)));
        all.addAll(new SeatMoving(at).joints(BASE, FRAME));
        all.add(new Joint(FRAME, TRACKS, at.at(is().track().half(), at.under()
                + thick(new InsideParts.SeatFrame()), middle)));
        return all;
    }

    /** One {@code off} the middle, between the two crossmembers. */
    private Piece bearer(final String which, final double off) {
        final double wide = is().bearer().wide() / 2;
        final double half = inside.cell().sections().across().deep() / 2;
        final double wall = thick(new InsideParts.SeatBearer());
        final double middle = inside.seat().hip().across() + off;
        return new Piece(which + BEARER, new InsideParts.SeatBearer(), true, Material.ALUMINIUM,
                new Blocks().upright(box(middle, inside.under(), wide, half), List.of(box(middle, inside.under(),
                        wide - wall, half - wall)), ends().getFirst(), ends().getLast()));
    }

    /** Where the bearers begin and end: at the two crossmembers' sides. */
    private List<Double> ends() {
        final List<Double> across = inside.cell().floor().across();
        final double half = inside.cell().sections().across().wide() / 2;
        return List.of(across.get(across.size() - 2) + half, across.getLast() - half);
    }

    /** Its plate; its cheeks, with the pins the arms turn on in them; and what the damper's foot is on. */
    private Mesh base() {
        final SeatLevels at = at();
        final SeatStand.Arm arm = is().arm();
        final double thick = thick(new InsideParts.SeatBase());
        final double in = arm.half() + ROOM;
        final double from = arm.half() + thick(new InsideParts.SeatArm()) + HAIR / 2;
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> all = new ArrayList<>(List.of(at.plate(inside.floor(), thick, at.hips()),
                at.box(LUG_OFF, thick, at.deck(), at.deck() + SeatMoving.EYE + 1,
                        at.hips() + SeatMoving.HIND - LUG, at.hips() + SeatMoving.HIND + LUG)));
        for (final int side : List.of(-1, 1)) {
            all.add(at.box(side < 0 ? -in - thick : in, thick, at.deck(), at.low() + OVER,
                    at.hips() + arm.rear() - BEYOND - 1, at.hips() + arm.front() + BEYOND));
            for (final double pin : List.of(arm.front(), arm.rear())) {
                all.add(shapes.drum(at.at(side * from, at.low(), at.hips() + pin),
                        at.at(side * in, at.low(), at.hips() + pin), SeatMoving.PIN));
            }
        }
        return new Blocks().joined(all);
    }

    /** The plate over the arms, a tab down inside each arm's end, and what the damper's top is on. */
    private Mesh frame() {
        final SeatLevels at = at();
        final SeatStand.Arm arm = is().arm();
        final double thick = thick(new InsideParts.SeatFrame());
        final double in = arm.half() - HAIR - thick;
        final List<Mesh> all = new ArrayList<>(List.of(at.plate(at.under(), thick, at.carried()),
                at.box(LUG_OFF, thick, at.under() - SeatMoving.EYE - 1, at.under(),
                        at.carried() + SeatMoving.FORE - LUG, at.carried() + SeatMoving.FORE + LUG)));
        for (final double pin : List.of(arm.front(), arm.rear())) {
            final double along = at.hips() + pin - at.reach();
            all.add(at.box(in, thick, at.high() - BEYOND, at.under(), along - BEYOND, along + BEYOND));
            all.add(at.box(-in - thick, thick, at.high() - BEYOND, at.under(), along - BEYOND, along + BEYOND));
        }
        return new Blocks().joined(all);
    }

    /** Two channels, open above. */
    private Mesh tracks() {
        final SeatLevels at = at();
        final SeatStand.Track track = is().track();
        final double wall = thick(new InsideParts.SeatTrack());
        final double low = at.under() + thick(new InsideParts.SeatFrame());
        final double top = inside.seat().carried().up() - track.under();
        final List<Mesh> all = new ArrayList<>();
        for (final int side : List.of(-1, 1)) {
            final double middle = inside.seat().hip().across() + side * track.half();
            final double half = track.wide() / 2;
            final double in = half - wall;
            all.add(new Blocks().upright(List.of(new Spot(middle - half, low), new Spot(middle + half, low),
                    new Spot(middle + half, top), new Spot(middle + in, top), new Spot(middle + in, low + wall),
                    new Spot(middle - in, low + wall), new Spot(middle - in, top), new Spot(middle - half, top)),
                    List.of(), at.carried() + is().plate().back() + 1, at.carried() + is().plate().front() - 1));
        }
        return new Blocks().joined(all);
    }

    private List<Spot> box(final double on, final double up, final double wide, final double high) {
        return List.of(new Spot(on - wide, up - high), new Spot(on + wide, up - high), new Spot(on + wide, up + high),
                new Spot(on - wide, up + high));
    }

    private SeatLevels at() {
        return new SeatLevels(inside);
    }

    private SeatStand is() {
        return inside.seat().stand();
    }

    private double thick(final Leaf<?> part) {
        return inside.thick(part);
    }

    private Piece steel(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }
}
