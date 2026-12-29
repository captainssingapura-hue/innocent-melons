package melons.innocent.demos.pragser;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/** Pragser Wildsee as a base to build on, with nothing built on it yet: what its own walk opens. */
public record PragserBase() {

    public Base base() {
        final PragserWildsee lake = new PragserWildsee();
        return new Mapped(lake.land()).base("Pragser Wildsee, from real elevation data", List.of(new Tower()),
                List.of(), lake.start());
    }
}
