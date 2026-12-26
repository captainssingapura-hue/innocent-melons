package melons.innocent.maps.real;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Matched;
import melons.innocent.grounds.real.Names;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import melons.innocent.maps.land.Chart;
import melons.innocent.maps.land.Composed;
import melons.innocent.maps.land.Course;
import melons.innocent.maps.land.Crest;
import melons.innocent.maps.land.Line;
import melons.innocent.maps.land.Peaks;
import melons.innocent.maps.land.Profile;
import melons.innocent.maps.land.Spot;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;

/**
 * The map of a place of the Earth: the base its walk opens, from the same elevation data, its peaks by one name or
 * another, and the crest between any two of its spots.
 *
 * @param real its land
 * @param base the base, with whatever is composed on it
 */
public record RealMap(RealLand real, Base base) {

    /** Whose the elevation data is, and whose the peaks' names. */
    private static final String LAND = "Produced using Copernicus WorldDEM-30 © DLR e.V. 2010-2014 and"
            + " © Airbus Defence and Space GmbH 2014-2018, provided under COPERNICUS by the European Union"
            + " and ESA; all rights reserved.";
    private static final String NAMES = "Peaks' names © OpenStreetMap contributors, ODbL";
    /** How near the crest's ends the land's own tops are looked for, in metres. */
    private static final double NEAR = 400;
    /** How many of the land's points either way a crest is eased over, since it goes from point to point. */
    private static final int EASED = 2;
    /** How many metres apart its height is asked for, and how near it a named peak is to be, to be on it. */
    private static final double APART = 25;
    private static final double BY = 400;

    /** The map of {@code real}, with what is composed there and nothing let, its walk beginning at {@code start}. */
    public RealMap(final RealLand real, final String title, final List<Generic> kinds,
                   final List<Sited.Asked> composed, final String start) {
        this(real, title, kinds, composed, new Lettings(), start);
    }

    /**
     * The map of {@code real}, with what is composed there, of those kinds of building, and what is let in it,
     * its walk beginning at {@code start}.
     */
    public RealMap(final RealLand real, final String title, final List<Generic> kinds,
                   final List<Sited.Asked> composed, final Lettings lettings, final String start) {
        this(real, new Mapped(real).base(title, kinds, composed, lettings, start));
    }

    /** Its peaks by the names on the signs over them in its walk, which are in Latin letters. */
    public Peaks signed() {
        return new Peaks(base, base.called().naming(), List.of());
    }

    /** Its peaks by the names written there, in whatever letters; a summit's is found as a sign's is. */
    public Peaks written() {
        final List<Names.Peak> written = fetched();
        return new Peaks(base, new Matched(real.place(), written, real.heights().base()), written.stream().map(peak -> {
            final Course.Point at = point(peak.north(), peak.east());
            return new Spot(peak.name(), at.x(), at.z(), peak.metres());
        }).toList());
    }

    /** Where a spot of the Earth is on it, so many degrees north and east. */
    public Course.Point point(final double north, final double east) {
        final Place place = real.place();
        return new Course.Point((east - place.east()) * place.eastward(), (north - place.north())
                * place.northward());
    }

    /** The crest from near one spot to near another, how it goes up and down, and by which of {@code peaks}. */
    public Profile crest(final String name, final Course.Point from, final Course.Point to, final Peaks peaks) {
        final Course crest = new Crest(real.relief()).between(name, from, to, NEAR).eased(EASED);
        return new Profile(real.relief(), base.called().datum(), crest, APART, peaks.named(), BY);
    }

    /** It with {@code peaks} and what is composed on it: what any feature of the place is laid over. */
    public Chart chart(final Peaks peaks) {
        return topped(new Chart(base, LAND), peaks);
    }

    /** It with a course besides, drawn under the peaks and its profile under the map. */
    public Chart chart(final Peaks peaks, final Profile along) {
        return topped(new Chart(base, LAND).with(new Line(along)).along(along), peaks);
    }

    private Chart topped(final Chart land, final Peaks peaks) {
        return land.with(peaks).credited(NAMES).with(new Composed(base));
    }

    /** The peaks' names where they have been fetched, and none where not: the map is then without them. */
    private List<Names.Peak> fetched() {
        final Names names = new Names(real.place());
        if (!names.had()) {
            return List.of();
        }
        try {
            return new Written(Files.readString(names.file())).peaks();
        } catch (final IOException failed) {
            throw new UncheckedIOException(failed);
        }
    }
}
