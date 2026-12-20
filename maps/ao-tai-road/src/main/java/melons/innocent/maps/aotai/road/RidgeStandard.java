package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.spec.Authority;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.Falls;
import melons.innocent.road.standard.Motion;
import melons.innocent.road.standard.Rules;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/**
 * What the ridge's road is built to: a standard of its own, traffic keeping right, nowhere steeper than 5 %, for 60
 * km/h along the mountain and 40 where it winds round a tower. What it does not say itself is as the common standard
 * has it for a provincial highway. The numbers are proposals for this one road, and no country's.
 */
public record RidgeStandard() implements Standard<RidgeRoad> {

    /** Whose the ridge's road is. */
    public static final Authority RIDGE = new Authority("the Ao-Tai ridge", Optional.of(CommonStandard.ANYONE),
            Side.RIGHT);
    private static final double STEEPEST = 5;
    private static final double CAMBER = 2.5;
    private static final double FOOTWAY = 2;
    private static final double BANKING = 6;
    private static final double DRAINED = 0.5;
    /** What lies across either carriageway, from its left edge: a shoulder, its lane, and a wider shoulder. */
    private static final double INNER = 75;
    private static final double LANE = 375;
    private static final double OUTER = 225;
    /** A kerb: how wide, and how high over the pavement's edge, in centimetres. */
    private static final double KERB_WIDE = 15;
    private static final double KERB_HIGH = 10;

    /** What lies across either carriageway of a road of either class: one lane, its wide shoulder on the right. */
    public Lanes lanes() {
        return new Lanes(INNER, List.of(LANE), OUTER);
    }

    /** What a road of either class has besides its pavement: what the common standard has along any, and a kerb. */
    public Dressing dressing() {
        return new CommonDressing().dressing().with(new Kerb(KERB_WIDE, KERB_HIGH));
    }

    @Override
    public String name() {
        return "the Ao-Tai ridge's standard";
    }

    @Override
    public Authority authority() {
        return RIDGE;
    }

    @Override
    public Year from() {
        return Year.of(2026);
    }

    @Override
    public Class<RidgeRoad> knows() {
        return RidgeRoad.class;
    }

    @Override
    public List<RidgeRoad> every() {
        return List.of(RidgeRoad.values());
    }

    @Override
    public Rules rules(final RidgeRoad asked) {
        return new CommonStandard().rules(new CommonRoad.Highway(CommonRoad.Standing.PROVINCIAL,
                CommonRoad.Highway.Speed.KMH_60)).with(new Motion(asked.speed(), asked.grip())).with(new Falls(STEEPEST,
                        CAMBER, FOOTWAY, BANKING, DRAINED));
    }
}
