package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.Map;

/** What the weather has just done, over a whole land. It is said, reads nothing and does nothing. */
public record Weather() implements Described {

    @Override
    public Kind kind() {
        return new Kind("weather");
    }

    /** How deep snow has just fallen; none, unless it is said. */
    public Attribute fresh() {
        return new Attribute(kind(), "fresh snow");
    }

    @Override
    public Map<Attribute, Slot> all() {
        return Map.of(fresh(), new Slot(Fresh.class, new Source.Usual(new Fresh(0))));
    }
}
