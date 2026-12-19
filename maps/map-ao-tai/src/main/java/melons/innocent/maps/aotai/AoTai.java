package melons.innocent.maps.aotai;

import melons.innocent.demos.aotai.OnAoTai;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Matched;
import melons.innocent.grounds.real.Names;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Start;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.land.Peaks;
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
        return new Peaks(base(), new Matched(place, written, real.heights().base()), written.stream().map(peak ->
                new Spot(peak.name(), (peak.east() - place.east()) * place.eastward(), (peak.north() - place.north())
                * place.northward(), peak.metres())).toList());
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
