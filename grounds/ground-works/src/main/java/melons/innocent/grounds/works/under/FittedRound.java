package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a round tunnel, what it supports and the land fit, each as it is stated and none knowing the others: there is
 * rock enough over it all along, and to either side as far as it goes; and room in it for a lorry at either edge of the
 * road.
 *
 * @param tunnel the tunnel
 * @param under  the underside of each thing it supports, in centimetres and over the sea
 * @param land   the land as it lies
 * @param datum  how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedRound(RoundTunnel tunnel, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How much of the land there is over it at the least, in metres. */
    private static final double ROCK = 1.5;
    /** How high a lorry needs it to be over its surface, and how far in from that surface's edge its side is. */
    private static final double LORRY = 5.2;
    private static final double IN = 0.65;
    private static final double APART = 1;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Strip bed = new Bed(tunnel, under).strip();
        final Spot across = bed.right().getFirst().minus(bed.left().getFirst());
        final double half = Math.hypot(across.across(), across.along()) / 2 / METRE;
        if (Math.hypot(half - IN, LORRY - tunnel.middle()) > tunnel.wide() || tunnel.mouth().high() < LORRY) {
            problems.add("there is no room in it for a lorry at the edge of the road");
        }
        if (Math.hypot(half, tunnel.middle()) > tunnel.bored()) {
            problems.add("its surface is wider than it is");
        }
        double least = Double.POSITIVE_INFINITY;
        final List<Spot> line = new BuiltRound(tunnel, bed).line();
        final Strip told = new BuiltRound(tunnel, bed).bed();
        for (int k = 0; k < line.size(); k++) {
            final Spot way = told.right().get(k).minus(told.left().get(k));
            final Spot aside = new Spot(way.across(), 0, way.along()).unit();
            for (double off = -tunnel.bored(); off <= tunnel.bored(); off += APART) {
                final Spot over = line.get(k).plus(aside.times(off * METRE)).plus(new Spot(0, Math.sqrt(tunnel.bored()
                        * tunnel.bored() - off * off) * METRE, 0));
                least = Math.min(least, -new Rim(land, datum).over(over) / METRE);
            }
        }
        if (least < ROCK) {
            problems.add(String.format("there is only %.1f m of the land over it", least));
        }
        return problems;
    }
}
