package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Summits;
import melons.innocent.grounds.leaves.NamedPeak;
import melons.innocent.grounds.walk.Naming;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What a summit found on a real land is most likely called: the peak of the map that fits it best, of those
 * within {@code within} metres of it, a peak fitting the better the nearer it is and the nearer its height is to
 * the land's, the land reading sharp tops up to a hundred metres low. The summit is found on the land first and
 * the map only names it: where the map has a peak is never taken for where the summit is. A peak of the map names
 * one summit and no more, whichever asks first.
 */
public final class Matched implements Naming {

    private final Place place;
    private final List<NamedPeak> peaks;
    private final double base;
    private final double within;
    private final Set<NamedPeak> taken = new HashSet<>();

    /** Names for the summits of {@code place}, whose land's height nothing is {@code base} metres over the sea. */
    public Matched(final Place place, final List<NamedPeak> peaks, final double base) {
        this(place, peaks, base, 1_200);
    }

    Matched(final Place place, final List<NamedPeak> peaks, final double base, final double within) {
        this.place = place;
        this.peaks = peaks;
        this.base = base;
        this.within = within;
    }

    @Override
    public synchronized Optional<Name> of(final Summits.Summit summit) {
        Optional<NamedPeak> best = Optional.empty();
        double least = Double.POSITIVE_INFINITY;
        for (final NamedPeak peak : peaks) {
            final double north = (peak.at().north() - place.north()) * place.northward() - summit.along() / 100;
            final double east = (peak.at().east() - place.east()) * place.eastward() - summit.across() / 100;
            final double off = Math.hypot(north, east);
            final double unlike = peak.metres().isPresent() ? Math.abs(peak.metres().getAsDouble() - base
                    - summit.high() / 100) : 150;
            if (off <= within && !taken.contains(peak) && off + unlike < least) {
                least = off + unlike;
                best = Optional.of(peak);
            }
        }
        best.ifPresent(taken::add);
        return best.map(peak -> new Name(peak.latin(), peak.metres()));
    }
}
