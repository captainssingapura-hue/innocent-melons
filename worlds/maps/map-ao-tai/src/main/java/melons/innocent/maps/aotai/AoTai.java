package melons.innocent.maps.aotai;

import melons.innocent.demos.aotai.AoTaiLakes;
import melons.innocent.demos.aotai.OnAoTai;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Start;
import melons.innocent.maps.land.Chart;
import melons.innocent.maps.land.Peaks;
import melons.innocent.maps.land.Profile;
import melons.innocent.maps.real.RealMap;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * The base map of the Ao-Tai ridge: the base its walk opens, its peaks by the names written there, and its crest.
 * Whatever is designed for the ridge is laid over its {@link #chart}, from a module of its own.
 *
 * @param map   the ridge
 * @param peaks its peaks
 * @param crest its crest from 鳌山 to 拔仙台
 */
public record AoTai(RealMap map, Peaks peaks, Profile crest) {

    /** The crest's two ends, degrees north and east. */
    private static final double AO_NORTH = 33.9405783;
    private static final double AO_EAST = 107.4217815;
    private static final double TAI_NORTH = 33.9551193;
    private static final double TAI_EAST = 107.7652754;

    public AoTai() {
        this(new RealLand(new Place("aotai"), new AoTaiLakes().all()));
    }

    private AoTai(final RealLand real) {
        this(new RealMap(real, "鳌太线  The Ao-Tai ridge", List.of(new Tower()), new OnAoTai().composed(),
                new Start(real).at()));
    }

    private AoTai(final RealMap map) {
        this(map, map.written());
    }

    private AoTai(final RealMap map, final Peaks peaks) {
        this(map, peaks, map.crest("Crest, 鳌山 to 拔仙台", map.point(AO_NORTH, AO_EAST), map.point(TAI_NORTH, TAI_EAST),
                peaks));
    }

    /** The base map, to add to. */
    public Chart chart() {
        return map.chart(peaks, crest);
    }
}
