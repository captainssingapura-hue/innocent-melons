package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * What closes a cab's front under the windscreen, from the safety cell it is on: a flat sheet each side, over the
 * hinge post, the sill and the foot beam; one between, over the engine's hoop; and from that hoop back a cover over the
 * engine's end. In the cab's own frame, in centimetres.
 *
 * @param cell  the cell
 * @param cover how high the cover's top is and how far out its sides are, by how far along
 * @param round how round its corners are
 */
public record FrontWall(SafetyCell cell, Cover cover, double round) {

    public static final String SIDE = "front wall sheet, side";
    public static final String OVER = "front wall sheet over the engine";
    public static final String COVER = "engine cover";
    /** How far a sheet is off what it is beside, but not on. */
    private static final double OFF = 0.05;
    private static final int STEPS = 8;
    private static final int CORNER = 6;

    /**
     * The engine cover's lines.
     *
     * @param high how high its top is
     * @param half how far out its sides are
     * @param rim  how wide the rims are that it is bolted by, to the hoop and to the crossmember behind
     */
    public record Cover(Flowing high, Flowing half, double rim) {
    }

    /** That on {@code cell}; its cover chosen, two or three centimetres round the engine as it rocks. */
    public FrontWall(final SafetyCell cell) {
        this(cell, new Cover(new Flowing(List.of(112.6, 122.0, 131.0, 145.0),
                List.of(27.0, 48.0, 58.0, 62.0)), new Flowing(List.of(112.6, 125.0, 145.0),
                List.of(38.0, 42.0, 52.0)), 4), 9);
    }

    /** Where the sheets' backs lie: on the posts' and the foot beams' fronts. */
    public double front() {
        return cell.side().hinge() + cell.sections().hinge().deep() / 2;
    }

    /** Where the front of the sheet over the engine is on the hoop's struts. */
    public double struts() {
        return cell.floor().strut().along() + cell.sections().strut().deep() / 2;
    }

    /** How far out the hoop's outer side is, and the cab's. */
    public double hoopOut() {
        return cell.floor().rail() + cell.sections().floor().wide() / 2 + OFF;
    }

    public double out() {
        return cell.side().out() + cell.sections().hinge().wide() / 2;
    }

    /** How high the sheets go: to under the cowl beam. */
    public double top() {
        return cell.across().cowl().up() - cell.sections().beam().deep() / 2;
    }

    /** How high the hoop's top is. */
    public double hoopTop() {
        return cell.under().hoopTop();
    }

    /** Where the hoop's back is, that the cover's rim is on; how high its middle is there. */
    public Place hoopBack() {
        return new Place(0, cell.floor().over(), cell.floor().hoop() - cell.sections().floor().deep() / 2);
    }

    /** Where the cover ends, on the front crossmember's top. */
    public Place coverEnd() {
        final List<Double> across = cell.floor().across();
        return new Place(0, floor(), across.getLast() + cell.sections().across().wide() / 2);
    }

    /** How high the crossmembers' tops are, that the floor is to lie on. */
    public double floor() {
        return cell.under().railTop() + cell.sections().across().deep();
    }

    /** The cover's ribs, from its end to the hoop, each from its lower edge on the right over to that on the left. */
    public List<List<Place>> ribs() {
        final List<Double> at = cover.high().at();
        final List<List<Place>> all = new ArrayList<>();
        for (int k = 0; k < at.size() - 1; k++) {
            for (int s = 0; s < STEPS; s++) {
                all.add(rib(at.get(k) + (at.get(k + 1) - at.get(k)) * s / STEPS));
            }
        }
        all.add(rib(at.getLast()));
        return all;
    }

    private List<Place> rib(final double along) {
        final double high = cover.high().of(along);
        final double half = cover.half().of(along);
        final double bent = Math.min(round, (high - floor()) * 0.9);
        final List<Place> right = new ArrayList<>(List.of(new Place(half, floor(), along)));
        for (int k = 0; k <= CORNER; k++) {
            final double turn = Math.PI / 2 * k / CORNER;
            right.add(new Place(half - bent + bent * Math.cos(turn), high - bent + bent * Math.sin(turn), along));
        }
        right.add(new Place((half - bent) / 2, high, along));
        final List<Place> all = new ArrayList<>(right);
        all.add(new Place(0, high, along));
        right.reversed().forEach(p -> all.add(p.mirrored()));
        return all;
    }
}
