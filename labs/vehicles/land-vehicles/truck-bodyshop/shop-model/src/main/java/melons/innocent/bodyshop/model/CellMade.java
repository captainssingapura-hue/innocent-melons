package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.CellGusset;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A cab's safety cell, made from its figures: each bar and each corner's plate a part in its own frame, its first
 * joint at nought there; all of aluminium, welded; put together from the crossmember in the middle of its floor.
 *
 * @param cell its figures
 */
public record CellMade(SafetyCell cell) {

    /** The day cab's. */
    public CellMade() {
        this(new SafetyCell());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        return pieced().platform();
    }

    /** It put together: the underside of its floor at nought up, and the outside of its back at nought along. */
    public Assembled assembled() {
        return pieced().assembled();
    }

    private Pieced pieced() {
        return new Pieced("The truck cab's safety cell", SafetyCell.ROOT, pieces(), joints(), held());
    }

    /** Its bars and its plates. */
    List<Piece> pieces() {
        final List<Piece> pieces = new ArrayList<>();
        cell.bars().forEach(b -> pieces.add(new Piece(b.name(), b.kind(), b.paired(), Material.ALUMINIUM, form(b))));
        cell.gussets().forEach(g -> pieces.add(new Piece(g.name(), new CabParts.CornerGusset(), true,
                Material.ALUMINIUM, form(g))));
        return pieces;
    }

    /** Where they are joined. */
    List<Joint> joints() {
        return cell.joints().stream().map(j -> new Joint(j.carrier(), j.carried(), at(j.at()))).toList();
    }

    /** Where it is held up. */
    List<Pieced.Held> held() {
        return cell.held().stream().map(h -> new Pieced.Held(h.bar(), h.name(), at(h.at()))).toList();
    }

    /** A bar where it stands in the cab. */
    Mesh form(final CellBar bar) {
        return new HollowBar(bar, cell.thick().of(bar.kind())).mesh();
    }

    /** A corner's plate where it stands: three-cornered, half its thickness either side of the bars' middle. */
    Mesh form(final CellGusset plate) {
        final Vec3 u = at(plate.one());
        final Vec3 other = at(plate.other());
        final double along = other.dot(u);
        final Vec3 v = other.minus(u.times(along)).unit();
        final double reach = plate.reach();
        return new Plate(List.of(new Spot(0, 0), new Spot(reach, 0), new Spot(reach * along, reach * other.dot(v))),
                List.of(), at(plate.at()), u, v, cell.thick().of(new CabParts.CornerGusset())).mesh();
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
