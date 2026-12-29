package melons.innocent.demos.tai;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;

import java.util.List;

/** Mount Tai as a base to build on, with nothing built on it yet: what its own walk opens. */
public record TaiBase() {

    public Base base() {
        final MountTai tai = new MountTai();
        return new Mapped(tai.land()).base("Mount Tai, from real elevation data", List.of(new Tower()), List.of(),
                tai.start());
    }
}
