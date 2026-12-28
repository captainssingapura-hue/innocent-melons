package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.rack.loads.Stationary;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Heights;
import melons.innocent.rack.spec.RackSize;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The pickup on the rack with the posts anywhere: every tyre on its own pan or over it, and its frame off the stands.
 */
class StoodOnTest {

    private static final Weighed.Cargo NONE = new Weighed.Cargo(0, 0, 0);

    private StoodOn on(final SprungOn springs) {
        return new StoodOn(new PickupOnRack(new Chassis(new PickupFrame(), PickupEngine.V6, springs).made()),
                RackSize.LIGHT.figures());
    }

    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void everyTyreOnItsPanOrOverIt(final SprungOn springs) {
        final StoodOn on = on(springs);
        for (final Stationary way : Stationary.values()) {
            for (final double by : new double[] {10, 20}) {
                for (final boolean held : new boolean[] {false, true}) {
                    final Heights heights = way.heights(2, by);
                    final StoodOn.Found found = on.found(new StoodOn.Tried(heights, held, NONE));
                    final String said = springs + " " + way + " " + by + " " + held;
                    tyre(found, "left front tyre", heights.left().getFirst(), found.resting().left().getFirst().load(),
                            said);
                    tyre(found, "right front tyre", heights.right().getFirst(), found.resting().right().getFirst()
                            .load(), said);
                    tyre(found, "left rear tyre", heights.left().getLast(), found.resting().left().getLast().load(),
                            said);
                    tyre(found, "right rear tyre", heights.right().getLast(), found.resting().right().getLast()
                            .load(), said);
                }
            }
        }
    }

    /** A tyre that presses is on its pan, one leaning too, to a millimetre and a half; one that hangs is over it. */
    private void tyre(final StoodOn.Found found, final String name, final double post, final double load,
                      final String said) {
        final Posture.Placed tyre = found.posture().parts().get(name);
        final double low = tyre.form().orElseThrow().points().stream().map(tyre.moved()::of).mapToDouble(Vec3::y).min()
                .orElseThrow() - RackSize.LIGHT.figures().ground() - post;
        assertTrue(low > -1e-6 && (load > 0 ? low < 0.15 : low < 12), name + " " + low + " over its pan, " + said);
    }

    /** Both its front wheels let down as far as they go: the frame comes down with them, and meets no stand. */
    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void itsFrameClearOfTheStandsLetDown(final SprungOn springs) {
        final StoodOn on = on(springs);
        final Assembled all = on.assembled();
        final Map<String, PartAt> parts = all.placed().keySet().stream().collect(Collectors.toMap(PartAt::said,
                Function.identity()));
        for (final Heights low : new Heights[] {new Heights(2).both(0, -20), new Heights(2).left(0, -20)
                .left(1, -20)}) {
            final Posture posture = on.found(new StoodOn.Tried(low, false, NONE)).posture();
            for (final String rail : new String[] {"left middle rail", "left rear rail"}) {
                for (final String jaw : new String[] {"left front stand jaw", "left rear stand jaw"}) {
                    assertEquals(0, new Shared(mesh(all, parts.get(rail), posture), mesh(all, parts.get(jaw), posture),
                            0.25).volume(), rail + " in " + jaw);
                }
            }
        }
    }

    private Mesh mesh(final Assembled all, final PartAt part, final Posture posture) {
        final Moved moved = posture.parts().get(part.said()).moved();
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> moved.of(p.plus(all.at(part))))
                .toList(), form.facings().stream().map(moved::turned).toList(), form.corners());
    }
}
