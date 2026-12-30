package melons.innocent.grounds.roads;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Earthworks;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Formations;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.Structures;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.Underworks;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.CarrierType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A groundwork of any kind with the parts of a road that it supports on it, from what is specified of either and
 * nothing else.
 *
 * @param work  the groundwork
 * @param roads the road that each part it supports is of, in the same order
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record LaidRoad(Supporting work, List<Of> roads, double datum) implements Laying {

    /**
     * A section, what it has besides its pavement, and what that is of.
     *
     * @param section  the section: any but a junction, which goes along nothing
     * @param dressing that, as it is said of it, of its road or of its class
     * @param surfaced what it is surfaced with
     */
    public record Of(Section section, Dressing dressing, Surfacing surfaced) {

        /** One surfaced as any road is of which nobody says. */
        public Of(final Section section, final Dressing dressing) {
            this(section, dressing, new Surfacing());
        }

        public Of {
            if (section instanceof JunctionSection) {
                throw new IllegalArgumentException(section.name() + " is a junction, and no road");
            }
        }
    }

    public LaidRoad {
        roads = List.copyOf(roads);
        if (roads.size() != work.supports().size()) {
            throw new IllegalArgumentException(work.name() + " supports parts of " + work.supports().size()
                    + " sections, and not of " + roads.size());
        }
    }

    /** The underside of each part it supports, over the sea. */
    public List<Strip> undersides() {
        return undersides(new Fineness());
    }

    /** The same, told so finely. */
    public List<Strip> undersides(final Fineness finely) {
        return laid(finely).undersides(Strip.class);
    }

    /** What carries the road there. */
    private CarrierType on() {
        return switch (work) {
            case Earthwork earthwork -> CarrierType.EARTH;
            case Formation formation -> throw new IllegalArgumentException(formation.name() + " is under no road");
            case Bridge bridge -> CarrierType.DECK;
            case BoxTunnel box -> CarrierType.TUNNEL;
            case RoundTunnel round -> CarrierType.TUNNEL;
            case SpiralTower tower -> CarrierType.DECK;
        };
    }

    private Underworks under(final RoadPart road) {
        final List<Attribute> undersides = List.of(road.underside());
        return switch (work) {
            case Earthwork earthwork -> new Earthworks(undersides);
            case Formation formation -> new Formations(undersides);
            case Bridge bridge -> new Structures("bridge", undersides);
            case BoxTunnel box -> new Structures("box tunnel", undersides);
            case RoundTunnel round -> new Structures("round tunnel", undersides);
            case SpiralTower tower -> new Structures("spiral tower", undersides);
        };
    }

    private List<Existence> parts(final RoadPart road, final Fineness finely) {
        final List<Existence> parts = new ArrayList<>();
        for (int k = 0; k < roads.size(); k++) {
            final Part part = work.supports().get(k);
            if (!part.of().equals(roads.get(k).section().name())) {
                throw new IllegalArgumentException(work.name() + " supports " + part.name() + ", and not any of "
                        + roads.get(k).section().name());
            }
            final Of of = roads.get(k);
            parts.add(road.existence(part.name(), Map.of(road.stated(), of.section(), road.reach(), new Reach(part
                    .from(), part.to()), road.fineness(), finely, road.dressing(), of.dressing(), road.surfacing(), of
                    .surfaced(), road.carried(), new Carried(on()))));
        }
        return parts;
    }

    private LaidOn laid(final Fineness finely) {
        final RoadPart road = new RoadPart();
        return new LaidOn(road, parts(road, finely), datum);
    }

    @Override
    public Stretch on(final Relief natural) {
        return on(natural, new Fineness());
    }

    /**
     * The same, the road on it told so finely; and so all that follows the road, its bed and its sides and what ground
     * it takes.
     */
    public Stretch on(final Relief natural, final Fineness finely) {
        return laid(finely).on(work, under(new RoadPart()), natural);
    }

    /** So much lower as it may be off: where it is told so, it may be higher than the road's own underside. */
    @Override
    public List<Dug> dug(final Relief natural, final double off) {
        return laid(new Fineness(off)).dug(work, under(new RoadPart()), natural).from(new Spot(0, off, 0)).lengths();
    }
}
