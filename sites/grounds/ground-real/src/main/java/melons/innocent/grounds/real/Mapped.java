package melons.innocent.grounds.real;

import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;

import java.util.List;
import java.util.Optional;

/**
 * A real place as a base to build on: its land as it is measured, its peaks named by the map's where those have
 * been fetched, its heights said over the sea and its spots by their latitude and longitude; and, unless another is
 * said, the sun and the moon standing over the place itself.
 */
public record Mapped(RealLand real) {

    /**
     * The base, called {@code title}, with {@code composed} built on it, each building of one of {@code kinds}, a walk
     * of it beginning at {@code start}; nothing let in what is built.
     */
    public Base base(final String title, final List<Generic> kinds, final List<Sited.Asked> composed,
                     final String start) {
        return base(title, kinds, composed, new Lettings(), start);
    }

    /** As the other, {@code lettings} saying what is let in what is built. */
    public Base base(final String title, final List<Generic> kinds, final List<Sited.Asked> composed,
                     final Lettings lettings, final String start) {
        return base(title, kinds, composed, lettings, new Furniture(), start);
    }

    /** As the other, {@code furniture} standing on its land besides. */
    public Base base(final String title, final List<Generic> kinds, final List<Sited.Asked> composed,
                     final Lettings lettings, final Furniture furniture, final String start) {
        final Place place = real.place();
        final double over = real.heights().base();
        if (System.getProperty("bench.sky.at") == null) {
            System.setProperty("bench.sky.at", place.north() + "," + place.east());
        }
        return new Base(title, real.said(), real.relief(), kinds, composed, lettings, furniture, new Called(
                new Matched(place, real.heights().leaves().peaks().all(), over), 100 * over), below -> new OverTheSea(
                        below, over, Optional.of(place)), start);
    }
}
