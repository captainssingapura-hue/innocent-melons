package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerBolster;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Shapes;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * What a container trailer is seen by: behind, two round red lamps each side in a box and three small ones in a row
 * between; red ones on the boxes' sides; amber ones on the front bolster's slanting corners and halfway along; and its
 * number, on a board under the rear bolster, a lamp over it.
 *
 * @param frame the frame they are on
 */
record TrailerLamps(ContainerTrailerFrame frame) {

    static final String BOX = "rear lamp box";
    static final String BOARD = "number plate board";
    private static final String OUTER = "outer rear lamp";
    private static final String INNER = "inner rear lamp";
    private static final String MIDDLE = "middle marker lamp";
    private static final String BESIDE = "marker lamp beside it";
    private static final String REAR_SIDE = "rear side lamp";
    private static final String HALFWAY = "side lamp halfway";
    private static final String CORNER = "front corner lamp";
    private static final String NUMBER = "number plate";
    private static final String OVER = "number plate lamp";
    private static final int ROUND = 32;
    /** The box: how far in and out it reaches, how high, how far back. */
    private static final double BOX_IN = 77.6;
    private static final double BOX_OUT = 117;
    private static final double BOX_LOW = 105.2;
    private static final double BOX_HIGH = 122.9;
    private static final double BOX_DEEP = 2.6;
    /** The round lamps, four inches: how far out, how high, how far round, how far back. */
    private static final double OUTER_AT = 106.9;
    private static final double INNER_AT = 87.7;
    private static final double LAMP_UP = 114.1;
    private static final double LAMP = 5.4;
    private static final double LAMP_DEEP = 2.2;
    /** The three small ones: how high, how far apart, half as wide and half as high as each is. */
    private static final double ROW_UP = 112.6;
    private static final double ROW = 16.5;
    private static final double ROW_WIDE = 4.1;
    private static final double ROW_HIGH = 0.95;
    /** Any other small one: how far round and how far off what it is on; how high the front ones are. */
    private static final double SMALL = 2;
    private static final double SMALL_DEEP = 1.4;
    private static final double CORNER_UP = 138.2;
    private static final double HALF_WAY = -716;
    /** The board under the bolster, the plate on it and the lamp over that. */
    private static final double BOARD_AT = -1508.7;
    private static final double BOARD_LOW = 82;
    private static final double BOARD_WIDE = 33;
    private static final Vec3 NUMBER_LOW = new Vec3(1.2, 83.3, 0);
    private static final Vec3 NUMBER_HIGH = new Vec3(31.8, 98.7, 0);
    private static final double NUMBER_THICK = 0.12;

    List<TrailerPiece> pieces() {
        final double back = back();
        final double face = back - thick(new FrameParts.LampBox());
        final double behind = BOARD_AT - thick(new FrameParts.PlateBoard());
        final Slabs slabs = new Slabs();
        return List.of(box(), rear(OUTER, OUTER_AT, face), rear(INNER, INNER_AT, face), row(MIDDLE, 0),
                row(BESIDE, ROW), small(REAR_SIDE, Group.TAIL_LAMPS, side(), new Vec3(1, 0, 0), BOX_DEEP / 2 - 0.1),
                small(HALFWAY, Group.SIGNALS, halfway(), new Vec3(1, 0, 0), SMALL),
                small(CORNER, Group.SIGNALS, corner(), new Vec3(1, 0, 1).unit(), SMALL),
                new TrailerPiece(BOARD, new FrameParts.PlateBoard(), false, slabs.box(new Vec3(-BOARD_WIDE, BOARD_LOW,
                        behind), new Vec3(BOARD_WIDE, frame.rear().bottom(), BOARD_AT))),
                made(NUMBER, new ServiceParts.NumberPlate(), Group.PLATES, Material.ALUMINIUM, false, slabs.box(
                        NUMBER_LOW.plus(new Vec3(0, 0, behind - NUMBER_THICK)), NUMBER_HIGH.plus(new Vec3(0, 0,
                                behind)))),
                made(OVER, new ServiceParts.PlateLamp(), Group.LAMPS, Material.PLASTIC, false, slabs.box(
                        new Vec3(over().x() - ROW_WIDE, over().y() - ROW_HIGH, behind - SMALL_DEEP),
                        new Vec3(over().x() + ROW_WIDE, over().y() + ROW_HIGH, behind))));
    }

    List<TrailerWeld> welds() {
        final double face = back() - thick(new FrameParts.LampBox());
        final double behind = BOARD_AT - thick(new FrameParts.PlateBoard());
        final String rear = ContainerBolster.REAR;
        return List.of(new TrailerWeld(rear, BOX, new Vec3((BOX_IN + BOX_OUT) / 2, LAMP_UP, back())),
                on(BOX, OUTER, new Vec3(OUTER_AT, LAMP_UP, face)), on(BOX, INNER, new Vec3(INNER_AT, LAMP_UP, face)),
                on(BOX, REAR_SIDE, side()), on(rear, MIDDLE, new Vec3(0, ROW_UP, back())),
                on(rear, BESIDE, new Vec3(ROW, ROW_UP, back())), on(ContainerTrailerFrame.MAIN, HALFWAY, halfway()),
                on(ContainerBolster.FRONT, CORNER, corner()), new TrailerWeld(rear, BOARD, new Vec3(0,
                        frame.rear().bottom(), BOARD_AT - 0.1)), on(BOARD, NUMBER, new Vec3((NUMBER_LOW.x()
                        + NUMBER_HIGH.x()) / 2, (NUMBER_LOW.y() + NUMBER_HIGH.y()) / 2, behind)),
                on(BOARD, OVER, new Vec3(over().x(), over().y(), behind)));
    }

    private TrailerWeld on(final String carrier, final String lamp, final Vec3 at) {
        return new TrailerWeld(carrier, lamp, at, Joining.BOLTED);
    }

    /** Its back on the bolster, its rim round the lamps. */
    private TrailerPiece box() {
        final double thick = thick(new FrameParts.LampBox());
        final Slabs slabs = new Slabs();
        return new TrailerPiece(BOX, new FrameParts.LampBox(), true,
                slabs.along(slabs.oblong(BOX_IN, BOX_OUT, BOX_LOW, BOX_HIGH), List.of(), back() - thick, back()),
                slabs.along(slabs.oblong(BOX_IN, BOX_OUT, BOX_LOW, BOX_HIGH), List.of(slabs.oblong(BOX_IN + thick,
                        BOX_OUT - thick, BOX_LOW + thick, BOX_HIGH - thick)), back() - BOX_DEEP, back() - thick));
    }

    private TrailerPiece rear(final String name, final double out, final double face) {
        return made(name, new ServiceParts.RearLamp(), Group.TAIL_LAMPS, Material.PLASTIC, true, new Shapes(ROUND)
                .drum(new Vec3(out, LAMP_UP, face - LAMP_DEEP), new Vec3(out, LAMP_UP, face), LAMP));
    }

    private TrailerPiece row(final String name, final double out) {
        return made(name, new ServiceParts.MarkerLamp(), Group.TAIL_LAMPS, Material.PLASTIC, out > 0, new Slabs().box(
                new Vec3(out - ROW_WIDE, ROW_UP - ROW_HIGH, back() - SMALL_DEEP), new Vec3(out + ROW_WIDE, ROW_UP
                        + ROW_HIGH, back())));
    }

    /** A small round one on a face at {@code at}, {@code out} from it. */
    private TrailerPiece small(final String name, final Group group, final Vec3 at, final Vec3 out,
                               final double round) {
        return made(name, new ServiceParts.MarkerLamp(), group, Material.PLASTIC, true, new Shapes(ROUND).drum(at,
                at.plus(out.times(SMALL_DEEP)), round));
    }

    private TrailerPiece made(final String name, final Leaf<?> kind, final Group group, final Material of,
                              final boolean paired, final Mesh form) {
        return new TrailerPiece(name, kind, group, new Made(of, false), paired, new LinkedHashMap<>(), List.of(form));
    }

    /** On the side of the box, on the beam halfway, on the front bolster's slanting corner; over the number. */
    private Vec3 side() {
        return new Vec3(BOX_OUT, LAMP_UP, back() - BOX_DEEP / 2);
    }

    private Vec3 halfway() {
        return new Vec3(frame.out() + new TrailerBeams(frame).web() / 2, (frame.top() + frame.bottom()) / 2, HALF_WAY);
    }

    private Vec3 corner() {
        final ContainerBolster is = frame.front();
        return new Vec3(is.half() - is.cut() / 2, CORNER_UP, is.front() - is.cut() / 2);
    }

    private Vec3 over() {
        return new Vec3((NUMBER_LOW.x() + NUMBER_HIGH.x()) / 2, NUMBER_HIGH.y() + 2, 0);
    }

    /** Where the rear bolster's back is. */
    private double back() {
        return frame.rear().back();
    }

    private double thick(final Leaf<?> kind) {
        return frame.thick().of(kind);
    }
}
