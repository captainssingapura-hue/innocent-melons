package melons.innocent.core.posture;

import java.util.List;
import java.util.Optional;

/**
 * Every offer made for one part of the body, in the order the movements were asked for. The offer that wants the
 * part most has it. Two that want it as much is a tie, which is largely to be avoided: the later asked has the
 * part, and a warning is said, for it will look awkward or hilarious in the game.
 *
 * @param made the offers, the earliest asked first
 * @param <P>  what holds such a part
 */
public record Offers<P>(List<Offer<P>> made) {

    /** The offer that has the part: the highest, and of several as high the latest; none if none was made. */
    public Optional<Offer<P>> held() {
        Optional<Offer<P>> held = Optional.empty();
        for (final Offer<P> offer : made) {
            if (held.isEmpty() || offer.at().compareTo(held.get().at()) >= 0) {
                held = Optional.of(offer);
            }
        }
        return held;
    }

    /** What is to be said of a tie for {@code part}: the movements that wanted it as much; nothing if none tied. */
    public Optional<String> warned(final String part) {
        final Optional<Offer<P>> held = held();
        if (held.isEmpty()) {
            return Optional.empty();
        }
        final List<String> wanting = made.stream().filter(offer -> offer.at() == held.get().at())
                .map(offer -> offer.by().name()).toList();
        return wanting.size() < 2 ? Optional.empty() : Optional.of(String.join(" and ", wanting) + " both want "
                + part + ": " + held.get().by().name() + ", asked later, has it");
    }
}
