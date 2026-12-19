package melons.innocent.maps.everest;

import melons.innocent.demos.everest.OnEverest;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.maps.land.Chart;
import melons.innocent.maps.real.RealMap;
import melons.innocent.towers.core.Tower;

/**
 * The base map of Mount Everest: the base its walk opens, with what is built there, and its peaks by the names on the
 * signs over them. Whatever is designed for it is laid over its {@link #chart}, from a module of its own.
 *
 * @param map the mountain
 */
public record Everest(RealMap map) {

    public Everest() {
        this(new RealLand(new Place("everest")), new Tower());
    }

    private Everest(final RealLand real, final Tower tower) {
        this(real, tower, new OnEverest(real, tower));
    }

    private Everest(final RealLand real, final Tower tower, final OnEverest built) {
        this(new RealMap(real, "Mount Everest", built.kinds(), built.composed(), built.lettings(),
                built.camp().start()));
    }

    /** The base map, to add to. */
    public Chart chart() {
        return map.chart(map.signed());
    }
}
