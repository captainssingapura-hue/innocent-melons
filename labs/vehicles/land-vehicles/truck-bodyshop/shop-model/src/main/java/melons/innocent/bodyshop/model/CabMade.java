package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.FrontWall;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * A truck's cab as far as it is made: its safety cell, and the front wall on that, its sheets welded on and its engine
 * cover bolted; all of aluminium. And, if it is covered, its skins, and what is inside: its seats, and what it is
 * steered and driven by.
 *
 * @param cell    its safety cell's figures, how thick its sheets are among them
 * @param covered whether what covers it is on: its skins, its doors and its glass; and what is inside in
 */
public record CabMade(SafetyCell cell, boolean covered) {

    /** The place on its cowl beam's front, on either side, that a bonnet's rest is bolted to; and that beam. */
    public static final String REST = "bonnet rest";
    public static final String COWL = "cowl beam";
    private static final String HINGE = "hinge post";
    private static final String SILL = "sill";
    private static final String FOOT = "foot beam";
    private static final String HOOP = "engine hoop";
    private static final String CROSSMEMBER = "front floor crossmember";
    /** How far a sheet is off what it is beside. */
    private static final double OFF = 0.05;

    /** The day cab's. */
    public CabMade() {
        this(new SafetyCell());
    }

    /** That on {@code cell}, bare. */
    public CabMade(final SafetyCell cell) {
        this(cell, false);
    }

    /** It as its parts and how they are joined, a bonnet's rest to go on at {@code rest}, in its own frame. */
    public Platform platform(final Place rest) {
        return pieced(List.of(new Pieced.Held(COWL, REST, at(rest)))).platform();
    }

    /** It put together: the underside of its floor at nought up, and the outside of its back at nought along. */
    public Assembled assembled() {
        return pieced(List.of()).assembled();
    }

    private Pieced pieced(final List<Pieced.Held> more) {
        final CellMade made = new CellMade(cell);
        final FrontWall wall = new FrontWall(cell);
        final List<Piece> pieces = new ArrayList<>(made.pieces());
        pieces.addAll(pieces(wall));
        final List<Joint> joints = new ArrayList<>(made.joints());
        joints.addAll(joints(wall));
        if (covered) {
            final SkinMade skin = new SkinMade(new CabSkins(cell));
            final InsideMade inside = new InsideMade(new CabInside(cell));
            pieces.addAll(skin.pieces());
            pieces.addAll(inside.pieces());
            joints.addAll(skin.joints());
            joints.addAll(inside.joints());
        }
        return new Pieced("The truck's cab", SafetyCell.ROOT, pieces, joints,
                Stream.concat(made.held().stream(), more.stream()).toList());
    }

    private List<Piece> pieces(final FrontWall wall) {
        final Blocks blocks = new Blocks();
        final double sheet = cell.thick().of(new CabParts.WallSheet());
        final double top = wall.top() - OFF;
        final double end = wall.hoopOut() - OFF;
        final double back = wall.struts() + OFF;
        return List.of(
                new Piece(FrontWall.SIDE, new CabParts.WallSheet(), true, Material.ALUMINIUM, blocks.box(
                        wall.hoopOut(), wall.out(), 0, top, wall.front(), wall.front() + sheet)),
                new Piece(FrontWall.OVER, new CabParts.WallSheet(), false, Material.ALUMINIUM, blocks.joined(List.of(
                        blocks.box(-end, end, wall.hoopTop() + OFF, top, back, back + sheet),
                        blocks.box(end - sheet, end, wall.hoopTop() + OFF, top, wall.front(), back),
                        blocks.box(-end, sheet - end, wall.hoopTop() + OFF, top, wall.front(), back)))),
                new Piece(FrontWall.COVER, new CabParts.EngineCover(), false, Material.ALUMINIUM, cover(wall)));
    }

    /** The cover: its sheet; the rim round its front that lies on the hoop's back; and its end, with a foot. */
    private Mesh cover(final FrontWall wall) {
        final double thick = cell.thick().of(new CabParts.EngineCover());
        final List<List<Place>> ribs = wall.ribs();
        final double rim = wall.cover().rim();
        final List<Place> last = ribs.getLast();
        final List<Spot> drawn = new ArrayList<>();
        last.forEach(p -> drawn.add(new Spot(p.across(), p.up())));
        final double half = last.getFirst().across() + rim;
        final double high = wall.cover().high().how().getLast() + rim;
        drawn.addAll(List.of(new Spot(-half, wall.floor()), new Spot(-half, high), new Spot(half, high),
                new Spot(half, wall.floor())));
        return new Blocks().joined(List.of(
                new Sheet(ribs.stream().map(r -> r.stream().map(this::at).toList()).toList(), thick).mesh(),
                new Plate(drawn.reversed(), List.of(), new Vec3(0, 0, wall.hoopBack().along() - thick / 2 - OFF),
                        new Vec3(1, 0, 0), new Vec3(0, 1, 0), thick).mesh(),
                end(wall, thick), foot(wall, thick)));
    }

    /** What closes the cover behind. */
    private Mesh end(final FrontWall wall, final double thick) {
        final List<Place> first = wall.ribs().getFirst();
        return new Plate(first.stream().map(p -> new Spot(p.across(), p.up())).toList(), List.of(),
                new Vec3(0, 0, first.getFirst().along() - thick / 2 - OFF), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                thick).mesh();
    }

    /** What it is bolted down by there, back over the crossmember. */
    private Mesh foot(final FrontWall wall, final double thick) {
        final Place first = wall.ribs().getFirst().getFirst();
        return new Blocks().box(-first.across(), first.across(), wall.floor() + OFF, wall.floor() + OFF + thick,
                wall.coverEnd().along() - wall.cover().rim(), first.along() - thick - OFF);
    }

    private List<Joint> joints(final FrontWall wall) {
        final double side = cell.side().out();
        final double beam = wall.floor() - cell.sections().across().deep() / 2;
        return List.of(
                new Joint(HINGE, FrontWall.SIDE, new Vec3(side, cell.side().belt() / 2, wall.front())),
                new Joint(SILL, FrontWall.SIDE, new Vec3(side, cell.sections().sill().deep() / 2, wall.front())),
                new Joint(FOOT, FrontWall.SIDE, new Vec3((wall.hoopOut() + side) / 2, beam, wall.front())),
                new Joint(HOOP, FrontWall.OVER, new Vec3(0, wall.hoopTop(), wall.struts())),
                new Joint(COWL, FrontWall.OVER, new Vec3(0, wall.top(), wall.struts())),
                new Joint(HOOP, FrontWall.COVER, at(wall.hoopBack()), Joining.BOLTED),
                new Joint(CROSSMEMBER, FrontWall.COVER, at(wall.coverEnd()), Joining.BOLTED));
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
