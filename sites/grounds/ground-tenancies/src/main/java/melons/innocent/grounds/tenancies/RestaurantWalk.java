package melons.innocent.grounds.tenancies;

import melons.innocent.grounds.walk.WalkOnTheRide;

import java.io.IOException;

/**
 * A walk about a hypothetical two-storey restaurant let in a plain shell on the turntable on the shuttle: land before
 * its front, go in at its way in and up its stair to its upper floor while the table turns and the shuttle goes, by
 * the bot or the robot dog ({@code -Dpitch.figure=dog}).
 */
public final class RestaurantWalk {

    private RestaurantWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new WalkOnTheRide("A two-storey restaurant let in a shell on a turntable that is mounted on a shuttle",
                new RestaurantRide().ride(), "0,-9,0,2").run();
    }
}
