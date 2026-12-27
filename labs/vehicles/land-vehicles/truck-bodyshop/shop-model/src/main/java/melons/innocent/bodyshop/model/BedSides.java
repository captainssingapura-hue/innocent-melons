package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.BedPanels;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.Cut;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * The panels round a cargo bed, made: every post the same and every slat but for its length, each post standing in a
 * pocket and the slats welded along the inside of the posts.
 *
 * @param bed the bed's figures
 * @param is  the panels'
 */
record BedSides(CargoBed bed, BedPanels is) {

    private static final double GAP = 0.02;
    /** How far a post stands off the rail behind it. */
    private static final double OFF = 0.2;

    /**
     * A panel.
     *
     * @param name    what it is called
     * @param pockets those it stands in
     * @param from    where it begins along its edge
     * @param to      and where it ends
     */
    private record Panel(String name, List<BedAround.Pocket> pockets, double from, double to) {

        String post(final int k) {
            return name + " post " + (k + 1);
        }

        String slat(final int k) {
            return name + " slat " + (k + 1);
        }
    }

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>();
        for (final Panel p : panels()) {
            for (int k = 0; k < p.pockets().size(); k++) {
                all.add(new Piece(p.post(k), new BedParts.PanelPost(), true, Material.STEEL, post(p.pockets()
                        .get(k))));
            }
            for (int k = 0; k < is.slats(); k++) {
                all.add(new Piece(p.slat(k), new BedParts.PanelSlat(), true, Material.STEEL, slat(p, k)));
            }
        }
        return all;
    }

    List<Joint> joints() {
        final double foot = new BedAround(bed).foot();
        final List<Joint> all = new ArrayList<>();
        for (final Panel p : panels()) {
            for (int k = 0; k < p.pockets().size(); k++) {
                final BedAround.Pocket in = p.pockets().get(k);
                all.add(new Joint(in.name(), p.post(k), in.edge().at(OFF + is.post().wide() / 2, foot, in.along()),
                        Joining.SEATED));
                for (int s = 0; s < is.slats(); s++) {
                    all.add(new Joint(p.post(k), p.slat(s), in.edge().at(OFF, up(s) + is.slat() / 2, in.along())));
                }
            }
        }
        return all;
    }

    /** Three along the right side, and the right one behind. */
    private List<Panel> panels() {
        final BedAround around = new BedAround(bed);
        final List<BedAround.Pocket> sides = around.sides();
        final int each = is.bays() / 2;
        final List<Panel> all = new ArrayList<>();
        for (int k = 0; k < sides.size() / each; k++) {
            all.add(new Panel("side panel " + (k + 1), sides.subList(k * each, (k + 1) * each),
                    bed.size().along((k + 1) * is.bays()) + is.spare(), bed.size().along(k * is.bays()) - is.spare()));
        }
        all.add(new Panel("tail panel", around.tails(), is.spare(), bed.size().half() + OFF - is.lip()
                - is.spare()));
        return all;
    }

    /** A post, from its pocket's foot up. */
    private Mesh post(final BedAround.Pocket in) {
        final double out = OFF + is.post().wide() / 2;
        final Place from = place(in, out, new BedAround(bed).foot() + GAP);
        final Place to = place(in, out, bed.floorUp() + is.high());
        final Place up = new Place(0, 1, 0);
        return new HollowBar(new CellBar(in.name(), new BedParts.PanelPost(), true, List.of(from, to), is.post(),
                in.edge().tail() ? new Place(0, 0, -1) : new Place(1, 0, 0), new Cut(from, up), new Cut(to, up)),
                bed.thick().of(new BedParts.PanelPost())).mesh();
    }

    /** A slat: its flat inside, and its two edges out from that to the posts. */
    private Mesh slat(final Panel of, final int k) {
        final double thick = bed.thick().of(new BedParts.PanelSlat());
        final BedEdge edge = of.pockets().getFirst().edge();
        final double in = OFF - is.lip();
        final double low = up(k);
        final double high = low + is.slat();
        return new Blocks().joined(List.of(
                edge.box(in, in + thick, low, high, of.from(), of.to()),
                edge.box(in + thick, OFF, low, low + thick, of.from(), of.to()),
                edge.box(in + thick, OFF, high - thick, high, of.from(), of.to())));
    }

    private double up(final int slat) {
        return bed.floorUp() + is.first() + slat * is.apart();
    }

    private Place place(final BedAround.Pocket in, final double out, final double up) {
        final var at = in.edge().at(out, up, in.along());
        return new Place(at.x(), at.y(), at.z());
    }
}
