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
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.earth.Sheets;

import java.util.ArrayList;
import java.util.List;

/**
 * An aspect of a part of a section, from its top and nothing else: the pavement between its two edges, as thick
 * everywhere. Its underside is over the sea; the others are in its own frame, which begins at the left corner of where
 * it begins.
 */
record PartShapeOf(Attribute top, Which which) implements Derivation {

    /** Which aspect. */
    enum Which { UNDERSIDE, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a part of a road: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(top)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Strip over = told.all(0, Strip.class).getFirst();
        final Strip own = over.from(over.left().getFirst());
        final double thick = new Pavement().thick();
        final Mass solid = new Mass(own, paired(own.flats()), thick);
        return switch (which) {
            case UNDERSIDE -> over.raised(-thick);
            case BOXES -> new Boxes(solid.boxes());
            case SOLID -> solid;
            case FACES -> new Faces(List.of(), List.of(new Sheets().of(own.flats(), new Cover(new Materials
                    .Asphalt())), sides(own.round(), thick)));
        };
    }

    /** The two pieces of each length of a strip. */
    private List<List<Flat>> paired(final List<Flat> flats) {
        final List<List<Flat>> pairs = new ArrayList<>();
        for (int k = 0; k < flats.size(); k += 2) {
            pairs.add(flats.subList(k, k + 2));
        }
        return pairs;
    }

    /** Its sides all round, straight down: along its left edge and back along its right. */
    private Sheet sides(final List<Spot> round, final double thick) {
        final Spot down = new Spot(0, -thick, 0);
        final List<Patch> patches = new ArrayList<>();
        for (int corner = 0; corner < round.size(); corner++) {
            final Spot one = round.get(corner);
            final Spot other = round.get((corner + 1) % round.size());
            // going on along the left edge, out of it is on the left hand
            final Spot out = new Spot(one.along() - other.along(), 0, other.across() - one.across()).unit();
            patches.addAll(new Sheets().patches(List.of(one, other, other.plus(down), one.plus(down)), out));
        }
        return new Sheet(patches, new Cover(new Materials.Concrete()));
    }
}
