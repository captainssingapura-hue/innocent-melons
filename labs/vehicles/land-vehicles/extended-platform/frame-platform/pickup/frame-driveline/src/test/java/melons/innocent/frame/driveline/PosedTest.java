package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.driveline.DrivenPickup.Wheels;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Either pickup's chassis with its wheels anywhere: every part still meets what it is joined to, on both sides, so
 * none that should have moved was left behind; and each wheel is as far up as it was said to be.
 */
class PosedTest {

    /** How far a joint may come apart, in centimetres: its rubber gives as much. */
    private static final double RUBBER = 0.35;
    /**
     * And the heavy one's front arms': both are bolted to one stiff axle, so with its wheels 22 cm apart in height it
     * twists the rubber in their eyes, by more the further it leans.
     */
    private static final double TWISTED = 0.85;
    private static final List<Wheels> FRONT = List.of(new Wheels(0, 0), new Wheels(11, -11), new Wheels(-11, 8),
            new Wheels(7, 7));
    private static final List<Wheels> BACK = List.of(new Wheels(0, 0), new Wheels(-11, 11), new Wheels(9, 9),
            new Wheels(-15, 10));

    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void everyJointStillMeetsWithItsWheelsAnywhere(final SprungOn springs) {
        everyJointMeets(new Chassis(new PickupFrame(), PickupEngine.V8, springs), RUBBER);
    }

    @Test
    void theHeavyOnesToo() {
        everyJointMeets(new Chassis(new PickupFrame(FrameSize.HEAVY), PickupEngine.TRUCK_V8, SprungOn.LEAVES),
                TWISTED);
    }

    private void everyJointMeets(final Chassis chassis, final double arms) {
        final Chassis.Made made = chassis.made();
        final Map<String, PartAt> parts = made.assembled().placed().keySet().stream().collect(Collectors.toMap(
                PartAt::said, Function.identity()));
        for (int k = 0; k < FRONT.size(); k++) {
            final Posture posed = made.chassis().driven().posed(FRONT.get(k), BACK.get(k));
            assertTrue(parts.keySet().containsAll(posed.parts().keySet()), "nothing said that it has not");
            assertEquals(List.of(), apart(made, posed, parts, arms), chassis.springs() + ", " + k);
            for (final Map.Entry<String, Double> one : Map.of("left front tyre", FRONT.get(k).left(),
                    "right front tyre", FRONT.get(k).right(), "left rear tyre", BACK.get(k).left(),
                    "right rear tyre", BACK.get(k).right()).entrySet()) {
                final Vec3 middle = middle(made, parts.get(one.getKey()));
                assertEquals(one.getValue(), posed.parts().get(one.getKey()).moved().of(middle).y() - middle.y(), 0.35,
                        one.getKey());
            }
        }
    }

    /** The joints that have come apart, in words. */
    private List<String> apart(final Chassis.Made made, final Posture posed, final Map<String, PartAt> parts,
                               final double arms) {
        final List<String> wrong = new ArrayList<>();
        for (final Connection c : made.platform().connections()) {
            if (c.carrier().group() == Group.ENGINE || c.carried().group() == Group.ENGINE) {
                continue;
            }
            for (final String side : c.carried().paired() ? List.of("right ", "left ") : List.of("")) {
                final PartAt carried = parts.get(side + c.carried().name());
                final PartAt carrier = parts.get(c.carrier().paired() ? side + c.carrier().name() : c.carrier().name());
                if (carrier == null) {
                    continue;
                }
                final Vec3 joint = carried.point(c.to()).at().plus(made.assembled().at(carried));
                final double before = Math.max(off(made, carried, new Posture(Map.of()), joint), 0);
                final Vec3 on = now(made, posed, carrier, joint);
                final Vec3 other = now(made, posed, carried, joint);
                final double gap = on != null && other != null ? on.minus(other).length()
                        : on != null ? off(made, carried, posed, on) - before
                        : other != null ? off(made, carrier, posed, other) - off(made, carrier, new Posture(Map.of()),
                                joint) : 0;
                if (gap > (c.name().startsWith("front radius arm, eye") ? arms : RUBBER)) {
                    wrong.add(c.name() + " " + side + Math.round(gap * 100) / 100.0);
                }
            }
        }
        return wrong;
    }

    /** Where {@code joint} has got to with {@code part}; nothing, where that has been made afresh. */
    private Vec3 now(final Chassis.Made made, final Posture posed, final PartAt part, final Vec3 joint) {
        final Posture.Placed placed = posed.parts().get(part.said());
        return placed == null ? joint : placed.form().isPresent() ? null : placed.moved().of(joint);
    }

    /** How far {@code place} is from the nearest point of {@code part}'s form. */
    private double off(final Chassis.Made made, final PartAt part, final Posture posed, final Vec3 place) {
        final Posture.Placed placed = posed.parts().get(part.said());
        final Moved moved = placed == null ? new Moved() : placed.moved();
        final Vec3 at = placed != null && placed.form().isPresent() ? new Vec3(0, 0, 0) : made.assembled().at(part);
        final Mesh form = placed == null ? part.shape().form() : placed.form().orElseGet(() -> part.shape().form());
        return form.points().stream().mapToDouble(p -> moved.of(p.plus(at)).minus(place).length()).min().orElseThrow();
    }

    /** The middle of a tyre, as wide and as tall as it is. */
    private Vec3 middle(final Chassis.Made made, final PartAt tyre) {
        final List<Vec3> all = tyre.shape().form().points();
        return new Vec3(middle(all, Vec3::x), middle(all, Vec3::y), middle(all, Vec3::z))
                .plus(made.assembled().at(tyre));
    }

    private double middle(final List<Vec3> all, final ToDoubleFunction<Vec3> way) {
        return (all.stream().mapToDouble(way).min().orElseThrow()
                + all.stream().mapToDouble(way).max().orElseThrow()) / 2;
    }
}
