package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Mirrored;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Side;

import java.io.File;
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
 */
public record Maker(Middle middle, Telling telling, Governed governed) implements StatelessFunctionalObject {

    /** The roads in {@code extract}; and to {@code unsaid}, each crossing the map does not say which is over. */
    public MappedRoads made(final File extract, final List<String> unsaid) throws Exception {
        final boolean mirrored = governed.by().keeps() == Side.RIGHT;
        final List<Chain> chains = new Chains().of(new Extract(middle, telling, mirrored).ways(extract));
        final Weaving weaving = new Weaving(chains);
        final List<Mapped> roads = chains.stream().map(chain -> new Asking(weaving.lines().get(chain.name()))
                .asked(weaving.start(chain), chain.round() ? new End.Round() : weaving.finish(chain))).toList();
        final MappedRoads made = new MappedRoads(mirrored ? keepingLeft() : governed, roads, weaving.forks(),
                new Crossings().of(chains, weaving.lines(), unsaid));
        return mirrored ? made.mirrored() : made;
    }

    private Governed keepingLeft() {
        return new Mirrored(new Network(governed, List.of(), List.of(), List.of(), List.of(), List.of())).network()
                .governed();
    }
}
