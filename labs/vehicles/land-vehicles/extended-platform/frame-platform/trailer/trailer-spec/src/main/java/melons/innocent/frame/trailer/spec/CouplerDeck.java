package melons.innocent.frame.trailer.spec;

/**
 * The plate under a trailer's nose that lies on what draws it, the pin through it, and what stiffens it: two hats
 * across it, one ahead of the pin and one behind, with two short plates between them either side of that, and two
 * channels from its front to the first hat. In centimetres, along the frame ahead of the pin.
 *
 * @param level  how high its upper side is over the ground, the beams lying on it
 * @param front  where it begins
 * @param broad  where it is as broad as over both beams to
 * @param back   where it ends between them
 * @param tail   where its corners along the beams end, further back
 * @param half   how far out it reaches where it is broad
 * @param within how far out behind that, and how far in its corners there go
 * @param hats   where the front hat begins and ends, and the back one
 * @param reach  how far out the hats reach
 * @param high   how high they are, and all else on it
 * @param ribs   how far out the channels' webs are, and their flanges' edges
 * @param beside how far out the middles of the plates beside the pin are
 */
public record CouplerDeck(double level, double front, double broad, double back, double tail, double half,
                          Within within, Hats hats, double reach, double high, Ribs ribs, double beside) {

    /** Between the beams: how far {@code out} it reaches, and how far {@code in} its corners go. */
    public record Within(double out, double in) {
    }

    /** Where two hats across are: each its front and its back, and how wide the {@code feet} it stands on are. */
    public record Hats(double front, double first, double second, double back, double feet) {
    }

    /** Two channels along, each its web {@code in} from the middle and its flanges {@code out} to there. */
    public record Ribs(double in, double out) {
    }

    public CouplerDeck {
        if (!(front > hats.front && hats.first > 0 && hats.second < 0 && broad > back && hats.back > back
                && back > tail)) {
            throw new IllegalArgumentException("a coupler's pin between its hats, and those on its plate");
        }
    }
}
