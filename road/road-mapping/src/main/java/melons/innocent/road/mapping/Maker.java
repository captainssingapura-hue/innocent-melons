package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Side;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Makes a specification of a place's roads from an OpenStreetMap extract of them, Overpass XML with each place's
 * geometry.
 *
 * <p>Roads are made as where traffic keeps left. Where it keeps right, the map is looked at in a mirror, the roads made
 * of what is seen there, and they are mirrored back: there is but one way of making them, and it holds for both.
 *
 * @param middle   where the map's middle is
 * @param telling  what the place's map means by what it says
 * @param governed whose roads they are
 * @param streets  which of the streets it tells of are made
 */
public record Maker(Middle middle, Telling telling, Governed governed, Flanking streets)
        implements StatelessFunctionalObject {

    /** Of a map that tells of no streets. */
    public Maker(final Middle middle, final Telling telling, final Governed governed) {
        this(middle, telling, governed, new Flanking(1));
    }

    /** The roads in {@code extracts}; and to {@code unsaid}, each crossing the map does not say which is over. */
    public MappedRoads made(final List<File> extracts, final List<String> unsaid) throws Exception {
        final boolean mirrored = governed.by().keeps() == Side.RIGHT;
        final List<Chain> chains = new Chains().of(streets.kept(new Extract(middle, telling, mirrored)
                .ways(extracts)));
        final Weaving weaving = new Weaving(chains);
        final List<Mapped> roads = chains.stream().map(chain -> new Asking(weaving.lines().get(chain.name()))
                .asked(weaving.start(chain), chain.round() ? new End.Round() : weaving.finish(chain))).toList();
        final MappedRoads made = new MappedRoads(mirrored ? keepingLeft() : governed, roads, weaving.forks(),
                new Crossings().of(chains, weaving.lines(), unsaid), List.of(), names(chains, roads));
        return mirrored ? made.mirrored() : made;
    }

    /** What the streets are called along them, as they came to be made. */
    private SectionValues<String> names(final List<Chain> chains, final List<Mapped> roads) {
        final List<SectionValues.Said<String>> names = new ArrayList<>();
        for (int k = 0; k < chains.size(); k++) {
            final double length = roads.get(k).road().length().orElseThrow();
            final String road = roads.get(k).road().name();
            if (chains.get(k).street()) {
                chains.get(k).names().stream().filter(one -> one.to() > one.from()).forEach(one -> names.add(
                        new SectionValues.Said<>(new RoadSection(road, one.from() * length, Math.min(1, one.to())
                                * length), one.name())));
            }
        }
        return new SectionValues<>(names);
    }

    private Governed keepingLeft() {
        return new Mirrored(new Network(governed, List.of(), List.of(), List.of(), List.of(), List.of())).network()
                .governed();
    }
}
