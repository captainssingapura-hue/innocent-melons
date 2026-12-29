package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.Map;

/** What time of the year it is, over a whole land. It is said, reads nothing and does nothing. */
public record Season() implements Described {

    @Override
    public Kind kind() {
        return new Kind("season");
    }

    /** The month; July, unless it is said. */
    public Attribute month() {
        return new Attribute(kind(), "month");
    }

    @Override
    public Map<Attribute, Slot> all() {
        return Map.of(month(), new Slot(Month.class, new Source.Usual(new Month(7))));
    }
}
