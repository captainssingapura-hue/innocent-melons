package melons.innocent.road.standard.common;

import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.spec.Pavement;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Built;
import melons.innocent.road.standard.Falls;
import melons.innocent.road.standard.Motion;
import melons.innocent.road.standard.Room;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The common standard: how roads are nearly everywhere, for a road nobody in particular governs, and for whoever is
 * within {@link #ANYONE} and has no standard of their own. Its numbers are our estimates, of the size roads commonly
 * are: no country's standard, and none to be taken for one.
 */
public record CommonStandard() implements Standard<CommonRoad> {

    /** Nobody in particular, keeping left; a real authority with no standard of its own may be within it. */
    public static final Authority ANYONE = new Authority("anyone", Optional.empty(), Side.LEFT);

    private static final double CAMBER = 2.5;
    private static final double FOOTWAY = 2;
    private static final double DRAINED = 0.5;
    private static final Pavements PAVEMENTS = new Pavements();

    @Override
    public String name() {
        return "the common standard";
    }

    @Override
    public Authority authority() {
        return ANYONE;
    }

    @Override
    public Year from() {
        return Year.of(1990);
    }

    @Override
    public Class<CommonRoad> knows() {
        return CommonRoad.class;
    }

    @Override
    public List<CommonRoad> every() {
        return Stream.<Stream<? extends CommonRoad>>of(
                Arrays.stream(CommonRoad.Expressway.Speed.values()).map(CommonRoad.Expressway::new),
                Arrays.stream(CommonRoad.Standing.values()).flatMap(standing -> Arrays.stream(
                        CommonRoad.Highway.Speed.values()).map(at -> new CommonRoad.Highway(standing, at))),
                Arrays.stream(CommonRoad.Role.values()).flatMap(role -> Arrays.stream(
                        CommonRoad.Street.Speed.values()).map(at -> new CommonRoad.Street(role, at))),
                Arrays.stream(CommonRoad.Slip.Speed.values()).map(CommonRoad.Slip::new),
                Arrays.stream(CommonRoad.Lane.Speed.values()).map(CommonRoad.Lane::new),
                Stream.of(new CommonRoad.Path())).<CommonRoad>flatMap(classes -> classes).toList();
    }

    @Override
    public Rules rules(final CommonRoad asked) {
        final Motion motion = new Motion(asked.speed(), grip(asked.speed()));
        return switch (asked) {
            case CommonRoad.Expressway road -> new Rules(motion, falls(9 - road.speed() / 20, 6),
                    built(PAVEMENTS.heavy()), new Room(530, 1_500, 1_000, 150), limits(600, 800, 12_000));
            case CommonRoad.Highway road -> highway(road, motion);
            case CommonRoad.Street road -> street(road, motion);
            case CommonRoad.Slip road -> new Rules(motion, falls(10 - road.speed() / 20, 8),
                    built(PAVEMENTS.middling()), new Room(530, 1_500, 1_000, 150), limits(600, 800, 6_000));
            case CommonRoad.Lane road -> new Rules(motion, falls(14 - road.speed() / 10, 5), built(PAVEMENTS.light()),
                    new Room(450, 600, 300, 50), limits(300, 300, 3_000));
            case CommonRoad.Path path -> new Rules(motion, falls(12, CAMBER), built(PAVEMENTS.walked()),
                    new Room(250, 200, 100, 50), limits(200, 200, 1_500));
        };
    }

    private Rules highway(final CommonRoad.Highway road, final Motion motion) {
        final double steepest = 9 - road.speed() / 20;
        return switch (road.standing()) {
            case NATIONAL -> new Rules(motion, falls(steepest, 6), built(PAVEMENTS.heavy()),
                    new Room(530, 1_500, 1_000, 150), limits(600, 800, 8_000));
            case PROVINCIAL -> new Rules(motion, falls(steepest, 6), built(PAVEMENTS.middling()),
                    new Room(530, 1_500, 1_000, 150), limits(600, 800, 6_000));
            case COUNTY -> new Rules(motion, falls(steepest + 1, 6), built(PAVEMENTS.middling()),
                    new Room(530, 1_200, 500, 100), limits(600, 800, 5_000));
            case LOCAL -> new Rules(motion, falls(steepest + 2, 6), built(PAVEMENTS.light()),
                    new Room(500, 1_000, 500, 100), limits(400, 500, 4_000));
        };
    }

    private Rules street(final CommonRoad.Street road, final Motion motion) {
        final double steepest = 12 - road.speed() / 10;
        return switch (road.role()) {
            case ARTERIAL -> new Rules(motion, falls(steepest, 4), built(PAVEMENTS.heavy()),
                    new Room(530, 1_200, 500, 100), limits(300, 600, 5_000));
            case COLLECTOR -> new Rules(motion, falls(steepest + 1, 4), built(PAVEMENTS.middling()),
                    new Room(530, 1_000, 500, 100), limits(300, 400, 3_500));
            case ACCESS -> new Rules(motion, falls(steepest + 2, 4), built(PAVEMENTS.light()),
                    new Room(500, 600, 300, 50), limits(200, 300, 2_500));
        };
    }

    /** How much grip is leaned on at {@code speed}, in km/h: less the faster it is. */
    private double grip(final double speed) {
        return switch ((int) speed) {
            case 20 -> 0.35;
            case 30 -> 0.28;
            case 40 -> 0.23;
            case 50 -> 0.19;
            case 60 -> 0.17;
            case 80 -> 0.14;
            case 100 -> 0.12;
            case 120 -> 0.09;
            default -> throw new IllegalArgumentException("no road is designed here for " + speed + " km/h");
        };
    }

    private Falls falls(final double steepest, final double banking) {
        return new Falls(steepest, CAMBER, FOOTWAY, banking, DRAINED);
    }

    private Built built(final Pavement driven) {
        return new Built(driven, PAVEMENTS.walked());
    }

    private Limits limits(final double bank, final double cutting, final double land) {
        return new Limits(new Given.Stated<>(bank), new Given.Stated<>(cutting), new Given.Stated<>(land));
    }
}
