package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.Tops;
import melons.innocent.grounds.core.growing.Claim;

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
    enum Which { DUG, TAKES, BOXES, SOLID, FACES, EARTH }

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
        final Formed banked = new Sided(work).banked(bed);
        final List<List<Flat>> earth = banked.lengths();
        return switch (which) {
            case DUG -> new Digs(new Sided(work).dug(bed));
            // its own wherever it is dug in or banked up, and so all over its surface
            case TAKES -> new Claim().earthwork(bed.flats(), new Sided(work).dug(bed).sides(), bed.flats(), banked
                    .sides());
            case BOXES -> new Boxes(new Mass(bed, earth, work.deep() * METRE).boxes());
            case SOLID -> new Mass(bed, earth, work.deep() * METRE);
            case EARTH -> new Tops(earth.stream().flatMap(List::stream).toList());
            case FACES -> new Seen((Relief) own.get(2)).of(bed.flats(), banked.sides(), new Spot(0,
                    ((Datum) own.get(3)).up(), 0).minus(begins));
        };
    }
}
