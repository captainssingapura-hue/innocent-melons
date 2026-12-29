package melons.innocent.demos.offroad;

import melons.innocent.demos.roads.ride.OpenDrive;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Highlighted;
import melons.innocent.grounds.works.Highlights;
import melons.innocent.maps.offroad.ParkLand;
import melons.innocent.maps.offroad.Piece;
import melons.innocent.tenancies.lettings.Lettings;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The off-road park, driven over from the middle of its field by the off-road engine, in the large SUV's mock:
 * {@code -Dride.mock=false} makes it the finished car, and {@code -Dride.start=across,along,heading} has it begin
 * elsewhere, in metres from the middle and degrees.
 */
public final class OffRoadPark {

    /** In the field's middle, looking north to the hills. */
    private static final String START = "0,0,0";
    private static final double CM = 100;

    public static void main(final String[] args) throws IOException {
        // before anything opens the card, which reads it
        System.setProperty("bench.checks", System.getProperty("bench.checks", "false"));
        System.setProperty("ride.mock", System.getProperty("ride.mock", "true"));
        new OffRoadPark().drive().driven();
    }

    /** The drive of it. */
    public OpenDrive drive() {
        return new OpenDrive(walk());
    }

    /** It gone about on foot. */
    public BaseWalk walk() {
        return new BaseWalk(base(), List.of(marked()));
    }

    /** Each of its pieces marked with what it is: seen, and in nobody's way. */
    private Highlights marked() {
        final ParkLand land = new ParkLand();
        return new Highlights(land.relief(), land.pieces().all().stream().map(this::marked).toList());
    }

    private Highlighted marked(final Piece piece) {
        final double west = piece.plot().west() * CM;
        final double south = piece.plot().south() * CM;
        final double east = piece.plot().east() * CM;
        final double north = piece.plot().north() * CM;
        return new Highlighted(piece.called(), new double[] {west, east, east, west}, new double[] {south, south,
                north, north});
    }

    /** Its land, with the pieces that are raised from it, built on it and dug in it. */
    public Base base() {
        final ParkLand land = new ParkLand();
        return new Base("The off-road park", "a level field with slopes on it to climb and to drive along, humps,"
                + " ditches, kerbs, walls, posts, drops and ramps, a strip of each kind of ground, and hills"
                + " round it with a rally loop of gravel through them, and round it all a banked oval", land
                        .relief(), List.of(), List.of(),
                new Lettings(), new Furniture(), new Called(peak -> Optional.empty(), land.datum()), below -> below,
                START, land.laid(), Optional.of(land.course()));
    }
}
