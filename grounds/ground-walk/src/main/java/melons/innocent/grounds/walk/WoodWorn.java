package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.term.Baked;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Level;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Stands;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Upon;

import java.util.List;

/**
 * How a sheet wears the bake of a cell of a wood: the bake's own colours, facing as its crowns and its ground do in the
 * world's own ways, since land never turns; as dark among the trees as so much of the open sky leaves it; and out of
 * the sun as far as the trees and the ground keep it from one another. A point of a picture stands for many leaves that
 * face many ways, so it has as much less sun as the mean of those ways is short of one.
 *
 * <p>Where on a sheet a point says it is is across the pictures, down them, and how far down one of its walls: nothing,
 * on the sheet itself; one, at a wall's top; two, at its foot. A wall has the colours of the crowns over it and faces
 * as it stands, and is the darker the further down, as it is under trees.
 */
record WoodWorn() implements WoodForm {

    /** How much of its light a wall has not at its top, and as much again at its foot. */
    private static final double DARKER = 0.15;

    /** What is baked of a cell: what is worn, and how high it is, which the sheet's own points have. */
    @Override
    public List<Fact> facts() {
        return List.of(Fact.COLOUR, Fact.FACING, Fact.RELIEF, Fact.HORIZON);
    }

    @Override
    public int layers() {
        return 3;
    }

    /**
     * {@code bake} as the one picture a cell wears, in layers: its colours, and beside each how much of the open sky it
     * sees; the ways it faces; and its horizon. How high it is is in the sheet's own points and in none of them.
     */
    @Override
    public Layers picture(final Bake bake) {
        final int[] colours = bake.picture(Fact.COLOUR).clone();
        final int[] relief = bake.picture(Fact.RELIEF);
        for (int point = 0; point < colours.length; point++) {
            colours[point] = colours[point] & 0xffffff | (int) Math.round(255 * Share.SHADE.of(relief[point])) << 24;
        }
        return new Layers(bake.width(), bake.height(), List.of(colours, bake.picture(Fact.FACING), bake.picture(
                Fact.HORIZON)));
    }

    /** What the sheet is of, read where each of its points says in the pictures it is. */
    @Override
    public Surface surface() {
        final Point at = new Seen().at();
        final Baked baked = new Baked(List.of(Fact.COLOUR, Fact.FACING, Fact.HORIZON), at.across(), at.up());
        final Level level = new Level();
        final Real wall = at.along().least(new Real(1));
        final Real lit = new Real(1).less(at.along().times(new Real(DARKER)));
        return new Surface(baked.colour(), List.of(), new Colour(0, 0, 0), 1).facing(level.facing(baked.facing()).mixed(
                new Upon().out(), wall)).shaded(new Pictured(0, at.across(), at.up()).solid().times(lit), baked
                        .facing().length().least(new Real(1)).times(baked.sunned(level)).mixed(lit, wall));
    }

    /** Read straight under where a point of the tree is: what lies highest there is most often that tree's own crown. */
    @Override
    public Surface among(final Surface tree, final boolean sky) {
        final Point at = new Stands().at();
        final Real across = at.across().over(WoodCell.SIZE).held(0, 1);
        final Real down = new Real(1).less(at.along().over(WoodCell.SIZE)).held(0, 1);
        final Baked baked = new Baked(List.of(Fact.COLOUR, Fact.FACING, Fact.HORIZON), across, down);
        return tree.shaded(sky ? new Pictured(0, across, down).solid() : new Real(1), baked.sunned(new Level()));
    }

    @Override
    public Layers afar() {
        return new Layers(1, List.of(new int[] {0xc03f5f30}, new int[] {0xff8080f0}, new int[] {0x40404040}));
    }

    /** The sheet draped over the cell ({@link WoodSheet}). */
    @Override
    public Raised raised(final WoodBake asked, final TreesFormed formed, final Bake had, final int across) {
        final WoodSheet sheet = new WoodSheet(asked.cell(), across, asked.trees(), formed, had, asked.view());
        return new Raised(sheet.formed(), sheet.stands());
    }
}
