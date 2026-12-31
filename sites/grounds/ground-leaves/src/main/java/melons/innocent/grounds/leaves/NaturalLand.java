package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.grounds.climate.Location;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The natural land of a real place, by all that has to be known of it: these leaves, and nothing else. Whatever is to
 * be seen of the land comes of them and of the rules that every land has. Four have to be said; each of the others has
 * a value it usually has, so that a leaf added here one day takes nothing from what was said before it was.
 */
public record NaturalLand() {

    /** What matters all over the place, wherever it is said. */
    private static final double EVERYWHERE = Double.POSITIVE_INFINITY;

    public Kind kind() {
        return new Kind("natural land");
    }

    /** The one there is. */
    public Id id() {
        return new Id(kind(), "here");
    }

    /** Where on the Earth its middle is. */
    public Attribute location() {
        return its("location");
    }

    /** What it is called and how far it reaches. */
    public Attribute extent() {
        return its("extent");
    }

    /** What is said of it as a whole. */
    public Attribute character() {
        return its("character");
    }

    /** How high its bare ground is, all over. */
    public Attribute ground() {
        return its("ground");
    }

    /** Where that is known more finely. */
    public Attribute finer() {
        return its("finer ground");
    }

    /** What covers it. */
    public Attribute cover() {
        return its("cover");
    }

    /** How high its trees reach. */
    public Attribute trees() {
        return its("tree tops");
    }

    /** Its lakes that have beds. */
    public Attribute standing() {
        return its("standing water");
    }

    /** Its rivers and streams. */
    public Attribute running() {
        return its("running water");
    }

    /** What of it is planted. */
    public Attribute planted() {
        return its("planted ground");
    }

    /** What its peaks are called. */
    public Attribute peaks() {
        return its("named peaks");
    }

    /** How warm and wet its year is, unless it is said otherwise. */
    public Attribute climate() {
        return its("climate");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    /** All of its leaves. */
    public List<Leaf> leaves() {
        return List.of(said(location(), Location.class, "degrees", EVERYWHERE),
                said(extent(), Extent.class, "metres", EVERYWHERE),
                said(character(), PlaceCharacter.class, "metres over the sea, and kinds", EVERYWHERE),
                said(ground(), HeightGrid.class, "centimetres over a level it says", 160),
                usual(finer(), new FinerHeights(), "centimetres over the same level", 8),
                usual(cover(), new CoverGrid(), "kinds, to a 12,000th of a degree", 30),
                usual(trees(), new TreeTops(), "centimetres over the ground", 24),
                usual(standing(), new StandingWaters(), "degrees, and metres", 60),
                usual(running(), new RunningWaters(), "degrees, and kinds", 70),
                usual(planted(), new PlantedAreas(), "degrees, and kinds", 15),
                usual(peaks(), new NamedPeaks(), "degrees, and metres", 1_200),
                usual(climate(), new KnownClimate(), "degrees Celsius, metres and millimetres", EVERYWHERE));
    }

    /** Where each of them comes from: from nowhere else. */
    public Map<Attribute, Slot> slots() {
        return leaves().stream().collect(Collectors.toMap(Leaf::attribute, Leaf::slot));
    }

    private Leaf said(final Attribute attribute, final Class<? extends ValueObject> value, final String unit,
                      final double reach) {
        return new Leaf(attribute, new Slot(value, new Source.Given()), unit, reach);
    }

    private Leaf usual(final Attribute attribute, final ValueObject value, final String unit, final double reach) {
        return new Leaf(attribute, new Slot(value.getClass(), new Source.Usual(value)), unit, reach);
    }
}
