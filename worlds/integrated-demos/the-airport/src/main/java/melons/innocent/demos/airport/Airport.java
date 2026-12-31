package melons.innocent.demos.airport;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import melons.innocent.demos.roads.ride.OpenDrive;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.maps.airfield.PortLand;

/**
 * The airport, flown from its runway in the airliner: {@code -Dride.car=} makes it another vehicle, which begins there
 * too, and {@code -Dride.start=across,along,heading} has it begin elsewhere, in metres from the middle and degrees.
 */
public final class Airport {

    /** At the runway's end in the south, looking north along it, three metres up for whoever goes on foot. */
    private static final String START = "0,-1884,0,3";

    private final PortLand land = new PortLand();

    public static void main(final String[] args) throws IOException {
        // before anything opens the card, which reads it
        System.setProperty("bench.checks", System.getProperty("bench.checks", "false"));
        System.setProperty("ride.car", System.getProperty("ride.car", "airliner"));
        new Airport().drive().driven();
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
        return new Base("The airport",
                "a paved runway of 3,800 metres with its lights, a taxiway along it and stands for the" +
                        " widest airliners, on a plain of 20 by 40 kilometres", land.relief(), List.of(), List.of(),
                                new Lettings(), new Furniture(), new Called(peak -> Optional.empty(), land.datum()),
                                        below -> below, START, land.laid());
    }
}
