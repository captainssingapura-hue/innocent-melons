package melons.innocent.maps.offroad;

import com.example.fxsuite.taxonomy.Node;
import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Sheets;

/**
 * Something built on the park's field, of one material: solid down to some way under the ground from the flat pieces
 * that are its top, whose edges are as sharp as they are said, however far apart the land's own points are.
 *
 * @param tops the flat pieces of its top, in centimetres from its middle on the ground
 * @param of   what it is made of
 * @param tall how high the highest of it is over the ground, in centimetres
 */
record Built(List<Flat> tops, Node of, double tall) {

    /** How much further under its top it goes than that is high, in centimetres: all of it is founded in the ground. */
    private static final double FOUNDED = 40;

    /** It called so, its middle {@code at} on the land, where {@code dug} is dug out for it. */
    Stretch at(final String called, final Spot at, final List<Dug> dug) {
        final List<Cast> casts = tops.stream().map(top -> new Cast(top, tall + FOUNDED)).toList();
        final List<Patch> patches = new ArrayList<>();
        casts.forEach(cast -> patches.addAll(new Sheets().round(cast)));
        return new Stretch(called, dug, new Stretch.Body(at, new Mass(List.of()).of(casts.stream().map(List::of)
                .toList()), new Faces(List.of(), List.of(new Sheet(patches, new Cover(of))))), List.of());
    }
}
