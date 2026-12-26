package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/**
 * The state a panel is set in beforehand: asked, for where it is, of the one status that the building it is attached to
 * has for all its panels, of which each half of a panel takes its own part; and not there at all above where the
 * building's envelope has come to.
 */
public record StateOf(Attribute of, Attribute where, Attribute status, Attribute skeleton, Attribute built,
                      Half half) implements Derivation {

    @Override
    public String name() {
        return "the state of a panel's " + half.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, where)), new Theirs(0, 0, List.of(status, skeleton, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Where at = (Where) told.all(0, ValueObject.class).get(1);
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        // above where the envelope has come to, nothing is put in yet, whatever the status says
        return at.storey() >= new Progress((Skeleton) theirs.get(1), (Built) theirs.get(2)).closed() ? new Nothing()
                : half.of(((Status) theirs.get(0)).of(at));
    }
}
