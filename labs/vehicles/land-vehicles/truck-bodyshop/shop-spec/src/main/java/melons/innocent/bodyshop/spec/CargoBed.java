package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.frame.truck.spec.TruckFrame;

import java.util.Optional;

/**
 * A truck's open cargo bed said as figures: a flat deck of steel on two sills on the truck's rails, a headboard before
 * it, and, if it has them, panels round it that lift out. In centimetres: across from its middle, up from the tops of
 * the truck's rails, along from the deck's front. Its sections and how far apart they are, are as two makers' sheets
 * have them; the headboard's posts, the panels, the gussets and the feet are chosen.
 *
 * @param size   how big its deck is, and where its crossmembers are
 * @param sill   its sills' section
 * @param cross  its crossmembers'
 * @param edge   that of the rails round it
 * @param edging what is round the outside of those
 * @param head   its headboard
 * @param panels its panels, or none
 * @param holds  what the truck's frame holds it by
 * @param thick  how thick each kind is; of what is rolled, its web
 */
public record CargoBed(BedSize size, RolledSize sill, RolledSize cross, RolledSize edge, BedEdging edging,
                       BedHead head, Optional<BedPanels> panels, BedHolds holds, Thicknesses thick) {

    /** That for a rigid truck on {@code frame}, without its panels. */
    public CargoBed(final TruckFrame frame) {
        this(new BedPlace(frame).size(), new RolledSize(17.78, 5.31, 0.93), new RolledSize(10.16, 6.76, 0.74),
                new RolledSize(15.24, 4.88, 0.87), new BedEdging(), new BedHead(), Optional.empty(),
                new BedPlace(frame).holds(), new Thicknesses(0.48).with(new BedParts.BedSill(), 0.53)
                        .with(new BedParts.SillStrip(), 1.2).with(new BedParts.BedCrossmember(), 0.49)
                        .with(new BedParts.BedSideRail(), 0.51).with(new BedParts.BedEndRail(), 0.51)
                        .with(new BedParts.BedGusset(), 0.6).with(new BedParts.BedFoot(), 0.8)
                        .with(new BedParts.RubRail(), 0.95).with(new BedParts.HeadboardPost(), 0.6)
                        .with(new BedParts.HeadboardSheet(), 0.32).with(new BedParts.HeadboardTop(), 0.3)
                        .with(new BedParts.PanelPost(), 0.3).with(new BedParts.PanelSlat(), 0.19));
    }

    /** The same with panels round it. */
    public CargoBed panelled() {
        return new CargoBed(size, sill, cross, edge, edging, head, Optional.of(new BedPanels()), holds, thick);
    }

    /** The same, {@code part} {@code centimetres} thick. */
    public CargoBed thickened(final Leaf<?> part, final double centimetres) {
        return new CargoBed(size, sill, cross, edge, edging, head, panels, holds, thick.with(part, centimetres));
    }

    /** How high its sills' undersides are, on their strips. */
    public double sillsUp() {
        return thick.of(new BedParts.SillStrip());
    }

    /** How high their tops are, that its crossmembers lie on. */
    public double crossUp() {
        return sillsUp() + sill.high();
    }

    /** How high its crossmembers' tops are and those of the rails round it, that its floor lies on. */
    public double deckUp() {
        return crossUp() + cross.high();
    }

    /** How high the undersides of the rails round it are. */
    public double edgeUp() {
        return deckUp() - edge.high();
    }

    /** How high its floor is. */
    public double floorUp() {
        return deckUp() + thick.of(new BedParts.FloorSheet());
    }

    /** How wide it is over all, its bands' outsides. */
    public double wide() {
        return 2 * (size.half() + edging.deep() + thick.of(new BedParts.RubRail()));
    }
}
