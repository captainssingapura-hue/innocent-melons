package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything attached to a tower and where each lies, from its skeleton: the wall and the pane of a panel to each bay
 * of each storey of each side, and the trims of its top and its corners. What each of them is like is theirs to say.
 */
public record AttachedOf(Attribute skeleton, Attribute panels, Kind wall, Kind pane, Kind trim)
        implements Derivation {

    @Override
    public String name() {
        return "what is attached to a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, panels)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final List<Attached> all = new ArrayList<>();
        for (final Where where : ((Panels) given.get(1)).all()) {
            all.add(new Attached(wall, Half.WALL.named(where), new Seated(frame, where).seat()));
            all.add(new Attached(pane, Half.GLASS.named(where), new Seated(frame, where).seat()));
        }
        for (final TrimAt at : new TrimAt(TrimAt.Part.TOP, Side.FRONT, false).every()) {
            all.add(new Attached(trim, at.toString(), at.seat(frame)));
        }
        return new Attachments(all);
    }
}
