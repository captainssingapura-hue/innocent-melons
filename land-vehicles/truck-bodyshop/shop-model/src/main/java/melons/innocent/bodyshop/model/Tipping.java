package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.Place;

/**
 * A bonnet's going forward on its hinges, as far as it is tipped: about a line straight across through their pins.
 *
 * @param bonnet its figures
 */
record Tipping(Bonnet bonnet) {

    /** Where {@code place}, one on it shut, goes. */
    Vec3 of(final Vec3 place) {
        final Place pin = bonnet.hang().pin();
        final double turn = Math.toRadians(bonnet.tipped());
        final double up = place.y() - pin.up();
        final double along = place.z() - pin.along();
        return bonnet.tipped() == 0 ? place : new Vec3(place.x(),
                pin.up() + up * Math.cos(turn) - along * Math.sin(turn),
                pin.along() + along * Math.cos(turn) + up * Math.sin(turn));
    }

    /** The same with a whole form. */
    Mesh of(final Mesh form) {
        final Vec3 nought = of(new Vec3(0, 0, 0));
        return new Mesh(form.points().stream().map(this::of).toList(),
                form.facings().stream().map(f -> of(f).minus(nought)).toList(), form.corners(),
                form.ons().stream().map(this::of).toList());
    }
}
