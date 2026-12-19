package melons.innocent.grounds.roads;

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
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Several;
import melons.innocent.grounds.core.Trench;

import java.util.List;

/**
 * An aspect of a road's groundwork, from what is stated of it alone, but for how it is seen: what it digs out, all over
 * its bed and its sides going up; its own earth, all under its bed and its sides going down; and of that earth's top as
 * much as is above the land, since the rest is in it.
 */
public record BedShapeOf(Attribute stated, Attribute land, Attribute datum, Which which) implements Derivation {

    private static final double METRE = 100;

    /** Which aspect. */
    public enum Which { DUG, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a road's groundwork: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(which == Which.FACES ? List.of(stated, land, datum) : List.of(stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Bed bed = (Bed) own.getFirst();
        final List<Flat> banked = formed(bed, -bed.banked().steep(), bed.banked().out()).flats();
        final Several earth = new Several(banked, bed.foot() * METRE - bed.begins().up());
        return switch (which) {
            case DUG -> new Trench(formed(bed, bed.dug().steep(), bed.dug().out()).flats());
            case BOXES -> new Boxes(List.of(earth.bounds()));
            case SOLID -> new Mass(earth);
            case FACES -> seen(banked, (Relief) own.get(1), new Spot(0, ((Datum) own.get(2)).up(), 0).minus(bed
                    .begins()));
        };
    }

    /** What is seen of its earth on the land, {@code back} being where the land's frame begins in its own. */
    private Faces seen(final List<Flat> banked, final Relief on, final Spot back) {
        final List<Flat> above = new Above(on).of(banked.stream().map(flat -> flat.from(back)).toList());
        final Spot there = new Spot(0, 0, 0).minus(back);
        return new Faces(List.of(), List.of(new Sheets().of(above.stream().map(flat -> flat.from(there)).toList(),
                new Cover(new Materials.Gravel()))));
    }

    private Formed formed(final Bed bed, final double rise, final double out) {
        final Spot begins = bed.begins();
        return new Formed(bed.crosses().stream().map(cross -> cross.left().spot().minus(begins)).toList(), bed.crosses()
                .stream().map(cross -> cross.right().spot().minus(begins)).toList(), rise, out * METRE);
    }
}
