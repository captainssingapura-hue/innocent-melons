package melons.innocent.demos.offroad;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import melons.innocent.demos.roads.ride.OpenDrive;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.offroad.ParkLand;

/**
 * The off-road park, driven over from the middle of its field by the off-road engine, in the large SUV's mock:
 * {@code -Dride.mock=false} makes it the finished car, and {@code -Dride.start=across,along,heading} has it begin
 * elsewhere, in metres from the middle and degrees.
 */
public final class OffRoadPark {

    /** In the field's middle, looking north to the hills. */
    private static final String START = "0,0,0";

    public static void main(final String[] args) throws IOException {
        // before anything opens the card, which reads it
        System.setProperty("bench.checks", System.getProperty("bench.checks", "false"));
        System.setProperty("ride.mock", System.getProperty("ride.mock", "true"));
        new OffRoadPark().drive().driven();
    }

    /** The drive of it. */
    public OpenDrive drive() {
        return new OpenDrive(base());
    }

    /** Its land, and nothing on it yet. */
    public Base base() {
        final ParkLand land = new ParkLand();
        return new Base("The off-road park", "a level field with hills round it", land.relief(), List.of(), List.of(),
                new Called(peak -> Optional.empty(), land.datum()), below -> below, START);
    }
}
