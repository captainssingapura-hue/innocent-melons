package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.rack.existences.RackParts;
import melons.innocent.rack.spec.Post;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One of the rack's posts, on the right, its ram half way: the barrel, open at the top for the rod; the ram, its piston
 * down in the barrel; the load cell on the rod; the pan on that; and the belt on the pan, if one runs there.
 *
 * @param name what it is called: "front post"
 * @param post its figures
 * @param at   the middle of its saddle's top
 */
record PostParts(String name, Post post, Vec3 at) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int ROUND = 40;
    private static final int HEXAGON = 6;
    /** The room all round a piston and a rod, for the oil's seals. */
    private static final double LOOSE = 0.03;
    /** The foot's flange, out from the barrel, its bolts, and the fins between; the head's collar. */
    private static final double FLANGE = 8;
    private static final int BOLTS = 8;
    private static final double BOLT = 1.3;
    private static final double BOLT_HIGH = 1.4;
    private static final double FIN = 1.2;
    private static final double FIN_HIGH = 12;
    private static final double COLLAR = 1.4;
    /** Where the oil goes in: how far out its two unions stand and how round they are. */
    private static final double UNION = 3;
    private static final double UNION_ROUND = 1.4;
    /** The load cell: how round its ends are and its waist, and how thick an end. */
    private static final double CELL_ENDS = 6.5;
    private static final double CELL_WAIST = 4.8;
    private static final double CELL_END = 1.6;

    /** How it is joined, up from {@code saddle}: nothing in it moves but the ram and what is on it. */
    List<Connection> joined(final Part saddle) {
        final Part barrel = barrel();
        final Part ram = ram();
        final Part cell = cell();
        final Part pan = pan();
        final List<Connection> all = new ArrayList<>(List.of(new Connection(barrel.name()
                + " on its saddle", saddle, "top", barrel, "foot", Joining.BOLTED),
                new Connection(ram.name() + " in its barrel", barrel, "foot", ram, "foot", Joining.SLIDING),
                new Connection(cell.name() + " on its ram", ram, "top", cell, "under", Joining.BOLTED),
                new Connection(name + " wheel pan on its cell", cell, "top", pan, "under", Joining.BOLTED)));
        belt().ifPresent(b -> all.addAll(b.joined(pan)));
        return all;
    }

    /** Which of its parts go up and down. */
    List<String> moving() {
        final List<String> all = new ArrayList<>(List.of(name + " ram", name + " load cell", name + " wheel pan"));
        belt().ifPresent(b -> all.addAll(b.named()));
        return all;
    }

    /** What runs on its pan, if anything does. */
    Optional<BeltParts> belt() {
        return post.belt().map(b -> new BeltParts(name, b, up(rodTop() + Post.CELL + post.pan().thick())));
    }

    private Part barrel() {
        final Shapes shapes = new Shapes(ROUND);
        final double out = post.bore() + post.wall();
        final double head = post.barrel() - Post.HEAD;
        final double flange = out + FLANGE;
        final List<Mesh> made = new ArrayList<>(List.of(shapes.drum(at, up(Post.FOOT), flange),
                new Sleeve(up((Post.FOOT + head) / 2), UP, head - Post.FOOT, out, post.bore(), ROUND).mesh(),
                new Sleeve(up((head + post.barrel()) / 2), UP, Post.HEAD, out + COLLAR, post.rod() + LOOSE, ROUND)
                        .mesh()));
        for (int k = 0; k < BOLTS; k++) {
            final double turn = Math.PI * (2 * k + 1) / BOLTS;
            final Vec3 way = new Vec3(Math.cos(turn), 0, Math.sin(turn));
            final Vec3 bolt = up(Post.FOOT).plus(way.times(out + FLANGE * 0.62));
            made.add(new Shapes(HEXAGON).drum(bolt, bolt.plus(UP.times(BOLT_HIGH)), BOLT));
        }
        for (int k = 0; k < 4; k++) {
            final double turn = Math.PI * k / 2;
            made.add(new Plate(List.of(new Spot(out, 0), new Spot(flange - 1, 0), new Spot(out, FIN_HIGH)), List.of(),
                    up(Post.FOOT), new Vec3(Math.cos(turn), 0, Math.sin(turn)), UP, FIN).mesh());
        }
        for (final double high : List.of(Post.FOOT + FIN_HIGH + 2, head - 2.5)) {
            made.add(shapes.drum(up(high).plus(new Vec3(out, 0, 0)), up(high).plus(new Vec3(out + UNION, 0, 0)),
                    UNION_ROUND));
        }
        return made(false).part(name + " barrel", Group.RACK, true, points("foot", at, "head", up(post.barrel())),
                shapes.joined(made)).as(new RackParts.Barrel());
    }

    /** The ram, its own foot at the barrel's though it hangs over it: how high it hangs is how far it is up. */
    private Part ram() {
        final Shapes shapes = new Shapes(ROUND);
        final double piston = Post.FOOT + Post.CUSHION + post.reach();
        return made(true).part(name + " ram", Group.RACK, true, points("foot", at, "top", up(rodTop())),
                shapes.joined(List.of(shapes.drum(up(piston), up(piston + Post.PISTON), post.bore() - LOOSE),
                        shapes.drum(up(piston + Post.PISTON), up(rodTop()), post.rod())))).as(new RackParts.Ram());
    }

    private Part cell() {
        final Shapes shapes = new Shapes(ROUND);
        final double under = rodTop();
        final double top = under + Post.CELL;
        return new Making(new Made(Material.ALUMINIUM, true)).part(name + " load cell", Group.RACK, true,
                points("under", up(under), "top", up(top)), shapes.joined(List.of(
                        shapes.drum(up(under), up(under + CELL_END), CELL_ENDS),
                        shapes.drum(up(under + CELL_END), up(top - CELL_END), CELL_WAIST),
                        shapes.drum(up(top - CELL_END), up(top), CELL_ENDS)))).as(new RackParts.LoadCell());
    }

    /** The pan: one plate, bent up at both ends. */
    private Part pan() {
        final double half = post.pan().flat() / 2;
        final double lip = post.pan().lip();
        final double thick = post.pan().thick();
        final double in = thick * (Math.sqrt(2) - 1);
        final double edge = thick / Math.sqrt(2);
        final List<Spot> section = List.of(new Spot(-half, 0), new Spot(half, 0), new Spot(half + lip, lip),
                new Spot(half + lip - edge, lip + edge), new Spot(half - in, thick), new Spot(in - half, thick),
                new Spot(edge - half - lip, lip + edge), new Spot(-half - lip, lip));
        final Vec3 under = up(rodTop() + Post.CELL);
        return made(false).part(name + " wheel pan", Group.RACK, true, points("under", under, "top",
                        under.plus(UP.times(thick))),
                new Plate(section, List.of(), under, new Vec3(0, 0, 1), UP, post.pan().wide()).mesh())
                .as(new RackParts.WheelPan());
    }

    private double rodTop() {
        return post.barrel() + Post.SHOWN + post.reach();
    }

    private Making made(final boolean bare) {
        return new Making(new Made(Material.STEEL, bare));
    }

    private Map<String, Vec3> points(final String one, final Vec3 where, final String other, final Vec3 there) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(one, where);
        named.put(other, there);
        return named;
    }

    private Vec3 up(final double by) {
        return at.plus(UP.times(by));
    }
}
