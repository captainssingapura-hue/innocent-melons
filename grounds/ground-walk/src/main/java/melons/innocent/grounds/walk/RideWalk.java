package melons.innocent.grounds.walk;

import java.io.IOException;

/**
 * A flight and a walk about a garden that is installed on a turntable mounted on a shuttle: land on the garden and be
 * carried, turned and all, while walking its hill. Opened with {@code -Dground.main=RideWalk}.
 */
public final class RideWalk {

    private RideWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new WalkOnTheRide("A garden installed on a turntable that is mounted on a shuttle", new Ride().ride(),
                "0,-22,0,9").run();
    }
}
