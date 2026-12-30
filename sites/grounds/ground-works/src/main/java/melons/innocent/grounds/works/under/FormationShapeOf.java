package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Slant;
import melons.innocent.grounds.core.Tops;
import melons.innocent.grounds.core.growing.Claim;

import java.util.List;

/**
 * An aspect of a formation, in its own frame, which begins at the first corner of its surface: as of any earthwork, of
 * the land only what is seen of its earth is asked.
 */
record FormationShapeOf(Attribute bed, Attribute stated, Attribute land, Attribute datum, EarthShapeOf.Which which)
        implements Derivation {

    private static final double METRE = 100;

    @Override
    public String name() {
        return "an aspect of a formation: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(which == EarthShapeOf.Which.FACES ? List.of(bed, stated, land, datum) : List.of(bed,
                stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Area there = (Area) own.get(0);
        final Area surface = there.from(there.begins());
        final Formation work = (Formation) own.get(1);
        final AreaBed sides = new AreaBed(work, surface);
        final List<List<Flat>> earth = surface.sided(sides.banked());
        return switch (which) {
            case DUG -> new Digs(List.of()).of(surface.sided(sides.dug()));
            case TAKES -> new Claim().earthwork(surface.flats(), side(surface, sides.dug()), surface.flats(), side(
                    surface, sides.banked()));
            case BOXES -> new Boxes(solid(earth, work).boxes());
            case SOLID -> solid(earth, work);
            case EARTH -> new Tops(earth.stream().flatMap(List::stream).toList());
            case FACES -> new Seen((Relief) own.get(2)).of(surface.flats(), side(surface, sides
                    .banked()), new Spot(0, ((Datum) own.get(3)).up(), 0).minus(there.begins()));
        };
    }

    private List<Flat> side(final Area surface, final Slant slant) {
        return surface.sides(slant).stream().flatMap(List::stream).toList();
    }

    private Mass solid(final List<List<Flat>> earth, final Formation work) {
        return new Mass(List.of()).of(earth.stream().map(some -> some.stream().map(top -> new Cast(top, work.deep()
                * METRE)).toList()).toList());
    }
}
