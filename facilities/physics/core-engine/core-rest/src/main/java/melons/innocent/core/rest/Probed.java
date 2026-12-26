package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Meeting a thing whose shape is not one the core knows: the thing is only asked. What moves is tried as spots of
 * itself, a box by its corners, the middles of its edges and faces and its own middle, a round thing by its middle
 * and where it reaches furthest each way; each spot is put to the other thing's own answer, whether it is within
 * it, how deep, and which way out. So any shape that answers that question bars a path, lands a walker and stops
 * its rise, with nothing here knowing what shape it is. The deepest spot comes first.
 *
 * <p>Spots alone miss what is thinner than they are apart, and an edge that crosses an edge: enough for a figure
 * against a road, and to be bettered by a shape that knows a pair of its own.
 *
 * @param least how deep a spot must be in to count, in centimetres
 */
record Probed(double least) {

    /** Where {@code box} placed so is in {@code other}, called {@code on} and standing as said. */
    List<Touch> boxed(final Box box, final Placed placed, final String on, final ShapeImpl<?> other,
                      final Placed stands) {
        final List<Spot> spots = new ArrayList<>();
        final Spot half = box.half();
        for (int across = -1; across <= 1; across++) {
            for (int up = -1; up <= 1; up++) {
                for (int along = -1; along <= 1; along++) {
                    spots.add(new Spot(across * half.across(), up * half.up(), along * half.along()));
                }
            }
        }
        return met(spots, placed, on, other, stands);
    }

    /** Where {@code round} placed so is in {@code other}, called {@code on} and standing as said. */
    List<Touch> rounded(final Ellipsoid round, final Placed placed, final String on, final ShapeImpl<?> other,
                        final Placed stands) {
        final List<Spot> spots = new ArrayList<>(List.of(new Spot(0, 0, 0)));
        for (final int side : new int[] {-1, 1}) {
            spots.add(new Spot(side * round.across() / 2, 0, 0));
            spots.add(new Spot(0, side * round.up() / 2, 0));
            spots.add(new Spot(0, 0, side * round.along() / 2));
        }
        return met(spots, placed, on, other, stands);
    }

    /** Each of {@code spots}, of a thing placed so, that is within {@code other}: the deepest first. */
    private List<Touch> met(final List<Spot> spots, final Placed placed, final String on, final ShapeImpl<?> other,
                            final Placed stands) {
        final List<Touch> met = new ArrayList<>();
        for (final Spot own : spots) {
            final Spot world = placed.at().plus(placed.turned().turned(own));
            other.within(stands.within(world)).filter(within -> within.deep() > least).ifPresent(within ->
                    met.add(new Touch(world, stands.turned().turned(within.out()), within.deep(), on)));
        }
        met.sort(Comparator.comparingDouble(Touch::deep).reversed());
        return met;
    }
}
