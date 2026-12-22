package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.BothWays;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.dressing.Kerb;
import melons.innocent.road.sections.dressing.Mark;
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
 * What the ridge's road is built to: a standard of its own, traffic keeping right, for 60 km/h along
 * the mountain and nowhere steeper than 5 % there, nor round a tower, at 40; but as steep as 8 % where it winds up the
 * mountain's side, at 40 as well, and 30 round a hairpin. What it does not say itself is as the common standard
 * has it for a provincial highway. The numbers are proposals for this one road, and no country's.
 */
public record RidgeStandard() implements Standard<RidgeRoad> {

    /** Whose the ridge's road is. */
    public static final Authority RIDGE = new Authority("the Ao-Tai ridge", Optional.of(CommonStandard.ANYONE),
            Side.RIGHT);
    private static final double STEEPEST = 5;
    private static final double CLIMBS = 8;
    private static final double CAMBER = 2.5;
    private static final double FOOTWAY = 2;
    private static final double BANKING = 6;
    private static final double DRAINED = 0.5;
    /** What lies across either carriageway, from its left edge: a shoulder, its lane, and a wider shoulder. */
    private static final double INNER = 75;
    private static final double LANE = 375;
    private static final double OUTER = 225;
    private static final double APART = 90;
    private static final double PAINTED = 15;
    /** How wide a lane of a road to a lake is, and the shoulder beside it. */
    private static final double SIDE_LANE = 325;
    private static final double SIDE_SHOULDER = 75;
    /** A kerb: how wide, and how high over the pavement's edge, in centimetres. */
    private static final double KERB_WIDE = 15;
    private static final double KERB_HIGH = 10;

    /** What lies across either carriageway of a road of either class: one lane, its wide shoulder on the right. */
    public Lanes lanes() {
        return new Lanes(INNER, List.of(LANE), OUTER);
    }

    /**
     * What lies across the road where both carriageways are one, from the westbound's edge: each has its lane and its
     * wide shoulder as ever, and between them, for nobody to drive on, is as much as they have there apart: both their
     * narrow shoulders, and what their barriers take up that end where the two come together. The lines beside that
     * are painted on either side of where it begins, and lie where the carriageways' own do.
     */
    public Lanes bothWays() {
        return new Lanes(OUTER, List.of(LANE - PAINTED / 2, 2 * INNER + APART + PAINTED, LANE - PAINTED / 2), OUTER);
    }

    /** How that is shared: what goes west on its left, and what goes east on its right, each as on its own road. */
    public BothWays shared() {
        return new BothWays(lanes(), APART, lanes());
    }

    /** How far apart the two carriageways are where they come together, for a kerb and a barrier to either. */
    public double apart() {
        return APART;
    }

    /** What it has there besides its pavement: what it has anywhere, and a yellow line on either side of its middle. */
    public Dressing bothWaysDressed() {
        final Dressing usual = dressing();
        return usual.with(usual.marks().between(new Mark(PAINTED, Mark.Paint.YELLOW)));
    }

    /**
     * What lies across a road to a lake, smaller than the ridge's for both ways: a lane either way, a narrow shoulder
     * outside each, and between them nothing but the line painted on them.
     */
    public Lanes sideRoad() {
        return new Lanes(SIDE_SHOULDER, List.of(SIDE_LANE, SIDE_LANE), SIDE_SHOULDER);
    }

    /** How that is shared: a lane either way with its shoulder on the right, nothing between the two. */
    public BothWays sideShared() {
        final Lanes way = new Lanes(0, List.of(SIDE_LANE), SIDE_SHOULDER);
        return new BothWays(way, 0, way);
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
                CommonRoad.Highway.Speed.KMH_60)).with(new Motion(asked.speed(), asked.grip())).with(new Falls(steepest(
                        asked), CAMBER, FOOTWAY, BANKING, DRAINED));
    }

    private double steepest(final RidgeRoad asked) {
        return switch (asked) {
            case ALONG, WINDING -> STEEPEST;
            case CLIMBING, HAIRPIN, SLIP -> CLIMBS;
        };
    }
}
