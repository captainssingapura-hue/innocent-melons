package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Coil;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What keeps a fifth wheel's jaws shut and lets them open: a yoke round them, its shaft ahead through the rim to a nut
 * the wear is taken up by; a spring that pushes it back over them; a lever under the deck that draws it ahead; and the
 * handle that is pulled by, out on the driver's side. Shut, as made. Shaped after its maker's pictures.
 *
 * @param at   the middle of the fifth wheel's top, where the trailer's pin is
 * @param size how big the fifth wheel is
 */
record JawLock(Vec3 at, FifthWheelSize size) {

    private static final int ROUND = 40;
    /** The yoke: how far out it reaches, how thick it is, from where back to where, how deep, and how far down. */
    private static final double OUT = 11.3;
    private static final double THICK = 1.1;
    private static final double BAR = 2.2;
    private static final double FRONT = 12;
    private static final double BACK = -9.6;
    private static final double DEEP = 4.6;
    /** How far under the top its middle and its shaft's is, how far round that is by the yoke and past the spring. */
    private static final double DOWN = 5;
    private static final double SLEEVE = 2.2;
    private static final double SHAFT = 1.4;
    private static final double SEAT = 20;
    private static final double PAST = 4.5;
    /** The spring's wire, and how many times round it goes. */
    private static final double WIRE = 0.4;
    private static final double TURNS = 10;
    /** The lever: where it turns, where its far corner is, where the handle is hooked in, where it moves the shaft. */
    private static final Spot TURNS_AT = new Spot(5, 25.6);
    private static final Spot CORNER = new Spot(-9, 25.6);
    private static final Spot HOOK = new Spot(-1, 12.6);
    private static final Spot MOVES = new Spot(0, 17);
    private static final double LEVER_DOWN = 8.9;
    private static final double LEVER = 0.9;
    private static final double TIP = 2;
    private static final double BOLT = 0.9;
    private static final double ROOM = 0.05;
    /** The handle's rod, and how far down it runs. */
    private static final double ROD = 0.6;
    private static final double ROD_DOWN = 10.4;

    /** The yoke, its shaft, the washer and the nut on that, and the peg the lever moves it by. */
    List<Mesh> yoke() {
        final Shapes shapes = new Shapes(ROUND);
        final double in = OUT - THICK;
        final double rim = size.ahead();
        return List.of(new Plate(List.of(new Spot(-OUT, BACK), new Spot(-in, BACK), new Spot(-in, FRONT - BAR),
                new Spot(in, FRONT - BAR), new Spot(in, BACK), new Spot(OUT, BACK), new Spot(OUT, FRONT - 1.5),
                new Spot(OUT - 1.5, FRONT), new Spot(1.5 - OUT, FRONT), new Spot(-OUT, FRONT - 1.5)), List.of(),
                on(new Spot(0, 0), DOWN), FifthWheel.RIGHT, FifthWheel.AHEAD, DEEP).mesh(),
                along(shapes, FRONT, SEAT, SLEEVE), along(shapes, SEAT, rim + PAST, SHAFT),
                along(shapes, rim + ROOM, rim + 0.5, 2.7), along(new Shapes(6), rim + 0.55, rim + 2.3, 2.3),
                shapes.drum(on(MOVES, DOWN), on(MOVES, LEVER_DOWN + LEVER), BOLT));
    }

    private Mesh along(final Shapes shapes, final double from, final double to, final double round) {
        return shapes.drum(on(new Spot(0, from), DOWN), on(new Spot(0, to), DOWN), round);
    }

    /** The spring round its shaft, from the sleeve to the rim. */
    Mesh spring() {
        return new Coil(on(new Spot(0, SEAT + ROOM), DOWN), on(new Spot(0, size.ahead() - size.rib() - 2 * ROOM),
                DOWN), SHAFT + WIRE + 0.4, WIRE, TURNS).mesh(new Shapes(12));
    }

    /** The lever, and the bolt it turns on. */
    List<Mesh> lever() {
        final Outlines outlines = new Outlines(ROUND);
        final List<Spot> round = new ArrayList<>();
        List.of(TURNS_AT, CORNER, HOOK).forEach(s -> round.addAll(outlines.circle(s, TIP)));
        final List<List<Spot>> holes = new ArrayList<>();
        holes.add(outlines.circle(TURNS_AT, BOLT + ROOM));
        holes.add(outlines.circle(MOVES, BOLT + ROOM));
        holes.add(outlines.circle(HOOK, ROD + ROOM));
        return List.of(new Plate(new Hull(round).outline(), holes, on(new Spot(0, 0), LEVER_DOWN), FifthWheel.RIGHT,
                FifthWheel.AHEAD, LEVER).mesh(), new Shapes(ROUND).drum(on(TURNS_AT, size.deck()), on(TURNS_AT,
                LEVER_DOWN + LEVER / 2 + ROOM), BOLT), new Shapes(6).drum(on(TURNS_AT, LEVER_DOWN + LEVER / 2 + ROOM),
                on(TURNS_AT, LEVER_DOWN + LEVER / 2 + 1), 1.6 * BOLT));
    }

    /** The handle: a rod hooked in the lever, out under the rim to a loop for a hand. */
    Mesh handle() {
        final double out = size.over() / 2;
        final List<Vec3> corners = List.of(on(HOOK, LEVER_DOWN - LEVER), on(HOOK, ROD_DOWN),
                on(new Spot(1 - out, 16.5), ROD_DOWN), on(new Spot(-out - 7, 11), ROD_DOWN),
                on(new Spot(-out - 7, 23.5), ROD_DOWN), on(new Spot(0.4 - out, 17.7), ROD_DOWN));
        return new Shapes(16).pipe(new Bends(corners, 1.6).course().through(), ROD);
    }

    /** Where the yoke's shaft goes through the rim, where the lever turns, and where the handle is hooked in it. */
    Vec3 through() {
        return on(new Spot(0, size.ahead()), DOWN);
    }

    Vec3 turns() {
        return on(TURNS_AT, size.deck());
    }

    Vec3 hooked() {
        return on(HOOK, LEVER_DOWN);
    }

    /** The place {@code spot} out and ahead of the trailer's pin, {@code down} under the top. */
    private Vec3 on(final Spot spot, final double down) {
        return at.plus(new Vec3(spot.u(), -down, spot.v()));
    }
}
