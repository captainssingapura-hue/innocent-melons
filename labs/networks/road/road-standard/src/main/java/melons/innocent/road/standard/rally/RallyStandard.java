package melons.innocent.road.standard.rally;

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
 * The common standard for rally stages: how forest and mountain roads that stages are driven on commonly are, for
 * whoever has no standard of their own for them. A stage answers the same questions as any road; its speed is what its
 * bends are fit for at the least, not how fast it is driven. It is laid flat across, and hardly banked. Its numbers are
 * our estimates: no country's standard, and none to be taken for one.
 */
public record RallyStandard() implements Standard<RallyStage> {

    /** What every bend may be gone round at, in km/h, and with how much of a car's weight on its tyres sideways. */
    private static final double SPEED = 30;
    private static final double GRIP = 0.5;
    /** How steep it may be along, and how far it may be turned into a bend, in percent. */
    private static final double STEEPEST = 14;
    private static final double BANKING = 4;
    /** The room it takes: over it, round a corner, before a meeting, at a parting, in centimetres. */
    private static final double HEADROOM = 450;
    private static final double CORNER = 1_000;
    private static final double LANDING = 1_500;
    private static final double NOSE = 200;
    /** How far it may be banked up or cut in, and how wide the land it takes may be, in centimetres. */
    private static final double BANK = 420;
    private static final double CUTTING = 770;
    private static final double LAND = 3_000;
    /** How wide the way driven is, and how much of it there is besides along either edge, in centimetres. */
    private static final double WAY = 500;
    private static final double SHOULDER = 50;

    @Override
    public String name() {
        return "the common standard for rally stages";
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
    public Class<RallyStage> knows() {
        return RallyStage.class;
    }

    @Override
    public List<RallyStage> every() {
        return Arrays.stream(RallyStage.Surface.values()).map(RallyStage::new).toList();
    }

    @Override
    public Rules rules(final RallyStage asked) {
        final Pavement pavement = switch (asked.surface()) {
            case GRAVEL -> new Pavement(List.of(new Pavement.Layer("gravel", 10), new Pavement.Layer("crushed stone",
                    25)));
        };
        return new Rules(new Motion(SPEED, GRIP), new Falls(STEEPEST, 0, 0, BANKING, 0), new Built(pavement, pavement),
                new Room(HEADROOM, CORNER, LANDING, NOSE), new Limits(new Given.Stated<>(BANK), new Given.Stated<>(
                        CUTTING), new Given.Stated<>(LAND)));
    }

    /** How wide the way driven is, in centimetres. */
    public double way() {
        return WAY;
    }

    /** How much there is besides along either edge of that, in centimetres. */
    public double shoulder() {
        return SHOULDER;
    }
}
