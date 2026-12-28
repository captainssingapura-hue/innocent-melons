package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.StepParts;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.Steps;
import melons.innocent.frame.truck.spec.TruckFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A truck's steps: every form closed and none in another, however thick; joined; and as the law asks. */
class StepsMadeTest {

    private static final double LEAST = 0.2;
    /** What the law asks: how high the lowest may be, how wide a foot is, how wide a truck may be. */
    private static final double LOWEST = 60.9;
    private static final double FOOT = 12.7;
    private static final double WIDEST = 259.08;

    @Test
    void everyPartTouchingWhatItIsJoinedTo() {
        final StepsMade made = new StepsMade(new Steps(new TruckFrame()));
        assertEquals(List.of(), new Stood(made.pieced()).loose(made.connections(), 0.1));
        assertEquals(4, made.pieced().pieces().size());
        assertEquals(4, made.connections().size());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.45, 1.2})
    void everyFormClosedAndNoneInAnotherHoweverThick(final double thick) {
        Steps steps = new Steps(new TruckFrame());
        for (final Leaf<?> kind : new StepParts().tree().leaves()) {
            steps = steps.thickened(kind, thick);
        }
        final Stood stood = new Stood(new StepsMade(steps).pieced());
        stood.closed();
        assertEquals(List.of(), stood.met(LEAST));
    }

    @Test
    void asTheLawAsksAndTheWayUpInEvenParts() {
        final Steps steps = new Steps(new TruckFrame());
        final double floor = new CabStance().under();
        assertTrue(steps.ups().getFirst() < LOWEST);
        assertTrue(steps.tread().out() - steps.tread().in() > FOOT);
        final double far = new Stood(new StepsMade(steps).pieced()).forms().values().stream()
                .flatMap(f -> f.points().stream()).mapToDouble(Vec3::x).max().orElseThrow();
        assertTrue(2 * far < WIDEST, "as wide as " + 2 * far);
        assertTrue(floor + 14.4 - steps.ups().getLast() < steps.ups().getFirst(), "the last rise no higher");
    }

    /**
     * 450 lb on a tread's middle, and at an arm's end alone: neither bends past half of what its metal bears, soft
     * steel 25 kN and aluminium 24 kN for each square centimetre.
     */
    @Test
    void bearsWhatTheLawAsks() {
        final Steps steps = new Steps(new TruckFrame());
        final double load = 2.0;
        final Steps.Arm arm = steps.arm();
        final double wall = steps.thick().of(new StepParts.StepHanger());
        final double pipe = (cube(arm.wide(), arm.high()) - cube(arm.wide() - 2 * wall, arm.high() - 2 * wall))
                / (arm.high() / 2);
        final double reach = (steps.tread().in() + steps.tread().out()) / 2 - 45;
        assertTrue(load * reach / pipe < 25 / 2.0, "the arm " + load * reach / pipe);
        final double sheet = steps.thick().of(new StepParts.StepTread());
        final double high = steps.tread().high();
        final double length = steps.mounts().all().getFirst().along() - steps.mounts().all().getLast().along();
        final double solid = steps.tread().out() - steps.tread().in() - 2 * steps.tread().slot().across();
        final double sides = 2 * sheet * (high - sheet);
        final double middle = (solid * sheet * sheet / 2 + sides * (high + sheet) / 2) / (solid * sheet + sides);
        final double stiff = solid * sheet * Math.pow(middle - sheet / 2, 2) + cube(2 * sheet, high - sheet)
                + sides * Math.pow((high + sheet) / 2 - middle, 2);
        final double tread = load * length / 4 * (high - middle) / stiff;
        assertTrue(tread < 24 / 2.0, "the tread " + tread);
    }

    private double cube(final double wide, final double high) {
        return wide * high * high * high / 12;
    }
}
