package melons.innocent.frame.truck.spec;

/**
 * What a truck's radiator stands in: a closed bar across, low between the frame's horns, and up from either end of it
 * a plate bolted to the inside of a horn; so the radiator can be wider than the rails are apart, and stand lower than
 * their tops. In centimetres.
 *
 * @param along  where its middle is along the frame, ahead of the front axle
 * @param top    how high its bar's top is over the ground
 * @param wide   how wide it is along the frame
 * @param high   how high its bar is
 * @param out    how far out from the frame's middle its plates' outer sides are
 * @param plates how high its plates' tops are over the ground
 * @param rests  how far out what the radiator stands on is
 */
public record RadiatorSling(double along, double top, double wide, double high, double out, double plates,
                            double rests) {

    public RadiatorSling {
        if (rests >= out || plates <= top || high <= 0) {
            throw new IllegalArgumentException("a bar between two plates that go up from it: " + top + " to " + plates);
        }
    }
}
