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
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.works.under.Sheets;

import java.util.ArrayList;
import java.util.List;

/**
 * An aspect of a junction's ground, from its top: the pavement all over it, as thick everywhere. Its underside is over
 * the sea; the others are in its own frame, which begins at the first corner of its top.
 */
record JunctionShapeOf(Attribute top, Which which) implements Derivation {

    /** Which aspect. */
    enum Which { UNDERSIDE, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a junction: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(top)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Area over = (Area) told.all(0, ValueObject.class).getFirst();
        final Area own = over.from(over.begins());
        final double thick = new Pavement().thick();
        return switch (which) {
            case UNDERSIDE -> over.raised(-thick);
            case SOLID -> new Mass(List.of()).of(own.flats().stream().map(flat -> List.of(new Cast(flat, thick)))
                    .toList());
            case FACES -> new Faces(List.of(), List.of(new Sheets().of(own.flats(), new Cover(new Materials
                    .Asphalt())), sides(own, thick)));
        };
    }

    /** Its sides all round, straight down. */
    private Sheet sides(final Area own, final double thick) {
        final List<Patch> patches = new ArrayList<>();
        final List<Spot> round = own.round();
        final Spot down = new Spot(0, thick, 0);
        for (int k = 0; k < round.size(); k++) {
            final Spot one = round.get(k);
            final Spot other = round.get((k + 1) % round.size());
            final Spot out = new Spot(other.along() - one.along(), 0, one.across() - other.across()).unit();
            patches.addAll(new Sheets().patches(List.of(one, other, other.minus(down), one.minus(down)), out));
        }
        return new Sheet(patches, new Cover(new Materials.Concrete()));
    }
}
