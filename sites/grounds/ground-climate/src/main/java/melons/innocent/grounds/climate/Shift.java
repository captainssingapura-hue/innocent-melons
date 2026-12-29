package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.Map;

/** How the climate is moved from what it is, over a whole land. It is said, reads nothing and does nothing. */
public record Shift() implements Described {

    @Override
    public Kind kind() {
        return new Kind("shift of climate");
    }

    /** By how many degrees it is warmer; none, unless it is said. */
    public Attribute warmer() {
        return new Attribute(kind(), "warmer");
    }

    /** How many times as much falls; once, unless it is said. */
    public Attribute wetter() {
        return new Attribute(kind(), "wetter");
    }

    @Override
    public Map<Attribute, Slot> all() {
        return Map.of(warmer(), new Slot(Warmer.class, new Source.Usual(new Warmer(0))),
                wetter(), new Slot(Wetter.class, new Source.Usual(new Wetter(1))));
    }
}
