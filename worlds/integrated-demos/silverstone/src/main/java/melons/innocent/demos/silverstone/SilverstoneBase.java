package melons.innocent.demos.silverstone;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/** The country round Silverstone as a base to build its circuit on, with nothing built on it yet. */
public record SilverstoneBase() {

    public Base base() {
        final SilverstoneLand place = new SilverstoneLand();
        return new Mapped(place.land()).base("Silverstone, from real elevation data", List.of(new Tower()), List.of(),
                place.start());
    }
}
