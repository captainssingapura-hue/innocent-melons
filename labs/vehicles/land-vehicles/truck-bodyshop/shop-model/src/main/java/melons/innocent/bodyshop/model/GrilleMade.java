package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BonnetParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.GrilleLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A bonnet's grille, shut: a frame over its nose, hollow behind, within the nose's own outline; hollow slats
 * across its face, each sloping out to an edge and flat back under that; and the net, within the frame's opening.
 *
 * @param bonnet the bonnet's figures
 */
record GrilleMade(Bonnet bonnet) {

    static final String GRILLE = "grille";
    static final String SCREEN = "grille screen";
    private static final double OFF = 0.05;
    private static final double UNDER = 0.8;
    /** The most a slat's wall is thick, for it to be hollow. */
    private static final double HOLLOW = 0.8;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);

    List<Piece> pieces() {
        return List.of(new Piece(GRILLE, Group.TRIM, new BonnetParts.Grille(), false, Material.PLASTIC, grille()),
                new Piece(SCREEN, Group.TRIM, new BonnetParts.GrilleScreen(), false, Material.ALUMINIUM, screen()));
    }

    List<Joint> joints() {
        final Vec3 low = nose().up(is().in() + is().frame() / 2, nose().thick() / 2);
        return List.of(new Joint(BonnetMade.NOSE, GRILLE, low, Joining.BOLTED),
                new Joint(GRILLE, SCREEN, low.plus(nose().up().times(is().frame() / 2)), Joining.BOLTED));
    }

    private Mesh grille() {
        final double thick = thick();
        final Traced round = outline(0);
        final Traced in = outline(is().frame());
        final double back = nose().thick() / 2 + OFF;
        final double face = back + is().deep();
        final List<Mesh> all = new ArrayList<>(List.of(
                plate(round, List.of(in), face - thick, face),
                plate(round, List.of(outline(thick)), back, face - thick),
                plate(outline(is().frame() - thick), List.of(in), back, face - thick)));
        is().tips().forEach(tip -> all.add(slat(tip, face + OFF)));
        return new Blocks().joined(all);
    }

    /** A slat, its foremost edge {@code tip} high, on the frame's face. */
    private Mesh slat(final double tip, final double face) {
        final BonnetNose nose = nose();
        final double low = (tip - nose.up(0, face + is().reach()).y()) / nose.up().y();
        final double half = is().half() - is().in();
        final Traced side = new Traced(List.of(0.0, is().reach(), 0.0), List.of(low + UNDER, low, low + is().drop()));
        return new Plate(drawn(side), List.of(drawn(side.grown(-Math.min(thick(), HOLLOW)))), nose.up(0, face),
                nose.ahead(), nose.up(), 2 * half).mesh();
    }

    /** The net, just off the nose, as far as the frame's own opening. */
    private Mesh screen() {
        final double deep = nose().thick() / 2 + 2 * OFF + bonnet.thick().of(new BonnetParts.GrilleScreen()) / 2;
        final Traced within = outline(is().frame() + OFF);
        return new Wires(drawn(within), s -> nose().up(s.v(), deep).plus(ACROSS.times(s.u())), is().mesh(),
                bonnet.thick().of(new BonnetParts.GrilleScreen())).mesh(nose().ahead());
    }

    /** Its outline, across and up the nose, or one so far {@code within} that. */
    private Traced outline(final double within) {
        final double half = is().half() - within;
        final double low = is().in() + within;
        final List<Spot> rib = nose().edge();
        final List<Double> across = new ArrayList<>(List.of(-half, half, half));
        final List<Double> up = new ArrayList<>(List.of(low, low, high(rib, half) - low));
        rib.stream().filter(s -> Math.abs(s.u()) < half).forEach(s -> {
            across.add(s.u());
            up.add(s.v() - low);
        });
        across.add(-half);
        up.add(high(rib, half) - low);
        return new Traced(across, up);
    }

    /** How high the nose is so far out, on the right. */
    private double high(final List<Spot> rib, final double half) {
        int k = 0;
        while (rib.get(k + 1).u() > half) {
            k++;
        }
        final Spot a = rib.get(k);
        final Spot b = rib.get(k + 1);
        return a.v() + (b.v() - a.v()) * (half - a.u()) / (b.u() - a.u());
    }

    private Mesh plate(final Traced round, final List<Traced> holes, final double back, final double front) {
        final double middle = (back + front) / 2;
        return new Plate(drawn(round), holes.stream().map(this::drawn).toList(), nose().up(0, middle), ACROSS,
                nose().up(), front - back).mesh();
    }

    private List<Spot> drawn(final Traced from) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < from.on().size(); k++) {
            all.add(new Spot(from.on().get(k), from.up().get(k)));
        }
        return all;
    }

    private double thick() {
        return bonnet.thick().of(new BonnetParts.Grille());
    }

    private GrilleLines is() {
        return bonnet.grille();
    }

    private BonnetNose nose() {
        return new BonnetNose(bonnet);
    }
}
