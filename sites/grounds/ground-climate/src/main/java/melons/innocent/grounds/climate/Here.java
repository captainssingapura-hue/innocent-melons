package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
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

    /** What has just fallen as snow, and lies on whatever stands as well as on the ground. */
    public Attribute fallen() {
        return its("snow just fallen");
    }

    /** How thick ice is on still water in the month that it is. */
    public Attribute ice() {
        return its("ice");
    }

    /** What the year has given what grows up to the month that it is. */
    public Attribute soFar() {
        return its("year so far");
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
        return Map.ofEntries(Map.entry(location(), new Slot(Location.class, new Source.Given())),
                Map.entry(said(), new Slot(Perhaps.class, new Source.Usual(new Perhaps()))),
                Map.entry(byGlobe(), new Slot(Perhaps.class, globe)),
                Map.entry(climate(), derived(Climate.class, new FirstOf(List.of(said(), byGlobe())))),
                Map.entry(season(), only(new Season())), Map.entry(weather(), only(new Weather())),
                Map.entry(shift(), only(new Shift())),
                Map.entry(moved(), derived(Climate.class, new ClimateMoved(climate(), shift()))),
                Map.entry(warmth(), derived(Warmth.class, new WarmthOf(moved(), season()))),
                Map.entry(snow(), derived(Snow.class, new SnowOf(moved(), season(), weather()))),
                Map.entry(fallen(), derived(Snow.class, new FallenOf(moved(), season(), weather()))),
                Map.entry(ice(), derived(Ice.class, new IceOf(moved(), season()))),
                Map.entry(soFar(), derived(YearSoFar.class, new YearSoFarOf(moved(), season()))));
    }

    private Slot derived(final Class<? extends ValueObject> what, final Derivation by) {
        return new Slot(what, new Source.Derived(by));
    }

    /** Whichever is over it: the only one there is. */
    private Slot only(final Described one) {
        return new Slot(Id.class, new Source.Usual(one.id()));
    }
}
