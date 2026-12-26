package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * A building's faces with what it has in the front of each unit a tenant fits out left out, for any kind of building:
 * a piece is in a unit's front where it lies wholly within the unit's span across and up and its middle is within so
 * far of the unit's front. Its walls, floors and columns lie on the unit's bounds and so are not within it, and what is
 * at its back is far from its front; what the building has there is left out, and nothing else.
 *
 * @param made  its faces, as the kind makes them
 * @param units its units
 * @param taken which of them a tenant fits out
 */
public record TakenFaces(Attribute made, Attribute units, Attribute taken) implements Derivation {

    /** How far in front of a unit's front or behind it its own front may lie, and how far a hair is. */
    private static final double BAND = 50;
    private static final double HAIR = 1;

    @Override
    public String name() {
        return "a building's faces, with what is in the front of each unit a tenant fits out left out";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(made, units, taken)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Faces faces = (Faces) own.get(0);
        final Taken fitted = (Taken) own.get(2);
        if (fitted.units().isEmpty()) {
            return faces;
        }
        final List<Bounds> fronts = ((Units) own.get(1)).all().stream().filter(unit -> fitted.takes(unit.division(),
                unit.storey())).map(Units.Unit::room).toList();
        return new Faces(faces.panels().stream().filter(panel -> fronts.stream().noneMatch(room -> within(panel, room)))
                .toList(), faces.sheets());
    }

    /** Whether {@code panel} is in the front of the unit whose room is {@code room}. */
    private boolean within(final Panel panel, final Bounds room) {
        final Bounds box = panel.box();
        final double middle = (box.least().along() + box.most().along()) / 2;
        return box.least().across() >= room.least().across() - HAIR && box.most().across() <= room.most().across()
                + HAIR && box.least().up() >= room.least().up() - HAIR && box.most().up() <= room.most().up() + HAIR
                && Math.abs(middle - room.most().along()) <= BAND;
    }
}
