package melons.innocent.demos.airfield;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import melons.innocent.demos.roads.ride.OpenDrive;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.maps.airfield.AirfieldLand;

/**
 * The airfield, flown from its runway in the aeroplane: {@code -Dride.car=} makes it another vehicle, which begins
 * there
 * too, and {@code -Dride.start=across,along,heading} has it begin elsewhere, in metres from the middle and degrees.
 */
public final class Airfield {

    /** At the runway's end in the south, looking north along it, three metres up for whoever goes on foot. */
    private static final String START = "0,-880,0,3";

    private final AirfieldLand land = new AirfieldLand();

    public static void main(final String[] args) throws IOException {
        // before anything opens the card, which reads it
        System.setProperty("bench.checks", System.getProperty("bench.checks", "false"));
        System.setProperty("ride.car", System.getProperty("ride.car", "porter"));
        new Airfield().drive().driven();
    }

    /** What is driven there, or flown. */
    public OpenDrive drive() {
        return new OpenDrive(walk(), Optional.empty(), land.strips());
    }

    /** It gone about on foot. */
    public BaseWalk walk() {
        return new BaseWalk(base(), List.of());
    }

    /** Its land, with its strips laid on it. */
    public Base base() {
        return new Base("The airfield", "a level field with a paved runway of 1,800 metres, a strip of grass beside it,"
                + " a taxiway and a stand, and in the hills round it a strip of gravel that goes up as steeply as 1 in"
                + " 11", land.relief(), List.of(), List.of(), new Lettings(), new Furniture(), new Called(peak ->
                        Optional.empty(), land.datum()), below -> below, START, land.laid());
    }
}
