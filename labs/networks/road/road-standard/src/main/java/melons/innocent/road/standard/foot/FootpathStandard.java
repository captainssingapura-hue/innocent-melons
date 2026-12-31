package melons.innocent.road.standard.foot;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.spec.Pavement;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.standard.Built;
import melons.innocent.road.standard.Falls;
import melons.innocent.road.standard.Motion;
import melons.innocent.road.standard.Room;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.common.CommonStandard;

/**
 * The common standard for footpaths: how the paths that people walk on in the country commonly are, for whoever has no
 * standard of their own for them. It answers the same questions as any road's; its speed is how fast somebody walks,
 * so that it may turn about on the spot. It is laid level across. Its numbers are our estimates: no country's
 * standard, and none to be taken for one.
 */
public record FootpathStandard() implements Standard<Footpath> {

    /** How fast it is walked, in km/h, and with how much of one's weight on one's feet sideways. */
    private static final double SPEED = 4;
    private static final double GRIP = 0.3;
    /** How steep it may be along, in percent, and from where on it is to have steps. */
    private static final double STEEPEST = 55;
    private static final double STEPPED = 16;
    /** The room it takes: over it, round a corner, before a meeting, at a parting, in centimetres. */
    private static final double HEADROOM = 250;
    private static final double CORNER = 100;
    private static final double LANDING = 100;
    private static final double NOSE = 50;
    /** How far it may be banked up or cut in, and how wide the land it takes may be, in centimetres. */
    private static final double BANK = 600;
    private static final double CUTTING = 400;
    private static final double LAND = 2_000;
    /** How wide the way walked is, and how much of it there is besides along either edge, in centimetres. */
    private static final double WAY = 160;
    private static final double SHOULDER = 20;

    @Override
    public String name() {
        return "the common standard for footpaths";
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
    public Class<Footpath> knows() {
        return Footpath.class;
    }

    @Override
    public List<Footpath> every() {
        return Arrays.stream(Footpath.Surface.values()).map(Footpath::new).toList();
    }

    @Override
    public Rules rules(final Footpath asked) {
        final Pavement pavement = switch (asked.surface()) {
            case GRAVEL -> new Pavement(List.of(new Pavement.Layer("gravel", 10), new Pavement.Layer("crushed stone",
                    25)));
        };
        return new Rules(new Motion(SPEED, GRIP), new Falls(STEEPEST, 0, 0, 0, 0), new Built(pavement, pavement),
                new Room(HEADROOM, CORNER, LANDING, NOSE), new Limits(new Given.Stated<>(BANK), new Given.Stated<>(
                        CUTTING), new Given.Stated<>(LAND)));
    }

    /** How wide the way walked is, in centimetres. */
    public double way() {
        return WAY;
    }

    /** How much there is besides along either edge of that, in centimetres. */
    public double shoulder() {
        return SHOULDER;
    }

    /** How steep it is along, in percent, where it has steps from there on. */
    public double stepped() {
        return STEPPED;
    }
}
