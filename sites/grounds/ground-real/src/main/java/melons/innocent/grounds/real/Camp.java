package melons.innocent.grounds.real;

import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.CoreSize;
import melons.innocent.towers.core.Envelope;
import melons.innocent.towers.core.Footprint;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mount Everest's south base camp with a small tower of glass standing at it: eight storeys, 31.25 m square, on a
 * groundwork of piers down to the solid layer. It stands where the camp is, some 6.7 km west and 1.8 km north of the
 * summit, its footprint one patch of the land's surface exactly, so the land is cut to its pad cleanly.
 */
public record Camp(RealLand real, Tower tower) {

    static final String TOWER = "the glass tower at base camp";
    /** Where the tower's middle is, across and along from the summit, centimetres: the middle of a patch. */
    private static final double ACROSS = -667_187.5;
    private static final double ALONG = 179_687.5;

    public Camp(final RealLand real) {
        this(real, new Tower());
    }

    public Sited sited() {
        return new Sited(real.relief(), tower, List.of(asked()));
    }

    /** The tower, as it is asked to stand: what a base composes it by. */
    public Sited.Asked asked() {
        return new Sited.Asked(tower.existence(TOWER, Map.of(
                tower.footprint(), new Footprint(5, 5, 625), tower.storeys(), new Storeys(8, 450, 390), tower.core(),
                new CoreSize(1_000, 1_000), tower.envelope(), new Envelope.Mirrored())), "eight storeys of glass,"
                + " at the foot of the Khumbu icefall", ACROSS, ALONG, Optional.of(new Filled.Pillars(20)));
    }

    /** Where the tower's middle is across, from the summit, centimetres. */
    public double across() {
        return ACROSS;
    }

    /** Where the tower's middle is along, from the summit, centimetres. */
    public double along() {
        return ALONG;
    }

    /** Where a walk begins: in the air 250 m south of the tower, facing it. */
    public String start() {
        return String.format(java.util.Locale.ROOT, "%.0f,%.0f,0,40", ACROSS / 100, ALONG / 100 - 250);
    }
}
