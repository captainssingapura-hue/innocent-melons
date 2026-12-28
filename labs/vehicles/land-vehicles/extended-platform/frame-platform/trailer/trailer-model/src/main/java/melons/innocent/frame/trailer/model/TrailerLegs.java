package melons.innocent.frame.trailer.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.LandingLegs;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * A container trailer's landing legs: each side an outer tube bolted to its bracket by the wings on it, an inner one in
 * that, and a foot free to tip under it; a channel between the two, and the shaft that turns both, a crank hinged on
 * its left end. The gears and the screws within them are not made.
 *
 * @param frame the frame they are under
 */
record TrailerLegs(ContainerTrailerFrame frame) {

    static final String LEG = "landing leg";
    static final String SLIDE = "landing leg slide";
    static final String FOOT = "landing leg foot";
    static final String BRACE = "landing leg brace";
    static final String SHAFT = "landing leg shaft";
    static final String CRANK = "landing leg crank";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    private static final double ROOM = 0.03;
    /** The outer tube's wall, and the collar round its lower end: how far out of it, how high. */
    private static final double WALL = 0.42;
    private static final double LID = 0.5;
    private static final double COLLAR = 0.35;
    private static final double COLLAR_HIGH = 3.7;
    /** Its wings: how far ahead and behind, from how high, and where they narrow. */
    private static final double WING = 11.8;
    private static final double WING_LOW = 77.8;
    private static final double WING_NARROW = 88.9;
    /** The inner tube: half its width, its wall, how long it is, how far over the foot's underside it begins. */
    private static final double SLIDE_HALF = 6.55;
    private static final double SLIDE_WALL = 0.4;
    private static final double SLIDE_LONG = 52;
    private static final double SLIDE_UP = 8.4;
    private static final double TONGUE_LOW = 1.2;
    private static final double TONGUE_WIDE = 3;
    private static final double TONGUE_LONG = 4;
    /** The foot: its plate, half its width, its length to where it turns up and all, its cheeks and its pin. */
    private static final double SOLE = 0.8;
    private static final double SOLE_WIDE = 12.7;
    private static final double SOLE_FLAT = 12.4;
    private static final double SOLE_LONG = 15.4;
    private static final double TURNED_UP = 2.4;
    private static final double CHEEK = 6.6;
    private static final double CHEEK_THICK = 0.64;
    private static final double CHEEK_HIGH = 7.6;
    private static final double PIN_UP = 4.7;
    private static final double PIN = 1.6;
    /** The brace: how high, how deep, its sheet. */
    private static final double BRACE_LOW = 44.4;
    private static final double BRACE_HIGH = 54.7;
    private static final double BRACE_HALF = 2;
    private static final double BRACE_THICK = 0.476;
    /** The shaft, a tube: how far round and its bore, where its ends are, the collar outside the left leg. */
    private static final double ROD = 1.67;
    private static final double BORE = 1.25;
    private static final double RIGHT_END = 70;
    private static final double LEFT_END = 95.3;
    private static final double BOSS = 2.6;
    private static final double BOSS_LONG = 4.6;

    List<TrailerPiece> pieces() {
        return List.of(leg(), slide(), foot(), brace(), shaft(), new LegCrank(new Vec3(-LEFT_END, legs().shaft(),
                legs().along()), ROD).piece(CRANK));
    }

    List<TrailerWeld> welds() {
        final LandingLegs is = legs();
        final double in = is.out() - is.wide() / 2;
        final double pin = is.stands() + PIN_UP + PIN;
        return List.of(
                new TrailerWeld(TrailerLegBrackets.BRACKET, LEG, new Vec3(is.bracket(), WING_NARROW, is.along()
                        + WING - 0.1), Joining.BOLTED),
                new TrailerWeld(LEG, SLIDE, new Vec3(is.out() - SLIDE_HALF, is.low() + 5, is.along()),
                        Joining.SLIDING),
                new TrailerWeld(SLIDE, FOOT, new Vec3(is.out(), pin, is.along()), Joining.HINGE),
                new TrailerWeld(LEG, BRACE, new Vec3(in, BRACE_LOW + 5, is.along() + BRACE_HALF - 0.1),
                        Joining.BOLTED),
                new TrailerWeld(LEG, SHAFT, new Vec3(in + WALL / 2, is.shaft() + ROD, is.along()), Joining.SPLINED),
                new TrailerWeld(SHAFT, CRANK, new Vec3(-LEFT_END + LegCrank.HINGE, is.shaft(), is.along() + ROD),
                        Joining.HINGE));
    }

    private LandingLegs legs() {
        return frame.legs();
    }

    /** The outer tube, its lid, its collar and its wings; holes through for the shaft. */
    private TrailerPiece leg() {
        final LandingLegs is = legs();
        final double half = is.wide() / 2;
        final double in = is.out() - half;
        final double far = is.out() + half;
        final double z = is.along();
        final Slabs slabs = new Slabs();
        final List<List<Spot>> hole = List.of(new Outlines(ROUND).circle(new Spot(z, is.shaft()), ROD + ROOM));
        final List<Spot> wall = slabs.oblong(z - half, z + half, is.low(), is.top());
        final List<Spot> wings = List.of(new Spot(z - half, WING_LOW), new Spot(z + half, WING_LOW),
                new Spot(z + WING, WING_NARROW), new Spot(z + WING, is.top()), new Spot(z - WING, is.top()),
                new Spot(z - WING, WING_NARROW));
        return piece(LEG, new ServiceParts.LandingLeg(), true, slabs.across(wall, hole, in, in + WALL),
                slabs.across(wall, hole, far - WALL, far), slabs.across(wings, hole, is.bracket(), in),
                slabs.box(new Vec3(in + WALL, is.low(), z - half), new Vec3(far - WALL, is.top(), z - half + WALL)),
                slabs.box(new Vec3(in + WALL, is.low(), z + half - WALL), new Vec3(far - WALL, is.top(), z + half)),
                slabs.box(new Vec3(in, is.top(), z - half), new Vec3(far, is.top() + LID, z + half)),
                slabs.up(square(half + COLLAR), List.of(square(half)), is.low(), is.low() + COLLAR_HIGH));
    }

    /** The inner tube, closed below, and the tongue under it that the foot's pin goes through. */
    private TrailerPiece slide() {
        final LandingLegs is = legs();
        final double low = is.stands() + SLIDE_UP;
        final Slabs slabs = new Slabs();
        return piece(SLIDE, new ServiceParts.LegSlide(), true,
                slabs.up(square(SLIDE_HALF), List.of(square(SLIDE_HALF - SLIDE_WALL)), low + SOLE, low + SLIDE_LONG),
                slabs.up(square(SLIDE_HALF), List.of(), low, low + SOLE),
                slabs.across(slabs.oblong(is.along() - TONGUE_LONG, is.along() + TONGUE_LONG, is.stands() + TONGUE_LOW,
                        low), List.of(new Outlines(ROUND).circle(new Spot(is.along(), is.stands() + PIN_UP), PIN
                        + ROOM)), is.out() - TONGUE_WIDE, is.out() + TONGUE_WIDE));
    }

    private TrailerPiece foot() {
        final LandingLegs is = legs();
        final double low = is.stands();
        final double z = is.along();
        final Slabs slabs = new Slabs();
        final List<Spot> sole = new BentStrip(List.of(new Spot(z - SOLE_LONG, low + TURNED_UP), new Spot(z - SOLE_FLAT,
                low), new Spot(z + SOLE_FLAT, low), new Spot(z + SOLE_LONG, low + TURNED_UP)), SOLE).outline();
        final List<Spot> cheek = List.of(new Spot(z - SOLE_FLAT + 1, low + SOLE), new Spot(z + SOLE_FLAT - 1, low
                + SOLE), new Spot(z + SLIDE_HALF, low + CHEEK_HIGH), new Spot(z - SLIDE_HALF, low + CHEEK_HIGH));
        return piece(FOOT, new ServiceParts.LandingFoot(), true, slabs.across(sole, is.out() - SOLE_WIDE, is.out()
                        + SOLE_WIDE), slabs.across(cheek, is.out() - CHEEK - CHEEK_THICK, is.out() - CHEEK),
                slabs.across(cheek, is.out() + CHEEK, is.out() + CHEEK + CHEEK_THICK),
                new Shapes(ROUND).drum(new Vec3(is.out() - CHEEK, low + PIN_UP, z), new Vec3(is.out() + CHEEK,
                        low + PIN_UP, z), PIN));
    }

    private TrailerPiece brace() {
        final LandingLegs is = legs();
        final double reach = is.out() - is.wide() / 2;
        return piece(BRACE, new ServiceParts.LegBrace(), false, new Slabs().across(new Slabs().channel(is.along()
                + BRACE_HALF, is.along() - BRACE_HALF, BRACE_LOW, BRACE_HIGH, BRACE_THICK), -reach, reach));
    }

    private TrailerPiece shaft() {
        final LandingLegs is = legs();
        final double outer = is.out() + is.wide() / 2 + ROOM;
        return piece(SHAFT, new ServiceParts.LegShaft(), false, new Sleeve(at((RIGHT_END - LEFT_END) / 2), ACROSS,
                RIGHT_END + LEFT_END, ROD, BORE, ROUND).mesh(), new Sleeve(at(-outer - BOSS_LONG / 2), ACROSS,
                BOSS_LONG, BOSS, ROD, ROUND).mesh());
    }

    /** On the shaft's middle line, so far {@code out}. */
    private Vec3 at(final double out) {
        return new Vec3(out, legs().shaft(), legs().along());
    }

    /** A square about the leg's middle, from above. */
    private List<Spot> square(final double half) {
        return new Slabs().oblong(legs().out() - half, legs().out() + half, legs().along() - half, legs().along()
                + half);
    }

    private TrailerPiece piece(final String name, final Leaf<?> kind, final boolean paired, final Mesh... forms) {
        return new TrailerPiece(name, kind, Group.COUPLING, new Made(Material.STEEL, false), paired,
                new LinkedHashMap<>(), List.of(forms));
    }
}
