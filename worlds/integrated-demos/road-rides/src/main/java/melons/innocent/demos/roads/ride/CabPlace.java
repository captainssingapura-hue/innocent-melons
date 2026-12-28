package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.model.CabMade;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;

/**
 * Where a truck's cab is in the whole of it: its driver's seat is in both.
 *
 * @param cell the cab's safety cell
 */
record CabPlace(SafetyCell cell) {

    /** Where the cab's own nought is in {@code truck}. */
    Vec3 in(final Assembled truck) {
        return seat(truck).minus(seat(new CabMade(cell, true).assembled()));
    }

    private Vec3 seat(final Assembled of) {
        final PartAt cushion = of.placed().keySet().stream().filter(p -> p.side() == Side.LEFT
                && p.part().is(new SeatParts.SeatCushion())).findFirst().orElseThrow();
        return of.at(cushion);
    }
}
