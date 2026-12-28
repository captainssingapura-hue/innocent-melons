package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.frame.truck.axles.RollingTruck;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** All either truck carries, its engine, exhaust, tanks and coupling, clear of its axles however far these go. */
@Tag("slow")
class TruckPosedTest {

    private static final double FINE = 0.5;
    private static final double TOUCHING = 0.5;

    @ParameterizedTest
    @CsvSource({"TRACTOR,9,9,7,7", "TRACTOR,-9,-9,-8,-8", "TRACTOR,-9,9,-7,7", "TRACTOR,9,-9,7,-7",
            "RIGID,9,9,7,7", "RIGID,-9,-9,-8,-8", "RIGID,-9,9,-7,7", "RIGID,9,-9,7,-7"})
    void nothingItCarriesInItsAxlesWay(final TruckKind kind, final double left, final double right,
                                       final double leftBack, final double rightBack) {
        final DrivenTruck truck = new DrivenTruck(new RollingTruck(new TruckFrame(kind)));
        final Assembled built = truck.assembled();
        // a rod's end turns in the bracket that holds it, and is where that is
        final Set<String> joined = truck.platform().connections().stream().map(c -> c.carrier().name() + " and "
                + c.carried().name()).collect(Collectors.toSet());
        final Posture posed = truck.posed(List.of(new Lifted(left, right), new Lifted(leftBack, rightBack),
                new Lifted(leftBack, rightBack)));
        final Posture still = truck.posed(List.of(new Lifted(0, 0), new Lifted(0, 0), new Lifted(0, 0)));
        final List<PartAt> carried = built.placed().keySet().stream().filter(p -> !posed.parts().containsKey(p.said()))
                .toList();
        final List<PartAt> going = built.placed().keySet().stream().filter(p -> posed.parts().containsKey(p.said()))
                .toList();
        assertEquals(List.of(), going.parallelStream().flatMap(one -> {
            final Mesh now = form(built, one, posed);
            return carried.stream().filter(other -> !joined.contains(other.part().name() + " and "
                            + one.part().name()) && !joined.contains(one.part().name() + " and "
                            + other.part().name()) && near(now, form(built, other)))
                    .filter(other -> new Shared(now, form(built, other), FINE).volume()
                            > new Shared(form(built, one, still), form(built, other), FINE).volume() + TOUCHING)
                    .map(other -> one.said() + " in " + other.said());
        }).sorted().toList());
    }

    private Mesh form(final Assembled built, final PartAt part) {
        final Vec3 at = built.at(part);
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners());
    }

    private Mesh form(final Assembled built, final PartAt part, final Posture posture) {
        final Posture.Placed placed = posture.parts().get(part.said());
        final Moved moved = placed.moved();
        final Mesh form = placed.form().orElseGet(() -> form(built, part));
        return new Mesh(form.points().stream().map(moved::of).toList(), form.facings().stream().map(moved::turned)
                .toList(), form.corners());
    }

    /** Whether the boxes round them meet: most do not, and need no closer look. */
    private boolean near(final Mesh one, final Mesh other) {
        for (int k = 0; k < 3; k++) {
            if (end(one, k, 1) < end(other, k, -1) || end(other, k, 1) < end(one, k, -1)) {
                return false;
            }
        }
        return true;
    }

    private double end(final Mesh form, final int which, final int way) {
        return way * form.points().stream().mapToDouble(p -> way * (which == 0 ? p.x() : which == 1 ? p.y() : p.z()))
                .max().orElseThrow();
    }
}
