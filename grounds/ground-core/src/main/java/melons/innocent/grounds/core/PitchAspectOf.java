package melons.innocent.grounds.core;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;

import java.util.ArrayList;
import java.util.List;

/**
 * An aspect of a fixture of made ground, from its pieces, its surface and what holds it: the one box it is; its own
 * shape, the ground under its surface and a block to each level piece and each piece of its enclosure; or how its faces
 * are laid out, flat pieces for what is level and for its enclosure, and a sheet over what is under its surface.
 */
public record PitchAspectOf(Attribute pieces, Attribute surface, Attribute holding, Which which)
        implements Derivation {

    /** Which aspect. */
    public enum Which { BOXES, SOLID, FACES }

    /** How far under where height is nothing ground is taken for the bed of a pond, and covered otherwise. */
    private static final double BED = 35;

    @Override
    public String name() {
        return "the " + which.name().toLowerCase() + " of made ground";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(pieces, surface, holding)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Pieces said = (Pieces) given.get(0);
        final Surface top = (Surface) given.get(1);
        final Enclosure enclosure = new Enclosure(said.box(), (Holding) given.get(2));
        final List<Piece> level = said.all().stream().filter(piece -> piece.top().isEmpty()).toList();
        final List<Piece> under = said.all().stream().filter(piece -> !piece.top().isEmpty()).toList();
        return switch (which) {
            case BOXES -> new Boxes(List.of(enclosure.box()));
            case SOLID -> {
                final List<Bounds> blocks = new ArrayList<>(level.stream().map(Piece::shape).toList());
                enclosure.pieces().forEach(piece -> blocks.add(piece.box()));
                yield new Heap(under.stream().map(piece -> new Heaped(piece.shape(), top)).toList(), blocks);
            }
            case FACES -> {
                final List<Panel> panels = new ArrayList<>(level.stream().map(piece -> new Panel(piece.shape(),
                        new Cover(piece.of().material()))).toList());
                panels.addAll(enclosure.pieces());
                yield new Faces(panels, under.isEmpty() ? List.of() : sheets(top));
            }
        };
    }

    /** The surface in patches, point to point: grass, and what lies low enough to be a pond's bed. */
    private List<Sheet> sheets(final Surface top) {
        final List<Patch> grass = new ArrayList<>();
        final List<Patch> bed = new ArrayList<>();
        final Lattice rows = top.lattice();
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                final List<Spot> corners = List.of(top.point(column, row),
                        top.point(column + 1, row), top.point(column + 1, row + 1), top.point(column, row + 1));
                final Patch patch = new Patch(corners, corners.stream().map(corner -> top.facing(corner.across(),
                        corner.along())).toList());
                (corners.stream().allMatch(corner -> corner.up() < -BED) ? bed : grass).add(patch);
            }
        }
        return List.of(new Sheet(grass, new Cover(Ground.GRASS.material())), new Sheet(bed, new Cover(
                new Materials.Mud())));
    }
}
