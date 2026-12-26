package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.vehiclelab.forms.Pressing;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A curved face that sheets are cut to lie on or under, their edges bare.
 *
 * @param face    the face
 * @param outward roughly the way it faces
 * @param fine    how finely what lies on it is cut
 */
record Faced(Pressing.Laid face, Vec3 outward, double fine) {

    /** A sheet, {@code outline} with {@code holes} in it, {@code deep} under the face and {@code thick}. */
    Mesh sheet(final Traced outline, final List<Traced> holes, final double deep, final double thick) {
        return new Pressing(drawn(outline), holes.stream().map(this::drawn).toList(), under(deep), outward, thick,
                thick, thick, fine, fine).mesh();
    }

    /** The place {@code deep} under it at {@code on} and {@code up}. */
    Vec3 at(final double on, final double up, final double deep) {
        return under(deep).at(new Spot(on, up));
    }

    /** The way it faces there. */
    Vec3 out(final double on, final double up) {
        return under(0).out(new Spot(on, up));
    }

    /** The face so far under it: under one that is itself under another, simply that much further under that. */
    Under under(final double deep) {
        return face instanceof Under so ? new Under(so.face(), so.outward(), so.deep() + deep)
                : new Under(face, outward, deep);
    }

    List<Spot> drawn(final Traced from) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < from.on().size(); k++) {
            all.add(new Spot(from.on().get(k), from.up().get(k)));
        }
        return all;
    }
}
