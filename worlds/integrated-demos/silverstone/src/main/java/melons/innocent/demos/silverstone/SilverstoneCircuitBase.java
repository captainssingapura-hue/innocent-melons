package melons.innocent.demos.silverstone;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.silverstone.SilverstoneCircuit;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * Silverstone with its circuit, on the land as it is measured the world over: a variant of the place's own base, whose
 * finer survey round the circuit is left out, for the circuit was not found on that.
 */
public record SilverstoneCircuitBase() {

    private static final String NAME = "Silverstone, with its circuit";
    /** Where a walk of it begins: over the infield, looking north along the circuit. */
    private static final String START = "-500,-1700,0,60";

    public Base base() {
        final RealLand land = new SilverstoneLand().measured();
        final Base bare = new Mapped(land).base(NAME, List.of(new Tower()), List.of(),
                START);
        return new Base(NAME, bare.said(), bare.natural(), bare.kinds(), bare.composed(), bare.lettings(), bare
                .furniture(), bare.called(), bare.over(), START, new SilverstoneCircuit().laid(bare.called().datum())
                        .laid());
    }
}
