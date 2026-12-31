package melons.innocent.maps.airfield;

import com.example.fxsuite.texture.materials.Materials;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Sheets;

/**
 * A length of a slab laid on the land. What is painted on it is a piece of its top, and lies on nothing.
 *
 * @param slab  the slab
 * @param which which of its lengths
 * @param near  how far along that it begins, in metres
 * @param far   and ends
 * @param field how high the field is where it is laid
 */
record Laid(Slab slab, int which, double near, double far, double field) implements Laying {

    private static final double CM = 100;
    /** How far over the land its top is, and how deep it goes, in centimetres. */
    static final double OVER = 3;
    private static final double DEEP = 60;

    @Override
    public Stretch on(final Relief natural) {
        final Spot at = slab.at(0, near).plus(new Spot(0, field, 0)).times(CM).plus(new Spot(0, OVER, 0));
        final double half = slab.wide() / 2;
        final Cast cast = new Cast(flat(at, new Mark(-half, half, near, far)), DEEP);
        final List<Patch> sides = new ArrayList<>(new Sheets().round(cast).stream().filter(patch -> patch.facings()
                .getFirst().up() < 0.5).toList());
        final List<Sheet> sheets = new ArrayList<>();
        sides.addAll(top(at, false));
        sheets.add(new Sheet(sides, new Cover(slab.of())));
        final List<Patch> paint = top(at, true);
        if (!paint.isEmpty()) {
            sheets.add(new Sheet(paint, slab.yellow() ? new Cover(new Materials.RoadPaint(), 0.9, 0.62, 0.05, false)
                    : new Cover(new Materials.RoadPaint(), 0.93, 0.93, 0.92, false)));
        }
        return new Stretch(slab.called() + ", length " + (which + 1), List.of(), new Stretch.Body(at, new
                Mass(List.of()) .of(List.of(List.of(cast))), new Faces(List.of(), sheets)), List.of());
    }

    private List<Patch> top(final Spot at, final boolean painted) {
        return slab.pieces(near, far, painted).stream().map(piece -> flat(at, piece)).flatMap(flat -> new Sheets()
                .patches(flat.corners(), flat.plane().facing()).stream()).toList();
    }

    /** A piece of its top, from {@code at}. */
    private Flat flat(final Spot at, final Mark piece) {
        final Spot up = new Spot(0, field * CM + OVER, 0);
        return new Flat(List.of(slab.at(piece.left(), piece.near()), slab.at(piece.right(), piece.near()), slab.at(piece
                .right(), piece.far()), slab.at(piece.left(), piece.far())).stream().map(corner ->
                        corner.times(CM).plus( up).minus(at)).toList());
    }
}
