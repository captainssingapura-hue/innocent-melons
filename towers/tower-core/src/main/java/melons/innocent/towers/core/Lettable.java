package melons.innocent.towers.core;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;

import java.util.HashMap;
import java.util.Map;

/**
 * What every generic building is let by, whatever its kind, laid over what the kind says of itself: its units, as it
 * says them or else from its skeleton; which of them a tenant fits out, none unless said; and its faces with what it
 * has in the front of those left out. No kind says any of this for itself, and none is left out of it.
 *
 * @param kind the kind
 */
public record Lettable(Generic kind) {

    /** {@code own}, what the kind says of itself, with all of this over it. */
    public Map<Attribute, Slot> slots(final Map<Attribute, Slot> own) {
        final Map<Attribute, Slot> all = new HashMap<>(own);
        all.putIfAbsent(kind.units(), new Slot(Units.class, new Source.Derived(new UnitsOf(kind.skeleton()))));
        all.putIfAbsent(kind.taken(), new Slot(Taken.class, new Source.Usual(new Taken())));
        final Attribute made = new Attribute(kind.kind(), "faces as made");
        all.put(made, own.get(kind.faces()));
        all.put(kind.faces(), new Slot(Faces.class, new Source.Derived(new TakenFaces(made, kind.units(),
                kind.taken()))));
        return all;
    }
}
