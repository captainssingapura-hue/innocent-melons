package melons.innocent.maps.aotai;

import melons.innocent.demos.aotai.OnAoTai;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Matched;
import melons.innocent.grounds.real.Names;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Start;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.land.Course;
import melons.innocent.maps.land.Crest;
import melons.innocent.maps.land.Peaks;
import melons.innocent.maps.land.Profile;
import melons.innocent.maps.land.Spot;
import melons.innocent.towers.core.Tower;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;

/**
 * The Ao-Tai ridge as its walk has it: the same base, its land from the same elevation data and the same list of what
 * is built there.
 *
 * @param real its land
 */
record AoTai(RealLand real) {

    /** Its two ends, degrees north and east: the tops of 鳌山 and 拔仙台. */
    private static final double AO_NORTH = 33.9405783;
    private static final double AO_EAST = 107.4217815;
    private static final double TAI_NORTH = 33.9551193;
    private static final double TAI_EAST = 107.7652754;
    /** How near those the land's own tops are looked for, in metres. */
    private static final double NEAR = 400;
    /** How many of the land's points either way the line is eased over, since it goes from point to point. */
    private static final int EASED = 2;
    /** How many metres apart its height is asked for, and how near it a named peak is to be, to be on it. */
    private static final double APART = 25;
    private static final double BY = 400;

    AoTai() {
        this(new RealLand(new Place("aotai")));
    }

    Base base() {
        return new Mapped(real).base("鳌太线  The Ao-Tai ridge", new Tower(), new OnAoTai().composed(), new Start(
                real).at());
    }

    /** Its peaks: a summit is named as a sign over it is, but by the name written there. */
    Peaks peaks() {
        final Place place = real.place();
        final List<Names.Peak> written = written();
        return new Peaks(base(), new Matched(place, written, real.heights().base()), written.stream().map(peak -> {
            final Course.Point at = point(peak.north(), peak.east());
            return new Spot(peak.name(), at.x(), at.z(), peak.metres());
        }).toList());
    }

    /** Its crest from 鳌山 to 拔仙台, and how it goes up and down, by which of {@code peaks}. */
    Profile crest(final Peaks peaks) {
        final Relief land = real.relief();
        final Course crest = new Crest(land).between("Crest, 鳌山 to 拔仙台", point(AO_NORTH, AO_EAST), point(TAI_NORTH,
                TAI_EAST), NEAR).eased(EASED);
        return new Profile(land, base().called().datum(), crest, APART, peaks.named(), BY);
    }

    private Course.Point point(final double north, final double east) {
        final Place place = real.place();
        return new Course.Point((east - place.east()) * place.eastward(), (north - place.north())
                * place.northward());
    }

    /** The peaks' names where they have been fetched, and none where not: the map is then without them. */
    private List<Names.Peak> written() {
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
