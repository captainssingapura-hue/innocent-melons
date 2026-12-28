package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

/**
 * Ground under a surface, as a form that is asked: within a box's footprint, solid from the box's bottom up to the
 * surface. How far off its top is, is reckoned square to the slope there, so it never says more room than there is.
 * Over a pit dug in it that is as far as the nearest of the pit's floor and sides, where that is further than the
 * ground as it lies.
 */
public record Heaped(Bounds box, Surface top) implements Form, Scalar {

    @Override
    public Off off(final Spot spot) {
        final double across = Math.clamp(spot.across(), box.least().across(), box.most().across());
        final double along = Math.clamp(spot.along(), box.least().along(), box.most().along());
        Spot faces = top.leaning(across, along);
        double over = (spot.up() - top.bare(across, along)) * faces.up();
        for (final Dug pit : top.pits()) {
            if (pit.holds(across, along)) {
                final Off in = pit.off(new Spot(across, spot.up(), along));
                faces = in.far() > over ? in.out() : faces;
                over = Math.max(over, in.far());
            }
        }
        final double beside = Math.hypot(spot.across() - across, spot.along() - along);
        if (beside > 0) {
            // beside its footprint: as far as its side is, or its top where that is further
            final Spot away = new Spot(spot.across() - across, 0, spot.along() - along).unit();
            return over > beside ? new Off(over, faces) : new Off(beside, away);
        }
        final double under = box.least().up() - spot.up();
        return under > 0 ? new Off(under, new Spot(0, -1, 0)) : new Off(over, faces);
    }

    /** With only what is dug there: beside its footprint, what is dug at the nearest of that. */
    @Override
    public Heaped within(final Bounds place) {
        return new Heaped(box, top.within(new Bounds(on(place.least()), on(place.most()))));
    }

    private Spot on(final Spot spot) {
        return new Spot(Math.clamp(spot.across(), box.least().across(), box.most().across()), spot.up(), Math.clamp(spot
                .along(), box.least().along(), box.most().along()));
    }
}
