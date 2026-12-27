package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.spec.BedSize;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.bodyshop.spec.RolledSize;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A cargo bed's deck, made: its strips and sills, the crossmembers on those, the rails round them, the gussets under
 * them and the sheets of its floor. A crossmember's top is cut back at its ends to go in under the side rails'
 * flanges; the rails across its ends are cut out over the sills, which run through to the deck's ends.
 *
 * @param bed its figures
 */
record BedDeck(CargoBed bed) {

    static final String SILL = "bed sill";
    static final String STRIP = "bed sill strip";
    static final String SIDE = "bed side rail";
    static final String FRONT = "bed front rail";
    static final String REAR = "bed rear rail";
    static final String CROSS = "bed crossmember ";
    static final String SHEET = "bed floor sheet ";
    static final String GUSSET = "bed gusset ";
    /** How far one part is from the next that it is fitted into. */
    private static final double GAP = 0.02;
    /** How far the rails across its ends are cut out beside a sill. */
    private static final double BESIDE = 0.5;
    /** How far a gusset reaches out under its crossmember, and down its sill. */
    private static final double OUT = 12;
    private static final double DOWN = 10;
    private static final int SHEETS = 3;

    List<Piece> pieces() {
        final double strip = bed.sillsUp();
        final double back = -size().length();
        final List<Piece> all = new ArrayList<>(List.of(
                new Piece(STRIP, new BedParts.SillStrip(), true, Material.RUBBER, new Blocks().box(size().sills()
                        - bed.sill().wide(), size().sills(), 0, strip, back, 0)),
                new Piece(SILL, new BedParts.BedSill(), true, Material.STEEL, channel(bed.sill(), size().sills(),
                        strip, web(new BedParts.BedSill()))),
                new Piece(SIDE, new BedParts.BedSideRail(), true, Material.STEEL, channel(bed.edge(), size().half(),
                        bed.edgeUp(), web(new BedParts.BedSideRail()))),
                new Piece(FRONT, new BedParts.BedEndRail(), false, Material.STEEL, end(0, -1)),
                new Piece(REAR, new BedParts.BedEndRail(), false, Material.STEEL, end(back, 1))));
        size().crossmembers().forEach(k -> all.add(new Piece(CROSS + k, new BedParts.BedCrossmember(), false,
                Material.STEEL, cross(size().along(k)))));
        size().gusseted().forEach(k -> all.add(new Piece(GUSSET + k, new BedParts.BedGusset(), true, Material.STEEL,
                gusset(size().along(k)))));
        final int bays = size().bays() / SHEETS;
        for (int k = 0; k < SHEETS; k++) {
            all.add(new Piece(SHEET + (k + 1), new BedParts.FloorSheet(), false, Material.STEEL, new Blocks().box(
                    -size().half(), size().half(), bed.deckUp(), bed.floorUp(), size().along((k + 1) * bays),
                    size().along(k * bays))));
        }
        return all;
    }

    List<Joint> joints() {
        final double sill = size().sills() - web(new BedParts.BedSill());
        final double middle = -size().length() / 2;
        final List<Joint> all = new ArrayList<>();
        size().crossmembers().forEach(k -> {
            final double along = size().along(k);
            all.add(new Joint(SILL, CROSS + k, new Vec3(sill, bed.crossUp(), along)));
            all.add(new Joint(SIDE, CROSS + k, new Vec3(inside(), bed.crossUp(), along)));
            all.add(new Joint(CROSS + k, SHEET + ((k - 1) / (size().bays() / SHEETS) + 1), new Vec3(0, bed.deckUp(),
                    along)));
        });
        size().gusseted().forEach(k -> {
            all.add(new Joint(SILL, GUSSET + k, new Vec3(size().sills(), bed.crossUp(), size().along(k))));
            all.add(new Joint(CROSS + k, GUSSET + k, new Vec3(size().sills() + 1, bed.crossUp(), size().along(k))));
        });
        all.add(new Joint(SILL, STRIP, new Vec3(sill, bed.sillsUp(), middle), Joining.SEATED));
        for (final String end : List.of(FRONT, REAR)) {
            final double along = end.equals(FRONT) ? 0 : -size().length();
            all.add(new Joint(SILL, end, new Vec3(sill, bed.crossUp(), along)));
            all.add(new Joint(SIDE, end, new Vec3(inside(), bed.crossUp(), along)));
        }
        return all;
    }

    /** What it is put together from: the crossmember in its middle. */
    String root() {
        return CROSS + size().bays() / 2;
    }

    /** How far out the insides of the side rails' webs are. */
    private double inside() {
        return size().half() - web(new BedParts.BedSideRail());
    }

    /** How far out their flanges' edges are. */
    private double lip() {
        return size().half() - bed.edge().wide();
    }

    /** One along the whole of it, its web's outer side {@code out} and its flanges in from that. */
    private Mesh channel(final RolledSize of, final double out, final double low, final double web) {
        final double back = -size().length();
        final double high = low + of.high();
        return new Blocks().joined(List.of(
                new Blocks().box(out - web, out, low, high, back, 0),
                new Blocks().box(out - of.wide(), out - web, low, low + of.flange(), back, 0),
                new Blocks().box(out - of.wide(), out - web, high - of.flange(), high, back, 0)));
    }

    /** The I-beam across at {@code along}. */
    private Mesh cross(final double along) {
        final RolledSize of = bed.cross();
        final double low = bed.crossUp();
        final double high = bed.deckUp();
        final double far = inside() - GAP;
        final double near = lip() - GAP;
        final double under = high - bed.edge().flange() - GAP;
        final double web = web(new BedParts.BedCrossmember()) / 2;
        final double wide = of.wide() / 2;
        final double foot = low + of.flange();
        return new Blocks().joined(List.of(
                new Blocks().box(-far, far, low, foot, along - wide, along + wide),
                new Blocks().box(-near, near, high - of.flange(), high, along - wide, along + wide),
                new Blocks().upright(List.of(new Spot(-far, foot), new Spot(far, foot), new Spot(far, under),
                        new Spot(near, under), new Spot(near, high - of.flange()), new Spot(-near, high - of.flange()),
                        new Spot(-near, under), new Spot(-far, under)), List.of(), along - web, along + web)));
    }

    /** The channel across an end, its web's outer side at {@code face} and its flanges {@code in} from that. */
    private Mesh end(final double face, final int in) {
        final RolledSize of = bed.edge();
        final double web = web(new BedParts.BedEndRail());
        final double low = bed.edgeUp();
        final double high = bed.deckUp();
        final double near = lip() - GAP;
        final double left = size().sills() - bed.sill().wide() - BESIDE;
        final double right = size().sills() + BESIDE;
        final double inner = face + in * web;
        final double edge = face + in * of.wide();
        final List<Mesh> all = new ArrayList<>(List.of(
                new Blocks().upright(endWeb(left, right), List.of(), Math.min(face, inner), Math.max(face, inner)),
                new Blocks().box(-near, near, high - of.flange(), high, Math.min(inner, edge),
                        Math.max(inner, edge))));
        for (final double[] piece : List.of(new double[] {-near, -right}, new double[] {-left, left},
                new double[] {right, near})) {
            all.add(new Blocks().box(piece[0], piece[1], low, low + of.flange(), Math.min(inner, edge),
                    Math.max(inner, edge)));
        }
        return new Blocks().joined(all);
    }

    /** Its web: narrower at its ends, where it goes in between the side rails' flanges, and let down over the sills. */
    private List<Spot> endWeb(final double left, final double right) {
        final double low = bed.edgeUp();
        final double high = bed.deckUp();
        final double over = bed.crossUp();
        final double far = inside() - GAP;
        final double near = lip() - GAP;
        final double within = bed.edge().flange() + GAP;
        final List<Spot> half = List.of(new Spot(left, low), new Spot(left, over), new Spot(right, over),
                new Spot(right, low), new Spot(near, low), new Spot(near, low + within), new Spot(far, low + within),
                new Spot(far, high - within), new Spot(near, high - within), new Spot(near, high));
        final List<Spot> all = new ArrayList<>(half);
        half.reversed().forEach(s -> all.add(new Spot(-s.u(), s.v())));
        return all;
    }

    private Mesh gusset(final double along) {
        final double out = size().sills();
        final double high = bed.crossUp();
        final double half = web(new BedParts.BedGusset()) / 2;
        return new Blocks().upright(List.of(new Spot(out, high), new Spot(out, high - DOWN), new Spot(out + OUT, high)),
                List.of(), along - half, along + half);
    }

    private BedSize size() {
        return bed.size();
    }

    private double web(final Leaf<?> of) {
        return bed.thick().of(of);
    }
}
