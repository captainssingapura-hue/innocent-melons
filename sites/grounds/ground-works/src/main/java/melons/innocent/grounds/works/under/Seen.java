package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Above;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/** What is seen of an earthwork's earth on a land: as much of its top as is above that, since the rest is in it. */
record Seen(Relief on) {

    /** Of {@code earth}, told in a frame in which the land's own begins at {@code back}. */
    Faces of(final List<List<Flat>> earth, final Spot back) {
        final List<Flat> above = new Above(on).of(earth.stream().flatMap(List::stream).map(flat -> flat.from(back))
                .toList());
        final Spot there = new Spot(0, 0, 0).minus(back);
        return new Faces(List.of(), List.of(new Sheets().of(above.stream().map(flat -> flat.from(there)).toList(),
                new Cover(new Materials.Gravel()))));
    }
}
