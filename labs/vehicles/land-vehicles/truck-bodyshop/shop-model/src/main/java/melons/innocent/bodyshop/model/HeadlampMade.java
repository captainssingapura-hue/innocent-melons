package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.LampLines;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.bodyshop.spec.WingFace;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A bonnet's wings and the headlamps in them, the right ones, shut: a lamp's bowl behind its opening, a clear lens
 * flush in that, two beams and an amber lamp for turning.
 *
 * @param bonnet the bonnet's figures
 */
record HeadlampMade(Bonnet bonnet) {

    static final String HOUSING = "headlamp housing";
    static final String LENS = "headlamp lens";
    static final String NEAR = "low beam";
    static final String FAR = "high beam";
    static final String TURN = "front turn lamp";
    private static final Vec3 OUT = new Vec3(1, 1, 0.5);
    private static final double FINE = 3;
    /** How closely the lamp's outline is followed. */
    private static final double CLOSE = 1.5;
    /** How far under the wing the amber lamp is, and how thick. */
    private static final double DEEP = 1.2;
    private static final double THICK = 0.8;

    /** The right wing, the lamp's opening in it. */
    Mesh wing() {
        final WingFace face = bonnet.wing();
        final Traced round = new Traced(List.of(face.back(), face.front(), face.front(), face.back()),
                List.of(0.0, 0.0, WingFace.END, WingFace.END));
        return new Faced(new Under(s -> at(face.at(s.u(), s.v())), OUT, -thick() / 2), OUT, FINE)
                .sheet(round, List.of(opening(face)), 0, thick());
    }

    List<Piece> pieces() {
        final LampForms forms = forms();
        final LampLines lamp = bonnet.lamp();
        return List.of(
                piece(HOUSING, Group.TRIM, new ServiceParts.LampHousing(), forms.housing()),
                piece(LENS, Group.GLASS, new ServiceParts.LampLens(), forms.lens()),
                piece(NEAR, Group.LAMPS, new ServiceParts.LampBeam(), forms.beam(lamp.near())),
                piece(FAR, Group.LAMPS, new ServiceParts.LampBeam(), forms.beam(lamp.far())),
                piece(TURN, Group.SIGNALS, new ServiceParts.TurnLamp(), forms.bar(lamp.turn(), DEEP, THICK)));
    }

    /** What holds them, the housing on the wing. */
    List<Joint> joints() {
        final LampForms forms = forms();
        final LampLines lamp = bonnet.lamp();
        return List.of(
                new Joint(BonnetMade.WING, HOUSING, forms.rim(), Joining.BOLTED),
                new Joint(HOUSING, LENS, forms.rim(), Joining.BONDED),
                new Joint(HOUSING, NEAR, forms.back(lamp.near().along(), lamp.near().up()), Joining.BOLTED),
                new Joint(HOUSING, FAR, forms.back(lamp.far().along(), lamp.far().up()), Joining.BOLTED),
                new Joint(HOUSING, TURN, forms.back(lamp.turn().on().getFirst(), lamp.turn().up().getFirst()),
                        Joining.BOLTED));
    }

    /** The lamp's forms, on the wing as it is seen from the side, each place on that worked out but once. */
    private LampForms forms() {
        final WingFace face = bonnet.wing();
        final Map<Spot, Vec3> known = new HashMap<>();
        final Faced on = new Faced(new Under(seen -> known.computeIfAbsent(seen, s -> {
            final WingFace.Counted is = face.counted(s.u(), s.v());
            return at(face.at(is.rib(), is.down()));
        }), OUT, -thick() / 2), OUT, FINE);
        return new LampForms(on, bonnet.lamp().outline(), bonnet.lamp().cup(), thick());
    }

    /** The lamp's outline as the wing is counted, followed closely. */
    private Traced opening(final WingFace face) {
        final Traced seen = bonnet.lamp().cup().round(bonnet.lamp().outline(), 0);
        final List<Double> rib = new ArrayList<>();
        final List<Double> down = new ArrayList<>();
        final int all = seen.on().size();
        for (int k = 0; k < all; k++) {
            final double on = seen.on().get((k + 1) % all) - seen.on().get(k);
            final double up = seen.up().get((k + 1) % all) - seen.up().get(k);
            final int steps = Math.max(1, (int) Math.ceil(Math.hypot(on, up) / CLOSE));
            for (int s = 0; s < steps; s++) {
                final WingFace.Counted is = face.counted(seen.on().get(k) + on * s / steps, seen.up().get(k)
                        + up * s / steps);
                rib.add(is.rib());
                down.add(is.down());
            }
        }
        return new Traced(rib, down);
    }

    private double thick() {
        return bonnet.thick().of(new BonnetParts.BonnetWing());
    }

    private Piece piece(final String name, final Group group, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, group, kind, true, Material.PLASTIC, form);
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
