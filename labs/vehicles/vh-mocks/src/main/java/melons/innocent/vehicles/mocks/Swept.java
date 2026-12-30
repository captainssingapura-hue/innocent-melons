package melons.innocent.vehicles.mocks;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;

/**
 * What a large rotor goes round in, as it is run into: a box over its middle and one at each of its four sides, in
 * metres.
 *
 * @param called what the rotor is called
 * @param at     where its hub is
 * @param leans  how much lower it is ahead for each metre, as its shaft leans
 * @param in     how far the box over its middle reaches
 * @param out    how far the others do
 * @param half   how far those reach to either side
 */
record Swept(String called, Spot at, double leans, double in, double out, double half) {

    /** How far under its hub and over it. */
    private static final double UNDER = 0.06;
    private static final double OVER = 0.14;

    List<Block> blocks() {
        final double less = leans * (in + out) / 2;
        return List.of(block("", -in, in, -in, in, 0), block(" ahead", -half, half, in, out, -less),
                block(" behind", -half, half, -out, -in, less), block(" left", -out, -in, -half, half, 0),
                block(" right", in, out, -half, half, 0));
    }

    private Block block(final String side, final double left, final double right, final double back,
                        final double front, final double up) {
        return new Block(Block.Sort.WING, called + side, at.plus(new Spot(left, up - UNDER, back)), at.plus(new Spot(
                right, up + OVER, front)));
    }
}
