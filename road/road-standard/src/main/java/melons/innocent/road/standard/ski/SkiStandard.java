package melons.innocent.road.standard.ski;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.standard.Built;
import melons.innocent.road.standard.Falls;
import melons.innocent.road.standard.Motion;
import melons.innocent.road.standard.Room;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.common.CommonStandard;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * The common standard for ski runs: how runs are nearly everywhere, for whoever has no standard of their own for them.
 * A run answers the same questions as any road: how fast it is laid out for, how steep it may be, what it is built of,
 * the room it takes, how far off the ground it may stand. It is laid flat across on a straight, with no crown, and may
 * be banked into a bend. Besides those it says two things a road does not ask: how wide a run of a class usually is,
 * and how steep it must be at least for a skier to keep going. Its numbers are our estimates, of the size runs
 * commonly are: no country's standard, and none to be taken for one.
 */
public record SkiStandard() implements Standard<SkiRun> {

    private static final Snowpacks SNOW = new Snowpacks();
    /** The room a machine that combs a run takes: over it, round a corner, before a meeting of runs, at a parting. */
    private static final double HEADROOM = 500;
    private static final double CORNER = 1_200;
    private static final double LANDING = 2_000;
    private static final double NOSE = 300;
    /** How far a run may be banked up or cut in before something other than the ground carries it. */
    private static final double BANK = 600;
    private static final double CUTTING = 800;
    /** How many times its own width the land a run takes may be, its banks and cuttings among it. */
    private static final double LAND = 2.5;

    @Override
    public String name() {
        return "the common standard for ski runs";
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
    public Class<SkiRun> knows() {
        return SkiRun.class;
    }

    @Override
    public List<SkiRun> every() {
        return Stream.concat(Arrays.stream(SkiRun.Grade.values()).<SkiRun>map(SkiRun.Piste::new),
                Stream.of(new SkiRun.Track(), new SkiRun.Park())).toList();
    }

    @Override
    public Rules rules(final SkiRun asked) {
        return new Rules(new Motion(asked.speed(), grip(asked)), new Falls(steepest(asked), 0, 0, banking(asked), 0),
                new Built(asked instanceof SkiRun.Track ? SNOW.packed() : SNOW.groomed(), SNOW.packed()),
                new Room(HEADROOM, CORNER, LANDING, NOSE), new Limits(new Given.Stated<>(BANK),
                        new Given.Stated<>(CUTTING), new Given.Stated<>(LAND * wide(asked))));
    }

    /** How wide a run of class {@code asked} usually is, in centimetres. */
    public double wide(final SkiRun asked) {
        return switch (asked) {
            case SkiRun.Piste piste -> switch (piste.grade()) {
                case NOVICE -> 5_000;
                case EASY, INTERMEDIATE -> 4_000;
                case ADVANCED -> 3_500;
                case EXPERT -> 3_000;
            };
            case SkiRun.Track track -> 800;
            case SkiRun.Park park -> 2_500;
        };
    }

    /** How steeply a run of class {@code asked} falls along at least, in percent, so a skier keeps going on it. */
    public double least(final SkiRun asked) {
        return switch (asked) {
            case SkiRun.Piste piste -> switch (piste.grade()) {
                case NOVICE -> 4;
                case EASY -> 5;
                case INTERMEDIATE -> 6;
                case ADVANCED -> 8;
                case EXPERT -> 10;
            };
            case SkiRun.Track track -> 3;
            case SkiRun.Park park -> 5;
        };
    }

    /** How steeply it may fall along at most, in percent. */
    private double steepest(final SkiRun asked) {
        return switch (asked) {
            case SkiRun.Piste piste -> switch (piste.grade()) {
                case NOVICE -> 12;
                case EASY -> 20;
                case INTERMEDIATE -> 35;
                case ADVANCED -> 55;
                case EXPERT -> 80;
            };
            case SkiRun.Track track -> 10;
            case SkiRun.Park park -> 30;
        };
    }

    /** How much of a skier's weight an edge set in its snow holds sideways in a turn: more the better the skier. */
    private double grip(final SkiRun asked) {
        return switch (asked) {
            case SkiRun.Piste piste -> switch (piste.grade()) {
                case NOVICE, EASY -> 0.30;
                case INTERMEDIATE -> 0.35;
                case ADVANCED -> 0.40;
                case EXPERT -> 0.45;
            };
            case SkiRun.Track track -> 0.25;
            case SkiRun.Park park -> 0.30;
        };
    }

    /** How far it may be turned into a bend, in percent. */
    private double banking(final SkiRun asked) {
        return asked instanceof SkiRun.Track ? 6 : 8;
    }
}
