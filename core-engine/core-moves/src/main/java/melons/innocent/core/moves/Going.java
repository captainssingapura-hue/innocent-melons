package melons.innocent.core.moves;

import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Climbing;

import java.util.Optional;

/**
 * A figure going over surfaces, as one tick leaves it.
 *
 * @param feet  where its feet are, which come up and down to the surface's height in a little while
 * @param going how it goes over the ground, in centimetres a second
 * @param on    the surface it is on, as it is there; of a move under way, the one it left
 * @param under the move under way, if it is in the middle of one: a stride across or a climb
 * @param ahead the surface ahead as last read, if it was
 */
public record Going(Spot feet, Spot going, Found on, Optional<Under> under, Optional<Section> ahead) {

    /** How far over and under where it was its surface is looked for again, in centimetres. */
    private static final double NEAR = 1;

    /** A move that takes a while. */
    public sealed interface Under {

        /** Across a gap. */
        record Across(Striding striding) implements Under {
        }

        /** Up onto something. */
        record Up(Climbing climbing, Found onto) implements Under {
        }
    }

    /** Come onto {@code on} with its feet at {@code feet}, going so, with nothing read ahead. */
    public Going(final Spot feet, final Spot going, final Found on) {
        this(feet, going, on, Optional.empty(), Optional.empty());
    }

    /**
     * It carried along by what it is on, or by what it is coming onto in the middle of a move: all of it as it was to
     * that, and the surfaces found afresh among what is now {@code around} it. What was read ahead is read again.
     */
    public Going carried(final Carried by, final Surroundings around) {
        final Optional<Under> also = under.map(move -> switch (move) {
            case Under.Across(Striding is) -> new Under.Across(new Striding(by.spot(is.from()), by.spot(is.to()),
                    again(is.onto(), by.spot(is.to()), by, around), is.gone()));
            case Under.Up(Climbing is, Found onto) -> new Under.Up(new Climbing(by.spot(is.from()), by.spot(is.to()),
                    is.onto(), is.seconds(), is.done()), again(onto, by.spot(is.to()), by, around));
        });
        return new Going(by.spot(feet), by.way(going), again(on, by.spot(stood()), by, around), also, Optional.empty());
    }

    /** {@code found}, the surface that was at what is now {@code spot}, as it is there now. */
    private Found again(final Found found, final Spot spot, final Carried by, final Surroundings around) {
        return around.surfaces().stream().filter(surface -> surface.provider().equals(found.on().provider()))
                .flatMap(surface -> surface.under(spot.across(), spot.along(), spot.up() + NEAR, 2 * NEAR).stream()
                        .map(footing -> new Found(surface, footing))).findFirst()
                .orElseGet(() -> new Found(found.on(), new Footing(spot.up(), found.footing().grip(),
                        by.way(found.footing().faces()))));
    }

    /** Where its feet would be if they were already down on its surface. */
    public Spot stood() {
        return new Spot(feet.across(), on.high(), feet.along());
    }
}
