package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;

import java.util.Optional;
import java.util.function.Function;

/**
 * What stands in a land's woods: its bare trees and its evergreens, each a {@link Grove} of its own, one of which there
 * may be none of. What it says of a spot goes by how much of what stands there is evergreen, of one; where there is
 * only one of the two, it is what that one says, whatever the spot. The evergreens may be drawn {@code apart}, by
 * something else: then they fill nothing here, and the bare trees are all that is seen of it.
 */
record Stood(Optional<Grove> bare, Optional<Grove> green, boolean apart) {

    /** How much of a view is filled at a height by each centimetre looked through: all of it, and the evergreens'. */
    record Filled(Real all, Real green) {
    }

    /** Whether there are both. */
    boolean mixed() {
        return bare.isPresent() && green.isPresent();
    }

    private Grove only() {
        return bare.or(() -> green).orElseThrow();
    }

    /** How high the highest tree is. */
    double top() {
        return Math.max(bare.map(Grove::top).orElse(0.0), green.map(Grove::top).orElse(0.0));
    }

    /** What either comes to: the evergreens, or the others; where there is only one, that. */
    Colour hue(final boolean evergreen) {
        final Vec3 hue = (evergreen ? green.or(() -> bare) : bare.or(() -> green)).orElseThrow().hue();
        return new Colour(hue.x(), hue.y(), hue.z());
    }

    /** What the two say, each {@code of} it as much as there is of it: {@code share} evergreen. */
    private Real both(final Real share, final Function<Grove, Real> of) {
        return mixed() ? of.apply(bare.orElseThrow()).mixed(of.apply(green.orElseThrow()), share) : of.apply(only());
    }

    /** How much is filled at {@code height}, looked through at {@code level}, the sine of how steep. */
    Filled filled(final Real height, final Real level, final Real share) {
        final Function<Grove, Real> of = grove -> grove.at(height).times(grove.fills(level)).times(grove.amount());
        if (!mixed()) {
            return new Filled(apart && bare.isEmpty() ? new Real(0) : of.apply(only()), new Real(0));
        }
        final Real evergreen = apart ? new Real(0) : of.apply(green.orElseThrow()).times(share);
        return new Filled(of.apply(bare.orElseThrow()).times(new Real(1).less(share)).plus(evergreen), evergreen);
    }

    /** How much is over {@code height}, looked through at {@code level}. */
    Real over(final Real height, final Real level, final Real share) {
        return both(share, grove -> new Real(1).less(grove.under(height)).times(grove.fills(level)));
    }

    /** How much is between two heights, each a share of the highest tree's, looked through at {@code level}. */
    Real between(final double low, final double high, final Real level, final Real share) {
        return both(share, grove -> grove.fills(level).times(grove.share(Math.min(1, low * top() / grove.top()),
                Math.min(1, high * top() / grove.top()))));
    }
}
