package melons.innocent.demos.sepang;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/** The country round Sepang as a base to build its circuit on, with nothing built on it yet. */
public record SepangBase() {

    public Base base() {
        final SepangLand place = new SepangLand();
        return new Mapped(place.land()).base("Sepang, from real elevation data", List.of(new Tower()), List.of(), place
                .start());
    }
}
