package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.bodyshop.spec.Bumper;
import melons.innocent.bodyshop.spec.LampLines;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * A truck's front bumper, made from its figures: its skin, the bezel and the net at the opening in that, the fog lamps
 * in its corners, and what holds it to the frame; where it stands in the truck's frame.
 *
 * @param bumper its figures
 */
public record BumperMade(Bumper bumper) {

    /** What it is held to the frame by, each paired; and where on those. */
    public static final String BRACKET = "bumper bracket";
    public static final String STAY = "bumper stay";
    public static final String FRAME = "frame";
    static final String SKIN = "bumper";
    static final String BEZEL = "bumper bezel";
    static final String SCREEN = "bumper screen";
    static final String FOG = "fog lamp housing";
    static final String LENS = "fog lamp lens";
    static final String BEAM = "fog beam";
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double FINE = 5;
    private static final double OFF = 0.05;
    /** A fog lamp's beam: how far round, how long, how far under the skin. */
    private static final double BEAM_ROUND = 2.6;
    private static final double BEAM_LONG = 2;
    private static final double BEAM_IN = 2.5;

    /** The day cab's. */
    public BumperMade() {
        this(new Bumper());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        return pieced().platform();
    }

    /** It put together, in the truck's frame. */
    public Assembled assembled() {
        return pieced().assembled();
    }

    private Pieced pieced() {
        final BumperHolding holding = new BumperHolding(bumper, face());
        final LampForms fog = fog();
        final Place at = bumper.lines().fog();
        final Traced mouth = bumper.lines().mouth();
        final Vec3 edge = face().at(mouth.on().getFirst(), mouth.up().getFirst(), 0);
        return new Pieced("The truck's bumper", SKIN, List.of(
                new Piece(SKIN, Group.BODYWORK, new BumperParts.BumperSkin(), false, Material.STEEL, skin()),
                new Piece(BEZEL, Group.TRIM, new BumperParts.BumperBezel(), false, Material.PLASTIC, bezel()),
                new Piece(SCREEN, Group.TRIM, new BumperParts.BumperScreen(), false, Material.ALUMINIUM, screen()),
                new Piece(BRACKET, new BumperParts.BumperBracket(), true, Material.STEEL, holding.bracket()),
                new Piece(STAY, new BumperParts.BumperStay(), true, Material.STEEL, holding.stay()),
                new Piece(FOG, Group.TRIM, new ServiceParts.LampHousing(), true, Material.PLASTIC, fog.housing()),
                new Piece(LENS, Group.GLASS, new ServiceParts.LampLens(), true, Material.PLASTIC, fog.lens()),
                new Piece(BEAM, Group.LAMPS, new ServiceParts.LampBeam(), true, Material.PLASTIC, fog.beam(
                        new LampLines.Beam(at.across(), at.up(), BEAM_ROUND, BEAM_LONG, BEAM_IN)))),
                List.of(new Joint(SKIN, BEZEL, edge, Joining.BOLTED), new Joint(SKIN, SCREEN, edge, Joining.BOLTED),
                        new Joint(SKIN, BRACKET, holding.behind(), Joining.BOLTED),
                        new Joint(SKIN, STAY, holding.corner(), Joining.BOLTED),
                        new Joint(SKIN, FOG, fog.rim(), Joining.BOLTED),
                        new Joint(FOG, LENS, fog.rim(), Joining.BONDED),
                        new Joint(FOG, BEAM, fog.back(at.across(), at.up()), Joining.BOLTED)),
                List.of(new Pieced.Held(BRACKET, FRAME, holding.foot()), new Pieced.Held(STAY, FRAME, holding.end())));
    }

    private Mesh skin() {
        final Traced lamp = bumper.lines().lamp();
        return face().sheet(bumper.lines().outline(), List.of(bumper.lines().mouth(), lamp, left(lamp)), 0, thick());
    }

    /** The bezel: a rim on the skin's face round the opening, and over its edge. */
    private Mesh bezel() {
        final double thick = bumper.thick().of(new BumperParts.BumperBezel());
        final Traced mouth = bumper.lines().mouth();
        return face().sheet(mouth.grown(bumper.rim().out()), List.of(mouth.grown(-bumper.rim().in())), -thick - OFF,
                thick);
    }

    /** The net, against the skin's back. */
    private Mesh screen() {
        final double thick = bumper.thick().of(new BumperParts.BumperScreen());
        final Faced face = face();
        final List<Spot> within = face.drawn(bumper.lines().mouth().grown(bumper.rim().in()));
        return new Wires(within, face.under(thick() + OFF + 1.5 * thick), bumper.mesh(), thick).mesh(AHEAD);
    }

    private LampForms fog() {
        return new LampForms(new Faced(face().face(), AHEAD, FINE / 2), bumper.lines().lamp(), bumper.cup(), thick());
    }

    /** Its skin's outer face, by how far round and how high. */
    private Faced face() {
        return new Faced(s -> {
            final Place at = bumper.lines().at(s.u(), s.v());
            return new Vec3(at.across(), at.up(), at.along());
        }, AHEAD, FINE);
    }

    private Traced left(final Traced right) {
        return new Traced(right.on().stream().map(x -> -x).toList().reversed(), right.up().reversed());
    }

    private double thick() {
        return bumper.thick().of(new BumperParts.BumperSkin());
    }
}
