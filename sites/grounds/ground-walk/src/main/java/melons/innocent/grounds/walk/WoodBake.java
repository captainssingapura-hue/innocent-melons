package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Plane;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.grounds.core.Grown;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A cell of a land's trees as it is baked: looked at straight down, the trees as they stand on the land's own ground in
 * its own covers. It is described by all that it is made of, every tree and every height and cover of its ground and
 * the forms and surfaces they are drawn in, so a bake is found again just as long as it would come out the same: by the
 * cell, the place and whatever rule says what grows, with no number of any of them to be remembered. No card is asked.
 */
final class WoodBake {

    /** Counted up whenever the same trees on the same ground are no longer put together the same. */
    private static final int FORMED = 1;
    /** What is left over the highest thing and under the lowest, in centimetres. */
    private static final double ROOM = 100;

    private final WoodCell cell;
    private final TreesFormed formed;
    private final Surfaced surfaced;
    private final WoodForm worn;
    private final List<Grown> trees;
    private final WoodGround ground;
    private final Plane view;

    WoodBake(final WoodCell cell, final TreesFormed formed, final Surfaced surfaced, final WoodForm worn) {
        this.cell = cell;
        this.formed = formed;
        this.surfaced = surfaced;
        this.worn = worn;
        // the trees about it too: some lean into it, and some keep sky from what is in it
        this.trees = cell.trees(WoodGround.REACH);
        this.ground = new WoodGround(cell);
        final double foot = ROOM * Math.floor(ground.least() / ROOM) - ROOM;
        final double most = Math.max(ground.most(), trees.stream().mapToDouble(formed::top).max().orElse(
                0));
        this.view = new Plane(new Vec3(cell.middle(), foot, cell.beyond()), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                WoodCell.SIZE, WoodCell.SIZE, ROOM * Math.ceil(most / ROOM) + ROOM - foot, 0);
    }

    WoodCell cell() {
        return cell;
    }

    /** The trees of the cell and of the ground about it. */
    List<Grown> trees() {
        return trees;
    }

    /** What it is seen through: a level plane under it all, taking in the cell and as high as its highest tree. */
    Plane view() {
        return view;
    }

    /** What is asked of the baker: what is worn of it, and what a sheet is raised by. */
    Order order(final int size) {
        final List<Stood> pieces = pieces();
        final StringBuilder of = new StringBuilder("a cell of a wood, put together as ").append(FORMED).append('\n')
                .append(ground).append('\n');
        trees.forEach(tree -> of.append(tree).append('\n'));
        pieces.stream().filter(piece -> !piece.copies().isEmpty()).forEach(piece -> of.append(piece.tint()).append(piece
                .mesh().points()).append(piece.mesh().corners()).append('\n'));
        final Set<Surface> said = Collections.newSetFromMap(new IdentityHashMap<>());
        pieces.stream().map(Stood::surface).filter(said::add).forEach(surface -> of.append(new Look(new Laid(), surface)
                .fragment().code()));
        return new Order(of.toString(), view, size, worn.facts(), WoodGround.REACH, false);
    }

    /** What is baked: the ground, and each part of each sort of tree, as it looks, wherever one stands. */
    List<Stood> pieces() {
        final List<Stood> pieces = new ArrayList<>(ground.pieces(surfaced));
        final Mat4 stands = new Mat4(view.middle());
        final Mat4 back = new Mat4(view.middle().times(-1));
        final Map<Guise, List<Mat4>> placed = new LinkedHashMap<>();
        trees.forEach(tree -> placed.computeIfAbsent(tree.guise(), as -> new ArrayList<>()).add(back.times(formed
                .placed(tree))));
        final Surface render = surfaced.of(new Materials.Render());
        placed.forEach((sort, copies) -> formed.parts(sort).forEach(part -> pieces.add(new Stood(render, part.tint(),
                part.mesh(), stands, true, copies))));
        return pieces;
    }
}
