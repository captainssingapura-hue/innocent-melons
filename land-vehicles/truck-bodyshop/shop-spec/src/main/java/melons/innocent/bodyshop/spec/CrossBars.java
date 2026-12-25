package melons.innocent.bodyshop.spec;

import melons.innocent.bodyshop.existences.CabParts;

import java.util.ArrayList;
import java.util.List;

/**
 * The beams across over the floor, from their figures: each from the inner face of a post or a roof rail to the same
 * on the other side.
 *
 * @param lines    where they run
 * @param side     where what they run between is
 * @param sections how big they are
 */
record CrossBars(CrossLines lines, SideLines side, CellSections sections) {

    static final String COWL = "cowl beam";
    static final String HEADER = "windscreen header";
    static final String BEAM = "back beam";
    private static final Place AHEAD = new Place(0, 0, 1);
    private static final List<String> BOWS = List.of("back roof bow", "roof bow over the lock posts",
            "middle roof bow");

    /** What the bow {@code k} from the back is called. */
    static String bow(final int k) {
        return BOWS.get(k);
    }

    List<CellBar> all() {
        final List<CellBar> all = new ArrayList<>();
        final CrossLines.Bowed cowl = lines.cowl();
        final CrossLines.Bowed header = lines.header();
        all.add(across(COWL, new CabParts.CowlBeam(), sections.beam(), postIn(), List.of(
                new Place(cowl.half(), cowl.up(), cowl.side() + cowl.by())), cowl.up(), cowl.side()));
        all.add(across(HEADER, new CabParts.WindscreenHeader(), sections.header(), railIn(), List.of(
                new Place(header.half(), header.up(), header.side() + header.by())), header.up(), header.side()));
        for (int k = 0; k < lines.bows().size(); k++) {
            final CrossLines.Bowed arch = lines.arch();
            all.add(across(bow(k), new CabParts.RoofBow(), sections.bow(), railIn(), List.of(new Place(arch.half(),
                    arch.up() + arch.by(), lines.bows().get(k))), arch.up(), lines.bows().get(k)));
        }
        all.add(across(BEAM, new CabParts.BackBeam(), sections.floor(), postIn(), List.of(), lines.backBeam(),
                side.back()));
        return all;
    }

    /** How far out the inner faces of the posts are, under the belt. */
    double postIn() {
        return side.out() - sections.hinge().wide() / 2;
    }

    /** How far out the inner faces of the roof rails are. */
    double railIn() {
        return side.head().across() - sections.rail().wide() / 2;
    }

    /** One across, its ends {@code out} at {@code up} and {@code along}, through {@code bends} on the right. */
    private CellBar across(final String name, final com.example.fxsuite.taxonomy.Leaf<?> kind,
                           final BoxSection section, final double out, final List<Place> bends, final double up,
                           final double along) {
        final Place end = new Place(out, up, along);
        final List<Place> line = new ArrayList<>(List.of(end));
        line.addAll(bends);
        bends.reversed().forEach(b -> line.add(b.mirrored()));
        line.add(end.mirrored());
        final Place way = new Place(1, 0, 0);
        return new CellBar(name, kind, false, line, section, AHEAD, new Cut(end, way), new Cut(end.mirrored(), way));
    }
}
