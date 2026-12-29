package melons.innocent.grounds.climate;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.List;
import java.util.Map;

/**
 * The place a land is at, and what the season, the weather and the climate come to there. Where it is has to be given.
 * Its climate is the one that is said of it, where one is; else the one the globe has there.
 *
 * @param globe where the climate that the globe has comes from: {@link Perhaps} one, read from {@link #location}
 */
public record Here(Source globe) implements Described {

    /** One with no globe to ask. */
    public Here() {
        this(new Source.Usual(new Perhaps()));
    }

    @Override
    public Kind kind() {
        return new Kind("place");
    }

    /** Where it is. */
    public Attribute location() {
        return its("location");
    }

    /** The climate that is said of it outright; none, unless one is. */
    public Attribute said() {
        return its("climate as said");
    }

    /** The climate the globe has there. */
    public Attribute byGlobe() {
        return its("climate by the globe");
    }

    /** Its climate, wherever that was had from. */
    public Attribute climate() {
        return its("climate");
    }

    /** Its climate, so much warmer and wetter as is said. */
    public Attribute moved() {
        return its("climate as moved");
    }

    /** How warm it is in the month that it is. */
    public Attribute warmth() {
        return its("warmth");
    }

    /** What snow lies in the month that it is. */
    public Attribute snow() {
        return its("snow");
    }

    private Attribute season() {
        return its("season");
    }

    private Attribute weather() {
        return its("weather");
    }

    private Attribute shift() {
        return its("shift of climate");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    @Override
    public Map<Attribute, Slot> all() {
        return Map.of(location(), new Slot(Location.class, new Source.Given()),
                said(), new Slot(Perhaps.class, new Source.Usual(new Perhaps())),
                byGlobe(), new Slot(Perhaps.class, globe),
                climate(), new Slot(Climate.class, new Source.Derived(new FirstOf(List.of(said(), byGlobe())))),
                season(), only(new Season()), weather(), only(new Weather()), shift(), only(new Shift()),
                moved(), new Slot(Climate.class, new Source.Derived(new ClimateMoved(climate(), shift()))),
                warmth(), new Slot(Warmth.class, new Source.Derived(new WarmthOf(moved(), season()))),
                snow(), new Slot(Snow.class, new Source.Derived(new SnowOf(moved(), season(), weather()))));
    }

    /** Whichever is over it: the only one there is. */
    private Slot only(final Described one) {
        return new Slot(Id.class, new Source.Usual(one.id()));
    }
}
