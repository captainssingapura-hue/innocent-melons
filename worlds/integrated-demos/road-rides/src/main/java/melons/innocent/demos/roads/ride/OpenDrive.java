package melons.innocent.demos.roads.ride;

import java.io.IOException;
import java.util.List;
import java.util.StringTokenizer;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Outing;

/**
 * A base driven over in the car the run asks for ({@link CarAsked}), moved by the off-road engine, with no road needed:
 * set down on the land where a walk of the base begins, or where {@code -Dride.start=} says, across and along in metres
 * and which way it heads in degrees, as {@code 120,-40,90}.
 *
 * @param base    the base
 * @param besides what is on it besides what is composed on it
 */
public record OpenDrive(Base base, List<Besides> besides) {

    private static final double CM = 100;

    public OpenDrive {
        besides = List.copyOf(besides);
    }

    /** Of a base with nothing on it but what is composed. */
    public OpenDrive(final Base base) {
        this(base, List.of());
    }

    /** The run, in a window, until it is closed or ends of itself. */
    public void driven() throws IOException {
        outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        final Frame from = from(System.getProperty("ride.start", base.start()));
        return new Outing(new OverBase(base, besides, new Garage(new CarAsked()), now -> { }).walk(from, false));
    }

    /** Where {@code start} says; what it says after its heading, as how high a walk looks from, is no matter here. */
    Frame from(final String start) {
        final StringTokenizer said = new StringTokenizer(start, ",");
        if (said.countTokens() < 3) {
            throw new IllegalArgumentException("a start is across,along,heading, not " + start);
        }
        final double across = Double.parseDouble(said.nextToken().trim());
        final double along = Double.parseDouble(said.nextToken().trim());
        final double heading = Math.toRadians(Double.parseDouble(said.nextToken().trim()));
        final double up = base.natural().high(across * CM, along * CM);
        return new Frame(new Spot(across * CM, up, along * CM), new Turn(new Spot(0, 1, 0), heading));
    }
}
