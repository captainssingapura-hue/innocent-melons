package melons.innocent.road.spec;

import melons.innocent.road.core.Grade;
import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;

/**
 * A section of a road, the same all along it: bending so, its strips laid so, held to such limits; and so high where it
 * begins or ends, or both, where that is said. How high it is between, and how steep, follows from what is said of it
 * and of the sections on either side of it, where it is not said itself: the curve its road's surface makes up and down
 * is so many places said, and how it is eased between them is worked out, as a bend is round its corners. Its bend is
 * always stated; its length may be left to be derived, where its road runs between two fixed ends.
 *
 * @param length how long it is along its line, seen from above, in centimetres
 * @param slope  how it rises along; unless stated, as steep as takes it from how high it begins to how high it ends
 * @param bend   how it bends
 * @param laid   how each of its road's strips is laid, left to right
 * @param limits how far off the ground it may stand, and how much land it may take
 * @param start  how high it is where it begins, where that is said
 * @param end    how high it is where it ends, where that is said
 */
public record Section(Given<Double> length, Given<Grade> slope, Bend bend, List<Laid> laid, Limits limits,
                      Given<Elevation> start, Given<Elevation> end) implements Scalar {

    public Section {
        Measure.INSTANCE.above(length, "a section's length");
        Objects.requireNonNull(slope, "slope");
        Objects.requireNonNull(bend, "bend");
        laid = List.copyOf(laid);
        Objects.requireNonNull(limits, "limits");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!(wide(laid) > 0)) {
            throw new IllegalArgumentException("a section is some way wide: " + laid);
        }
    }

    /** {@code length} long and straight, its strips laid so, its limits its standard's, how high it is not said. */
    public Section(final double length, final List<Laid> laid) {
        this(new Given.Stated<>(length), new Given.Derived<>(), new Bend.Straight(), laid, new Limits(),
                new Given.Derived<>(), new Given.Derived<>());
    }

    /** How wide it is, all told, in centimetres. */
    public double wide() {
        return wide(laid);
    }

    /** The same but so long: what comes after it, carrying on as it was, but for how high it begins or ends. */
    public Section then(final double length) {
        return asLong(new Given.Stated<>(length));
    }

    /** The same, its length left to be derived, and how high it begins or ends not said. */
    public Section then() {
        return asLong(new Given.Derived<>());
    }

    /** The same but for its slope, stated. */
    public Section rising(final Grade slope) {
        return new Section(length, new Given.Stated<>(slope), bend, laid, limits, start, end);
    }

    /** The same, its slope as {@code slope} says: stated, or left to be derived. */
    public Section rising(final Given<Grade> slope) {
        return new Section(length, slope, bend, laid, limits, start, end);
    }

    /** The same, so high where it begins. */
    public Section from(final Elevation start) {
        return new Section(length, slope, bend, laid, limits, new Given.Stated<>(start), end);
    }

    /** The same, so high where it ends. */
    public Section to(final Elevation end) {
        return new Section(length, slope, bend, laid, limits, start, new Given.Stated<>(end));
    }

    /** The same but for its bend. */
    public Section bending(final Bend bend) {
        return new Section(length, slope, bend, laid, limits, start, end);
    }

    /** The same but for how its strips are laid. */
    public Section across(final List<Laid> laid) {
        return new Section(length, slope, bend, laid, limits, start, end);
    }

    /** The same but for its limits. */
    public Section within(final Limits limits) {
        return new Section(length, slope, bend, laid, limits, start, end);
    }

    /**
     * Whether it is the same road as {@code other}, however long either is, and nothing is said of how high it is
     * where the one goes over into the other.
     */
    public boolean carriesOn(final Section other) {
        return then().equals(other.then()) && end.stated().isEmpty() && other.start().stated().isEmpty();
    }

    private Section asLong(final Given<Double> length) {
        return new Section(length, slope, bend, laid, limits, new Given.Derived<>(), new Given.Derived<>());
    }

    private double wide(final List<Laid> laid) {
        double wide = 0;
        for (final Laid strip : laid) {
            wide += strip.wide();
        }
        return wide;
    }
}
