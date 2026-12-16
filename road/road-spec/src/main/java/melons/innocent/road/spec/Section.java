package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;

/**
 * A section of a road, the same all along it: so steep, bending so, its strips laid so, held to such limits. How it
 * goes over into the next is worked out. Its slope and its bend are always stated; its length may be left to be
 * derived, where its road runs between two fixed ends.
 *
 * @param length how long it is along its line, seen from above, in centimetres
 * @param slope  how it rises along
 * @param bend   how it bends
 * @param laid   how each of its road's strips is laid, left to right
 * @param limits how far off the ground it may stand, and how much land it may take
 */
public record Section(Given<Double> length, Grade slope, Bend bend, List<Laid> laid, Limits limits) implements Scalar {

    public Section {
        Measure.INSTANCE.above(length, "a section's length");
        Objects.requireNonNull(slope, "slope");
        Objects.requireNonNull(bend, "bend");
        laid = List.copyOf(laid);
        Objects.requireNonNull(limits, "limits");
        if (!(wide(laid) > 0)) {
            throw new IllegalArgumentException("a section is some way wide: " + laid);
        }
    }

    /** {@code length} long, level and straight, its strips laid so, its limits its standard's. */
    public Section(final double length, final List<Laid> laid) {
        this(new Given.Stated<>(length), new Grade(0), new Bend.Straight(), laid, new Limits());
    }

    /** How wide it is, all told, in centimetres. */
    public double wide() {
        return wide(laid);
    }

    /** The same but so long: what comes after it, carrying on as it was. */
    public Section then(final double length) {
        return asLong(new Given.Stated<>(length));
    }

    /** The same, its length left to be derived. */
    public Section then() {
        return asLong(new Given.Derived<>());
    }

    /** The same but for its slope. */
    public Section rising(final Grade slope) {
        return new Section(length, slope, bend, laid, limits);
    }

    /** The same but for its bend. */
    public Section bending(final Bend bend) {
        return new Section(length, slope, bend, laid, limits);
    }

    /** The same but for how its strips are laid. */
    public Section across(final List<Laid> laid) {
        return new Section(length, slope, bend, laid, limits);
    }

    /** The same but for its limits. */
    public Section within(final Limits limits) {
        return new Section(length, slope, bend, laid, limits);
    }

    /** Whether it is the same road as {@code other}, however long either is. */
    public boolean carriesOn(final Section other) {
        return then().equals(other.then());
    }

    private Section asLong(final Given<Double> length) {
        return new Section(length, slope, bend, laid, limits);
    }

    private double wide(final List<Laid> laid) {
        double wide = 0;
        for (final Laid strip : laid) {
            wide += strip.wide();
        }
        return wide;
    }
}
