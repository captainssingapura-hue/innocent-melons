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
import melons.innocent.core.scene.Faceted;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Several;
import melons.innocent.road.sections.Section;

import java.util.ArrayList;
import java.util.List;

/**
 * An aspect of a section of road, from its specification and nothing else: the pavement between its two sides, as thick
 * everywhere, its top where the section's is.
 */
public record SectionShapeOf(Attribute stated, Which which) implements Derivation {

    /** Which aspect. */
    public enum Which { BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a section of road: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Edges edges = new Edges((Section) told.all(0, ValueObject.class).getFirst());
        final Formed top = new Formed(edges.left(), edges.right(), 1, 0);
        final double thick = new Pavement().thick();
        final Several solid = new Several(top.bed().stream().map(flat -> new Faceted(flat.thick(thick))).toList());
        return switch (which) {
            case BOXES -> new Boxes(List.of(solid.bounds()));
            case SOLID -> new Mass(solid);
            case FACES -> new Faces(List.of(), List.of(new Sheets().of(top.bed(), new Cover(new Materials.Asphalt())),
                    sides(top.round(), thick)));
        };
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
