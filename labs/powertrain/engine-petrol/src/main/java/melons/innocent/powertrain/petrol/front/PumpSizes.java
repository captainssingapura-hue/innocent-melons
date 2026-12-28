package melons.innocent.powertrain.petrol.front;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.Held;
import melons.innocent.powertrain.belts.PumpSize;

import java.util.List;
import java.util.Optional;

/** How the petrol engines' water pumps are made, each holding its belt's upper idler on its foot. */
record PumpSizes() {

    /** That of one belt for all, on the timing cover, its necks for hoses of an inch and a half; every size chosen. */
    PumpSize one() {
        return new PumpSize(3.25, 4.25, 6.3, 1.905,
                List.of(new Vec3(0, 23, 5.2), new Vec3(0, 27.9, 5.2), new Vec3(0, 27.9, 14)),
                List.of(new Vec3(-4.2, 21, 5.2), new Vec3(-11.5, 26, 5.2), new Vec3(-11.5, 26, 14)), 2.3,
                List.of(new Spot(-12.5, 21)), List.of(), idler(new BeltRuns().one()), Optional.empty());
    }

    /**
     * That of two belts: ahead of the timing cover's dome over the camshaft, on four legs from the block's front. Its
     * necks are for hoses of an inch and three quarters, as those of a truck's radiator are listed; they point out to
     * either side, there being a fan ahead. Where they are is chosen, and the rest.
     */
    PumpSize two() {
        final List<Held.Bolt> legs = List.of(new Held.Bolt(new Spot(10.5, 19), 0),
                new Held.Bolt(new Spot(-10.5, 19), 0), new Held.Bolt(new Spot(10.5, 12), 0),
                new Held.Bolt(new Spot(-10.5, 12), 0));
        return new PumpSize(6.6, 7.6, 12.2, 2.22,
                List.of(new Vec3(-2, 22, 10.1), new Vec3(-10, 27.5, 10.1), new Vec3(-23, 31.5, 10.1)),
                List.of(new Vec3(2, 22, 10.1), new Vec3(10, 27.5, 10.1), new Vec3(23, 31.5, 10.1)), 8,
                legs.stream().map(Held.Bolt::at).toList(), legs, idler(new BeltRuns().main()), Optional.empty());
    }

    private Spot idler(final BeltLayout belt) {
        return belt.of(BeltLayout.What.UPPER_IDLER).at();
    }
}
