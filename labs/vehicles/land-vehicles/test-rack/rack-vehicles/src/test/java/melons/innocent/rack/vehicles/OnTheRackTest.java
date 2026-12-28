package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.truck.TruckChassis;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.rack.model.Rack;
import melons.innocent.rack.spec.RackSet;
import melons.innocent.rack.spec.RackSize;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Each vehicle on the rack for it, the trucks on the heavy one, the rest on the light: it takes it, every tyre stands
 * on its pan, and nothing of the rack is where any of the vehicle is, held or let go.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class OnTheRackTest {

    /** A part, and its form where it stands. */
    private record Placed(PartAt part, Mesh form) {
    }

    private Stream<OnRack> vehicles() {
        return Stream.concat(Stream.of(new GlmOnRack(), new TruckOnRack(new TruckChassis().made()),
                new TruckOnRack(new TruckChassis(TruckKind.RIGID).made()),
                new PickupOnRack(new Chassis(new PickupFrame(FrameSize.HEAVY), PickupEngine.TRUCK_V8, SprungOn.LEAVES)
                        .made())), Arrays.stream(SprungOn.values()).map(s ->
                new PickupOnRack(new Chassis(new PickupFrame(), PickupEngine.V8, s).made())));
    }

    @ParameterizedTest
    @MethodSource("vehicles")
    void standsOnItAndNothingOfItInTheRacksWay(final OnRack vehicle) {
        final RackSet free = new RackSet((vehicle instanceof TruckOnRack ? RackSize.HEAVY : RackSize.LIGHT)
                .figures(), vehicle.stance());
        assertEquals(List.of(), free.problems());
        final Assembled own = vehicle.assembled();
        for (final RackSet set : List.of(free, free.holding(true))) {
            final List<Placed> all = new Rack(set).carrying(own).placed().entrySet().parallelStream()
                    .map(e -> new Placed(e.getKey(), standing(e.getKey(), e.getValue()))).toList();
            assertEquals(List.of(), all.parallelStream().filter(r -> r.part().part().group() == Group.RACK
                    && r.part().side() != Side.LEFT).flatMap(r -> all.stream()
                    .filter(p -> p.part().part().group() != Group.RACK).map(p -> met(r, p))
                    .filter(s -> !s.isEmpty())).toList(), "held: " + set.held());
        }
        own.placed().forEach((part, at) -> {
            if (part.part().group() == Group.TYRES) {
                assertEquals(0, part.shape().form().points().stream().mapToDouble(v -> v.y() + at.y()).min()
                        .orElseThrow(), 0.02, part.said());
            }
        });
    }

    /** How much of {@code part} is in {@code rack}'s place, in words; nothing where none is. */
    private String met(final Placed rack, final Placed part) {
        final double shared = new Shared(rack.form(), part.form(), 0.25).volume();
        return shared > 0.05 ? rack.part().said() + " in " + part.part().said() + ": " + shared : "";
    }

    private Mesh standing(final PartAt part, final Vec3 at) {
        return new Merged(List.of(new Merged.Placed(part.shape().form(), new Mat4(at)))).mesh();
    }
}
