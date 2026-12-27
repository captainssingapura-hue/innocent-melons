package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.BonnetRibs;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Sheet;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * A truck's bonnet, made from its figures: its shell, its wings and its nose, moulded and bonded together; the grille
 * and the headlamps in that; the arms it tips by, and with those as far as it is tipped; and what those turn in and
 * what it lies on, which stay.
 *
 * @param bonnet its figures
 */
public record BonnetMade(Bonnet bonnet) {

    static final String SHELL = "bonnet shell";
    static final String WING = "bonnet wing";
    static final String NOSE = "grille surround";
    static final String ARM = "bonnet hinge arm";
    /** What is bolted to the truck, and to its cab; and where. */
    public static final String BRACKET = "bonnet hinge bracket";
    public static final String REST = "bonnet rest";
    public static final String FRAME = "frame";
    public static final String CAB = "cab";
    static final String RUBBER = "bonnet rest rubber";

    /** The day cab's, shut. */
    public BonnetMade() {
        this(new Bonnet());
    }

    /** It as its parts and how they are joined; its rests apart from the rest of it when it is not shut. */
    public Platform platform() {
        return pieced().platform();
    }

    /** It put together, in the truck's frame. */
    public Assembled assembled() {
        return pieced().assembled();
    }

    private Pieced pieced() {
        final BonnetHanging hanging = new BonnetHanging(bonnet);
        final BonnetNose nose = new BonnetNose(bonnet);
        final Tipping tipping = new Tipping(bonnet);
        final HeadlampMade lamp = new HeadlampMade(bonnet);
        final GrilleMade grille = new GrilleMade(bonnet);
        final List<Piece> pieces = new ArrayList<>(List.of(
                moulded(SHELL, new BonnetParts.BonnetShell(), false, shell()),
                moulded(WING, new BonnetParts.BonnetWing(), true, lamp.wing()),
                moulded(NOSE, new BonnetParts.GrilleSurround(), false, nose.mesh()),
                new Piece(ARM, new BonnetParts.BonnetHingeArm(), true, Material.STEEL, tipping.of(hanging.arm())),
                new Piece(BRACKET, new BonnetParts.BonnetHingeBracket(), true, Material.STEEL, hanging.bracket()),
                new Piece(REST, new BonnetParts.BonnetRest(), true, Material.STEEL, hanging.rest()),
                new Piece(RUBBER, new BonnetParts.BonnetRestRubber(), true, Material.RUBBER, hanging.rubber())));
        Stream.concat(grille.pieces().stream(), lamp.pieces().stream()).forEach(p -> pieces.add(new Piece(p.name(),
                p.group(), p.kind(), p.paired(), p.of(), tipping.of(p.form()))));
        final List<Joint> joints = new ArrayList<>(List.of(
                new Joint(SHELL, WING, tipping.of(at(seam())), Joining.BONDED),
                new Joint(SHELL, NOSE, tipping.of(nose.top()), Joining.BONDED),
                new Joint(NOSE, ARM, tipping.of(hanging.bolted()), Joining.BOLTED),
                new Joint(ARM, BRACKET, hanging.pin(), Joining.HINGE),
                new Joint(REST, RUBBER, hanging.shelf(), Joining.BOLTED)));
        Stream.concat(grille.joints().stream(), lamp.joints().stream()).forEach(j -> joints.add(new Joint(j.carrier(),
                j.carried(), tipping.of(j.at()), j.joining())));
        if (bonnet.tipped() == 0) {
            joints.add(new Joint(RUBBER, SHELL, hanging.under(), Joining.SEATED));
        }
        return new Pieced("The truck's bonnet", SHELL, pieces, joints, List.of(
                new Pieced.Held(BRACKET, FRAME, hanging.foot()), new Pieced.Held(REST, CAB, hanging.onCab())));
    }

    private Piece moulded(final String name, final Leaf<?> kind, final boolean paired, final Mesh form) {
        return new Piece(name, Group.BODYWORK, kind, paired, Material.FIBRE, new Tipping(bonnet).of(form));
    }

    private Mesh shell() {
        final BonnetRibs ribs = bonnet.ribs();
        return new Sheet(ribs.along().stream().map(at -> at(ribs.over(at))).toList(),
                bonnet.thick().of(new BonnetParts.BonnetShell())).mesh();
    }

    /** Halfway along where the right wing is bonded on. */
    private Place seam() {
        return bonnet.ribs().over(0).getFirst();
    }

    private List<Vec3> at(final List<Place> places) {
        return places.stream().map(this::at).toList();
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
