package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Curved;
import melons.innocent.road.sections.Lies;
import melons.innocent.road.sections.PlainWorks;

import java.util.List;
import java.util.Optional;

/**
 * The top of a part of a road with two ends, as the road's own line has it.
 *
 * @param works  the road
 * @param places how far along that the part's own places are, one after another, in centimetres
 * @param begins where the part's own frame begins
 */
record Curving(PlainWorks works, List<Double> places, Spot begins) implements Curved.Along {

    Curving {
        places = List.copyOf(places);
    }

    @Override
    public Curved between(final int from, final int to) {
        final double about = (places.get(from) + places.get(to)) / 2;
        return (across, along) -> over(works.lies(across + begins.across(), along + begins.along(), about));
    }

    private Optional<Curved.Over> over(final Optional<Lies> lies) {
        return lies.map(one -> new Curved.Over(one.high() - begins.up(), new Spot(-one.byX(), 1, -one.byZ()).unit()));
    }
}
