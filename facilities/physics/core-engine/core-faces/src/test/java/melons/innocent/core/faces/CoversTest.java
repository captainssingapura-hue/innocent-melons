package melons.innocent.core.faces;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a thing says it is covered with at a spot is what is seen there. */
class CoversTest {

    private record Tar() implements Node {
    }

    private record Paint() implements Node {
    }

    private record Side() implements Node {
    }

    private static final Spot UP = new Spot(0, 1, 0);

    /** Ten metres of road that climbs one in ten, a line of paint a centimetre over it, and its side. */
    private final Covers road = new Covers(new Faces(List.of(), List.of(sheet(new Tar(), UP, spot(-300, 0), spot(300,
            0), spot(300, 1_000), spot(-300, 1_000)), sheet(new Paint(), UP, spot(-5, 0).plus(UP), spot(5, 0).plus(UP),
                    spot(5, 1_000).plus(UP), spot(-5, 1_000).plus(UP)), sheet(new Side(), new Spot(1, 0, 0), spot(300,
                            0), spot(300, 1_000), spot(300, 1_000).minus(UP.times(30)), spot(300, 0).minus(UP.times(
                                    30))))));

    private Spot spot(final double across, final double along) {
        return new Spot(across, along / 10, along);
    }

    private Sheet sheet(final Node of, final Spot faces, final Spot... corners) {
        return new Sheet(List.of(new Patch(List.of(corners), List.of(faces, faces, faces, faces))), new Cover(of));
    }

    private Optional<Node> of(final Covers covers, final Spot spot) {
        return covers.at(spot).map(Cover::material);
    }

    @Test
    void paintIsWhatIsSeenWhereThereIsAnyAndTheRoadBesideIt() {
        for (final double along : new double[] {3, 400, 997}) {
            assertEquals(Optional.of(new Paint()), of(road, spot(0, along)));
            assertEquals(Optional.of(new Paint()), of(road, spot(-4.9, along)));
            assertEquals(Optional.of(new Tar()), of(road, spot(7, along)));
            assertEquals(Optional.of(new Tar()), of(road, spot(-250, along)));
        }
    }

    @Test
    void atItsEdgeItIsItsTopAndDownItsSideThatAndNothingFarFromIt() {
        assertEquals(Optional.of(new Tar()), of(road, spot(300, 500)));
        assertEquals(Optional.of(new Side()), of(road, spot(300, 500).minus(UP.times(12))));
        assertEquals(Optional.empty(), of(road, spot(320, 500)));
        assertEquals(Optional.empty(), of(road, spot(0, 500).plus(UP.times(40))));
    }

    @Test
    void aBoxIsWhatItIsOnEverySideAndAFinishOnItsTopIsOnItsTopAlone() {
        final Covers floor = new Covers(new Faces(List.of(new Panel(new Bounds(new Spot(0, -20, 0), new Spot(400, 0,
                400)), new Cover(new Side())), new Panel(new Bounds(new Spot(100, 0, 100), new Spot(200, 2, 200)),
                        new Cover(new Paint())))));
        assertEquals(Optional.of(new Paint()), of(floor, new Spot(150, 0, 150)));
        assertEquals(Optional.of(new Side()), of(floor, new Spot(250, 0, 150)));
        assertEquals(Optional.of(new Side()), of(floor, new Spot(150, -20, 150)));
        assertEquals(Optional.of(new Side()), of(floor, new Spot(400, -10, 150)));
    }
}
