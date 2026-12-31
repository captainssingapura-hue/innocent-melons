package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.grounds.climate.Location;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * All that is known of one place: the values of its leaves, by the attribute each is of. What is no leaf of a land's,
 * or not of the kind that leaf is, is refused by its name.
 */
public record LandLeaves(Map<Attribute, ValueObject> given) {

    public LandLeaves {
        final Map<Attribute, Slot> slots = new NaturalLand().slots();
        given.forEach((attribute, value) -> {
            final Slot slot = slots.get(attribute);
            if (slot == null || !slot.value().isInstance(value)) {
                throw new IllegalArgumentException(attribute + " is no leaf, or is not " + value);
            }
        });
        // to say what is usual is to say nothing: so two lands known alike are the same
        given = given.entrySet().stream().filter(one -> !(slots.get(one.getKey()).source() instanceof Source.Usual(
                final ValueObject usual) && usual.equals(one.getValue()))).collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey, Map.Entry::getValue));
        if (given.get(new NaturalLand().ground()) instanceof HeightGrid ground && given.get(new NaturalLand().finer())
                instanceof FinerHeights finer && finer.grids().stream().anyMatch(grid -> grid.over() != ground
                        .over())) {
            throw new IllegalArgumentException("finer heights are counted from the level the others are");
        }
    }

    /** Of a place of which only this is known yet; its ground has to be said before there is any land. */
    public LandLeaves(final Location location, final Extent extent, final PlaceCharacter character) {
        this(Map.of(new NaturalLand().location(), location, new NaturalLand().extent(), extent, new NaturalLand()
                .character(), character));
    }

    /** The same, and {@code attribute} known to be {@code value}. */
    public LandLeaves with(final Attribute attribute, final ValueObject value) {
        final Map<Attribute, ValueObject> all = new HashMap<>(given);
        all.put(attribute, value);
        return new LandLeaves(all);
    }

    /** It as one existence of the graph. */
    public Existence existence() {
        return new Existence(new NaturalLand().id(), given);
    }

    public Location location() {
        return value(new NaturalLand().location(), Location.class);
    }

    public Extent extent() {
        return value(new NaturalLand().extent(), Extent.class);
    }

    public PlaceCharacter character() {
        return value(new NaturalLand().character(), PlaceCharacter.class);
    }

    public HeightGrid ground() {
        return value(new NaturalLand().ground(), HeightGrid.class);
    }

    public FinerHeights finer() {
        return value(new NaturalLand().finer(), FinerHeights.class);
    }

    public CoverGrid cover() {
        return value(new NaturalLand().cover(), CoverGrid.class);
    }

    public TreeTops trees() {
        return value(new NaturalLand().trees(), TreeTops.class);
    }

    public StandingWaters standing() {
        return value(new NaturalLand().standing(), StandingWaters.class);
    }

    public RunningWaters running() {
        return value(new NaturalLand().running(), RunningWaters.class);
    }

    public PlantedAreas planted() {
        return value(new NaturalLand().planted(), PlantedAreas.class);
    }

    /** What is given, or else what is usual. */
    public NamedPeaks peaks() {
        return value(new NaturalLand().peaks(), NamedPeaks.class);
    }

    public KnownClimate climate() {
        return value(new NaturalLand().climate(), KnownClimate.class);
    }

    private <V extends ValueObject> V value(final Attribute attribute, final Class<V> as) {
        return as.cast(Optional.ofNullable(given.get(attribute)).orElseGet(() -> usual(attribute)));
    }

    private ValueObject usual(final Attribute attribute) {
        if (new NaturalLand().slots().get(attribute).source() instanceof Source.Usual(final ValueObject value)) {
            return value;
        }
        throw new IllegalStateException(attribute + " has to be given, and is not");
    }
}
