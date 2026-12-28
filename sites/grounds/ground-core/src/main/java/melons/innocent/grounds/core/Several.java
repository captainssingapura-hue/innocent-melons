package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Form;

import java.util.List;

/**
 * One solid made of several beside each other, none of which is hollow: as far off as the nearest of them. Of those
 * that are further off than one already asked only the box is looked at.
 */
public record Several(List<Faceted> all) implements Form {

    public Several {
        all = List.copyOf(all);
    }

    /** All that is under {@code flats} down to a level. */
    public Several(final List<Flat> flats, final double level) {
        this(flats.stream().map(flat -> new Faceted(flat.down(level))).toList());
    }

    /** The box round all of it. */
    public Bounds bounds() {
        return all.stream().map(Faceted::bounds).reduce(Bounds::and).orElseThrow();
    }

    @Override
    public Off off(final Spot spot) {
        Off nearest = new Off(Double.POSITIVE_INFINITY, new Spot(0, 1, 0));
        for (final Faceted one : all) {
            if (beyond(one.bounds(), spot) < nearest.far() && one.least(spot) < nearest.far()) {
                final Off off = one.off(spot);
                nearest = off.far() < nearest.far() ? off : nearest;
            }
        }
        return nearest;
    }

    @Override
    public List<Form> pieces() {
        return List.copyOf(all);
    }

    @Override
    public Several within(final Bounds box) {
        return new Several(all.stream().filter(one -> one.bounds().overlaps(box)).toList());
    }

    /** How far off a box is; less than nothing, within it, by no more than its nearest side is. */
    private double beyond(final Bounds box, final Spot spot) {
        final double across = Math.max(box.least().across() - spot.across(), spot.across() - box.most().across());
        final double up = Math.max(box.least().up() - spot.up(), spot.up() - box.most().up());
        final double along = Math.max(box.least().along() - spot.along(), spot.along() - box.most().along());
        final double most = Math.max(across, Math.max(up, along));
        return most <= 0 ? most : Math.sqrt(Math.max(0, across) * Math.max(0, across) + Math.max(0, up) * Math.max(0,
                up) + Math.max(0, along) * Math.max(0, along));
    }
}
