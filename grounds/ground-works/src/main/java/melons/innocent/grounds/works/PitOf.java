package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Pad;
import melons.innocent.towers.core.Hollow;

import java.util.List;

/**
 * The pit a groundwork digs for the room its building wants empty under its foot: as wide and as long as the room,
 * its floor as deep, its sides all but upright, lying as the building faces. What it reads of the building is the
 * room alone.
 *
 * @param of     whose groundwork it is
 * @param site   where the building stands
 * @param hollow the building's room under its foot
 */
public record PitOf(Attribute of, Attribute site, Attribute hollow) implements Derivation {

    private static final double RISE = 8;

    @Override
    public String name() {
        return "the pit a groundwork digs under its building";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, site)), new Theirs(0, 0, List.of(hollow)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Site site = (Site) told.all(0, ValueObject.class).get(1);
        final Bounds room = ((Hollow) told.all(1, ValueObject.class).get(0)).room();
        final Spot middle = site.onLand(room.middle().across(), room.middle().along());
        final double deep = room.most().up() - room.least().up();
        return new Pits(List.of(new Pad(middle.across(), middle.along(), (room.most().across() - room.least()
                .across()) / 2, (room.most().along() - room.least().along()) / 2, site.foot() + room.least().up(),
                RISE, deep / RISE + 10, site.facing())));
    }
}
