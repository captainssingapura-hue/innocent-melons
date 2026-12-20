package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Above;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.List;

/**
 * An aspect of an earthwork, in its own frame, which begins at the left corner of where its surface begins. What it
 * digs and its own earth are from its surface and what is stated of it, and from nothing of the land. Only of how it is
 * seen is the land asked: of its earth's top as much is seen as is above that, since the rest is in it.
 */
record EarthShapeOf(Attribute bed, Attribute stated, Attribute land, Attribute datum, Which which)
        implements Derivation {

    private static final double METRE = 100;

    /** Which aspect. */
    enum Which { DUG, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of an earthwork: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(which == Which.FACES ? List.of(bed, stated, land, datum) : List.of(bed, stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Strip there = ((Surfaces) own.get(0)).only();
        final Spot begins = there.left().getFirst();
        final Strip bed = there.from(begins);
        final Earthwork work = (Earthwork) own.get(1);
        final List<List<Flat>> earth = new Sided(work).banked(bed).lengths();
        return switch (which) {
            case DUG -> new Digs(new Sided(work).dug(bed));
            case BOXES -> new Boxes(new Mass(bed, earth, work.deep() * METRE).boxes());
            case SOLID -> new Mass(bed, earth, work.deep() * METRE);
            case FACES -> seen(earth, (Relief) own.get(2), new Spot(0, ((Datum) own.get(3)).up(), 0).minus(begins));
        };
    }

    /** What is seen of its earth on the land, {@code back} being where the land's frame begins in its own. */
    private Faces seen(final List<List<Flat>> earth, final Relief on, final Spot back) {
        final List<Flat> above = new Above(on).of(earth.stream().flatMap(List::stream).map(flat -> flat.from(back))
                .toList());
        final Spot there = new Spot(0, 0, 0).minus(back);
        return new Faces(List.of(), List.of(new Sheets().of(above.stream().map(flat -> flat.from(there)).toList(),
                new Cover(new Materials.Gravel()))));
    }
}
