package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BumperParts;
import melons.innocent.bodyshop.spec.Bumper;
import melons.innocent.bodyshop.spec.BumperHolds;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What holds a truck's bumper, the right ones: a bracket from the crossmember's front to the skin's back, over and
 * under its opening, and a stay from the crossmember's end to its corner.
 *
 * @param bumper the bumper's figures
 * @param face   its skin's outer face
 */
record BumperHolding(Bumper bumper, Faced face) {

    private static final double OFF = 0.05;
    /** How far off the skin what is bolted to it is, that being drawn from flat pieces. */
    private static final double NEAR = 0.15;
    /** How far ahead of the front axle the crossmember's front is. */
    private static final double FRONT = 118.5;
    private static final int ROUND = 24;
    private static final int STEPS = 4;
    /** How far under its plate's upper edge a bracket's web begins, to pass under the bonnet's nose. */
    private static final double DOWN = 6;
    /** How far ahead of its plate the web's hinder edge is where its lower flange begins. */
    private static final double NARROW = 1;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);

    Mesh bracket() {
        final BumperHolds.Bracket is = bumper.holds().bracket();
        final double thick = bumper.thick().of(new BumperParts.BumperBracket());
        final double front = FRONT + OFF + thick;
        final List<Spot> web = new ArrayList<>();
        web.addAll(behind(is.under(), thick));
        web.add(new Spot(ahead(is.under().high(), 0) - is.deep(), is.under().high() + 1));
        web.add(new Spot(ahead(is.over().low(), 0) - is.deep(), is.over().low() - 1));
        web.addAll(behind(is.over(), thick));
        web.add(new Spot(front, is.high() - DOWN));
        web.add(new Spot(front, is.low()));
        web.add(new Spot(front + NARROW, is.under().high()));
        return new Blocks().joined(List.of(
                new Blocks().box(is.out() - is.foot() / 2, is.out() + is.foot() / 2, is.low(), is.high(), FRONT + OFF,
                        front), flange(is.over(), thick), flange(is.under(), thick),
                new Plate(web, List.of(), ACROSS.times(is.out()), new Vec3(0, 0, 1), new Vec3(0, 1, 0), thick)
                        .mesh()));
    }

    Mesh stay() {
        final BumperHolds.Stay is = bumper.holds().stay();
        final double thick = bumper.thick().of(new BumperParts.BumperStay());
        final double half = is.plate() / 2;
        final Vec3 from = new Vec3(is.out() + is.beyond(), is.up(), FRONT + OFF + thick / 2);
        return new Blocks().joined(List.of(
                new Blocks().box(is.out() - half, is.out() + is.beyond() + half / 2, is.up() - is.plate(),
                        is.up() + is.plate(), FRONT + OFF, FRONT + OFF + thick),
                face.sheet(new Traced(List.of(is.far() - half, is.far() + half, is.far() + half, is.far() - half),
                        List.of(is.high() - is.plate(), is.high() - is.plate(), is.high() + is.plate(), is.high()
                                + is.plate())), List.of(), skin() + NEAR, thick),
                new Shapes(ROUND).drum(from, face.at(is.far(), is.high(), skin() + NEAR + thick + is.round()),
                        is.round())));
    }

    /** Where the bracket is on the crossmember, and where on the skin; and the stay, likewise. */
    Vec3 foot() {
        final BumperHolds.Bracket is = bumper.holds().bracket();
        return new Vec3(is.out(), (is.low() + is.high()) / 2, FRONT);
    }

    Vec3 behind() {
        final BumperHolds.Bracket is = bumper.holds().bracket();
        return face.at(is.out(), (is.under().low() + is.under().high()) / 2, skin());
    }

    Vec3 end() {
        return new Vec3(bumper.holds().stay().out(), foot().y(), FRONT);
    }

    Vec3 corner() {
        return face.at(bumper.holds().stay().far(), bumper.holds().stay().high(), skin());
    }

    private Mesh flange(final BumperHolds.Upright is, final double thick) {
        final double out = bumper.holds().bracket().out();
        final double half = bumper.holds().bracket().wide() / 2;
        return face.sheet(new Traced(List.of(out - half, out + half, out + half, out - half),
                List.of(is.low(), is.low(), is.high(), is.high())), List.of(), skin() + NEAR, thick);
    }

    /** The web's edge behind a flange, up. */
    private List<Spot> behind(final BumperHolds.Upright is, final double thick) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k <= STEPS; k++) {
            final double up = is.low() + (is.high() - is.low()) * k / STEPS;
            all.add(new Spot(ahead(up, skin() + NEAR + thick), up));
        }
        return all;
    }

    /** How far ahead the face is behind which the bracket is, {@code up}; or {@code deep} under it. */
    private double ahead(final double up, final double deep) {
        return face.at(bumper.holds().bracket().out(), up, deep).z();
    }

    private double skin() {
        return bumper.thick().of(new BumperParts.BumperSkin());
    }
}
