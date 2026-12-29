package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Month;
import melons.innocent.grounds.real.Covering;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/**
 * What is stated of a whole land in place of what it is of itself. Whatever is not stated is as the land has it.
 * Heights are in metres over the sea as it truly stands.
 *
 * @param sea     how high the sea stands; nothing, as it does
 * @param follows whether the climate follows a sea that is moved: whatever begins or ends so high over it still does
 * @param warmer  by how many degrees it is warmer, or colder where it is less than nothing
 * @param snow    from where up snow lies all year; nothing, by the climate
 * @param trees   up to where trees grow; nothing, by the climate
 * @param month   the month it is; nothing, none in particular: it is as green, and snow lies where it lies all year
 * @param fresh   how deep snow has just fallen in that month, in centimetres, where it is cold enough for snow; it
 *                bears on nothing where no month is stated
 * @param shown   which parts of it are there
 */
public record Stated(Optional<Double> sea, boolean follows, double warmer, Optional<Double> snow,
                     Optional<Double> trees, Optional<Month> month, double fresh,
                     Set<Part> shown) {

    /** How many metres further up it is as warm, for each degree it is warmer: air cools some 6.5 degrees in 1 km. */
    private static final double A_DEGREE = 154;

    public Stated {
        shown = Set.copyOf(shown);
    }

    /** Nothing stated: all of it there but its rivers, which take long to work out. */
    public Stated() {
        this(Optional.empty(), true, 0, Optional.empty(), Optional.empty(), Optional.empty(), 0, EnumSet
                .complementOf(EnumSet.of(Part.RIVERS)));
    }

    public Stated sea(final Optional<Double> stands) {
        return new Stated(stands, follows, warmer, snow, trees, month, fresh, shown);
    }

    public Stated follows(final boolean climate) {
        return new Stated(sea, climate, warmer, snow, trees, month, fresh, shown);
    }

    public Stated warmer(final double degrees) {
        return new Stated(sea, follows, degrees, snow, trees, month, fresh, shown);
    }

    public Stated snow(final Optional<Double> from) {
        return new Stated(sea, follows, warmer, from, trees, month, fresh, shown);
    }

    public Stated trees(final Optional<Double> upTo) {
        return new Stated(sea, follows, warmer, snow, upTo, month, fresh, shown);
    }

    public Stated month(final Optional<Month> it) {
        return new Stated(sea, follows, warmer, snow, trees, it, fresh, shown);
    }

    public Stated fresh(final double centimetres) {
        return new Stated(sea, follows, warmer, snow, trees, month, centimetres, shown);
    }

    /** The same, {@code part} there or not. */
    public Stated with(final Part part, final boolean there) {
        final Set<Part> now = EnumSet.noneOf(Part.class);
        now.addAll(shown);
        if (there) {
            now.add(part);
        } else {
            now.remove(part);
        }
        return new Stated(sea, follows, warmer, snow, trees, month, fresh, now);
    }

    /** As much of it as bears on what the land is covered by: the same whichever parts of it are there. */
    public Stated bearing() {
        return new Stated(sea, follows, warmer, snow, trees, month, month.isPresent() ? fresh : 0, Set.of());
    }

    /** As much of it as bears on its still waters: where the sea stands, and what freezes them. */
    Stated icing() {
        final Stated none = new Stated().sea(sea).with(Part.GROWTH, false);
        return month.isEmpty() ? none : none.follows(follows).warmer(warmer).month(month).fresh(fresh);
    }

    /** The land as it is of itself, with the parts of it there that are there now. */
    public Stated natural() {
        final Stated none = new Stated();
        return new Stated(none.sea, none.follows, none.warmer, none.snow, none.trees, none.month, none.fresh, shown);
    }

    /** How far a climate that is moved with the sea is moved up, in metres. */
    double raised() {
        return follows ? sea.orElse(0.0) : 0;
    }

    /**
     * Where snow, bare ground and trees begin and end, where of itself the land has them at {@code natural}: as is
     * stated; else where the climate has them, moved with the sea and by how much warmer it is.
     */
    public Covering lines(final Covering natural) {
        final double up = warmer * A_DEGREE + raised();
        return new Covering(snow.orElse(natural.snow() + up), natural.bare() + up, trees.orElse(natural.trees() + up),
                natural.stone(), natural.woods(), natural.farms());
    }
}
