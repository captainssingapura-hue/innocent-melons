package melons.innocent.demos.resort;

import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.real.Covering;
import melons.innocent.grounds.real.Gathering;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.core.Felled;
import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * A ski resort in the Changbai mountains as a small map, 8 km square round 42.10 N, 127.495 E: a wooded hill some
 * 1,200 m high with the resort's runs down its north and east, the resort's ground at its foot, lakes beside it and
 * a reservoir at the square's south-west. Found from the open map's own ski runs, which lie within 2.3 km by 2.4 of
 * its middle. Its land and what grows on it so far; nothing is built on it yet.
 */
public record ResortBase() {

    /** How many halvings finer than its measured points its land is made near the eye. */
    private static final int FINE = 5;

    /** Where it is. Its covering by height is a guess for where no land-cover map is in the cache. */
    public Place place() {
        return new Place("A ski resort in the Changbai mountains", 42.10, 127.495, 8_000, 8_000, new Covering(9_999,
                2_600, 2_100));
    }

    /** What its leaves are filled with, out of what was downloaded: all that is known of it. */
    public LandLeaves leaves() {
        return new Gathering(place()).leaves();
    }

    /** Its land. */
    public RealLand land() {
        return new KeptLand(place()).land(FINE);
    }

    /** {@code land} with no tree left on the open ground {@code open} has: its runs cut through its woods. */
    public RealLand cleared(final RealLand land, final Open open) {
        return cleared(land, (across, along) -> open.at(across / 100, along / 100));
    }

    /** {@code land} with no tree on whatever ground is clear, asked each time. */
    public RealLand cleared(final RealLand land, final Felled.Clear clear) {
        return new RealLand(land.place(), land.heights(), new Felled(land.shape(), clear), land.lakes(), land
                .cut());
    }

    /** The base on {@code real}, which is its land: begun over the hill's top, looking east down its runs. */
    public Base base(final RealLand real) {
        return base(real, List.of(), List.of());
    }

    /** The same with {@code composed} built on it, each of one of {@code kinds}: its lifts' stations, say. */
    public Base base(final RealLand real, final List<Generic> kinds, final List<Sited.Asked> composed) {
        final List<Generic> all = new ArrayList<>(List.of(new Tower()));
        all.addAll(kinds);
        return new Mapped(real).base("A ski resort in the Changbai mountains, in winter", all, composed,
                "-530,-180,90,80");
    }
}
