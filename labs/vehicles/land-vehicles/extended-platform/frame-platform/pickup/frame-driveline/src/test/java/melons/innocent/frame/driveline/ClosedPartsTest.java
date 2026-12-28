package melons.innocent.frame.driveline;

import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** That every part of the light pickup and the heavy one is closed, and so weighs the same wherever it stands. */
@Tag("slow")
class ClosedPartsTest {

    @ParameterizedTest
    @EnumSource(value = PickupEngine.class, names = {"V6", "V8"})
    void everyPartOfTheLightOne(final PickupEngine engine) {
        closed(new DrivenFrame(new RollingFrame(new PickupFrame(RearKind.LEAF)), engine.figures()).assembled());
    }

    @Test
    void everyPartOfTheHeavyOne() {
        closed(new HeavyDriven(new RollingFrame(new PickupFrame(FrameSize.HEAVY))).assembled());
    }

    private void closed(final Assembled built) {
        assertEquals(List.of(), built.placed().keySet().stream().map(p -> p.part())
                .filter(p -> new Closing().open(p.form()) > 0 || new Weighing().kilograms(p) <= 0)
                .map(p -> p.name()).distinct().sorted().toList());
    }
}
