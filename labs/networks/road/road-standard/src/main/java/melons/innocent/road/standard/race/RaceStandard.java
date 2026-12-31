package melons.innocent.road.standard.race;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.spec.Pavement;
import melons.innocent.road.standard.Built;
import melons.innocent.road.standard.Falls;
import melons.innocent.road.standard.Motion;
import melons.innocent.road.standard.Room;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.common.CommonStandard;

/**
 * The common standard for race tracks: how large banked ovals and circuits commonly are, for whoever has no standard of
 * their own for them. A track answers the same questions as any road; an oval's speed is what its bends are gone round
 * at with no more than an everyday tyre's hold, and a circuit's what its tightest bend is, with a racing tyre's. Unlike
 * any other road an oval may be banked as steeply as a roof, and stands on earth as high as that takes. Its numbers are
 * our estimates: no country's standard and no racing body's, and none to be taken for one.
 */
public record RaceStandard() implements Standard<RaceTrack> {

    /** What an oval's bends may be gone round at, in km/h, and how much of a car's weight on its tyres sideways. */
    private static final double SPEED = 200;
    private static final double GRIP = 0.35;
    /** The same of a circuit's tightest bend; how steep that may be, how it is turned, and how far it may be. */
    private static final double HAIRPIN = 40;
    private static final double RACING = 0.95;
    private static final double HILLS = 12;
    private static final double ACROSS = 2;
    private static final double BANKED = 10;
    /** How steep an oval may be along, how it is turned on a straight, and how far it may be in a bend, in percent. */
    private static final double STEEPEST = 3;
    private static final double TURNED = 5;
    private static final double BANKING = 60;
    /** How steeply it falls some way or other at the least, in percent. */
    private static final double DRAINED = 0.5;
    /** The room it takes: over it, round a corner, before a meeting, at a parting, in centimetres. */
    private static final double HEADROOM = 550;
    private static final double CORNER = 1_200;
    private static final double LANDING = 3_000;
    private static final double NOSE = 200;
    /** How far it may be banked up or cut in, and how wide the land it takes may be, in centimetres. */
    private static final double BANK = 1_200;
    private static final double CUTTING = 770;
    private static final double LAND = 8_000;
    /** How many cars go side by side, how wide each one's way is, and how much there is besides along either edge. */
    private static final int WAYS = 3;
    private static final double WAY = 400;
    private static final double SHOULDER = 150;

    @Override
    public String name() {
        return "the common standard for race tracks";
    }

    @Override
    public Authority authority() {
        return CommonStandard.ANYONE;
    }

    @Override
    public Year from() {
        return Year.of(1990);
    }

    @Override
    public Class<RaceTrack> knows() {
        return RaceTrack.class;
    }

    @Override
    public List<RaceTrack> every() {
        return Arrays.stream(RaceTrack.Shape.values()).map(RaceTrack::new).toList();
    }

    @Override
    public Rules rules(final RaceTrack asked) {
        final Pavement pavement = switch (asked.shape()) {
            case OVAL, CIRCUIT -> new Pavement(List.of(new Pavement.Layer("asphalt", 5), new Pavement.Layer("binder",
                    10), new Pavement.Layer("crushed stone", 30)));
        };
        final boolean oval = asked.shape() == RaceTrack.Shape.OVAL;
        return new Rules(oval ? new Motion(SPEED, GRIP) : new Motion(HAIRPIN, RACING), oval ? new Falls(STEEPEST,
                TURNED, 0, BANKING, DRAINED) : new Falls(HILLS, ACROSS, 0, BANKED, DRAINED), new Built(pavement,
                        pavement), new Room(HEADROOM, CORNER, LANDING, NOSE), new Limits(new Given.Stated<>(BANK),
                        new Given.Stated<>(CUTTING), new Given.Stated<>(LAND)));
    }

    /** How wide it all is, in centimetres. */
    public double wide() {
        return WAYS * WAY + 2 * SHOULDER;
    }

    /** How many cars go side by side. */
    public int ways() {
        return WAYS;
    }

    /** How wide the way of each is, in centimetres. */
    public double way() {
        return WAY;
    }

    /** How much there is besides along either edge of those, in centimetres. */
    public double shoulder() {
        return SHOULDER;
    }
}
