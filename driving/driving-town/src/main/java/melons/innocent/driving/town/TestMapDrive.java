package melons.innocent.driving.town;

import melons.innocent.driving.roads.RoadDrive;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.rising.Raising;
import melons.innocent.road.tiles.Roads;

import java.io.IOException;

/**
 * The GLM test drive's car driven about the made-up map for roads of every kind ({@link TestMap}), each road that is
 * said to pass over another raised over it, so high as leaves room under. What a run may say of it, {@code
 * -Dtestmap.road=} and the rest, {@link RoadDrive} has.
 */
public final class TestMapDrive {

    /** How far apart in height two roads are where one passes over the other, the deck's depth with it, in metres. */
    private static final double CLEAR = 6.6;
    /** How far along the first road the car starts, in metres. */
    private static final double AT = 200;

    private TestMapDrive() {
    }

    public static void main(final String[] args) throws IOException {
        final TestMap map = new TestMap();
        final Raising.Raised raised = new Raising(map.standards(), CLEAR).raised(map.network());
        System.out.printf("left level %s; not as high as said %s%n", raised.left(), raised.unmet());
        new Soundness(map.standards()).faults(raised.network()).stream().map(Fault::said).forEach(System.out::println);
        new RoadDrive("A made-up map for roads of every kind", "testmap", "Station Avenue 1", AT).driven(new Roads(
                new Layout(raised.network(), map.standards())));
    }
}
