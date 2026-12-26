package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.road.tiles.Key;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Sheet;
import melons.innocent.road.tiles.Sheets;
import melons.innocent.road.tiles.Stood;

import java.util.List;
import java.util.stream.Stream;

/**
 * A tile of road made ready for the card, away from it: its sheets, in the order {@link Looks} has their looks.
 *
 * @param tile   which
 * @param meshes them
 * @param trees  the trees that stand on it
 */
record TileMade(Key tile, List<Mesh> meshes, List<Stood> trees) {

    /** {@code tile} of {@code roads}. */
    TileMade(final Roads roads, final Key tile) {
        this(new Sheets(roads, tile));
    }

    private TileMade(final Sheets sheets) {
        this(sheets.tile(), Stream.concat(Stream.of(sheets.surface(), sheets.lines(), sheets.concrete(), sheets.metal(),
                sheets.earth(), sheets.lamps(), sheets.flowers(), sheets.green(), sheets.blue()), sheets.lined()
                .stream()).map(sheet -> new Formed(sheet, sheets.tile()).mesh()).toList(), sheets.trees());
    }

    /** A sheet as the card has a form, its pattern running on from tile to tile. */
    record Formed(Sheet sheet, Key tile) {

        Mesh mesh() {
            final Vec3 corner = new Vec3(tile.x(), 0, tile.z());
            final List<Vec3> points = sheet.points().stream().map(this::vector).toList();
            return new Mesh(points, sheet.facings().stream().map(this::vector).toList(), sheet.corners(),
                    sheet.laid().isEmpty() ? points.stream().map(point -> point.plus(corner)).toList()
                            : sheet.laid().stream().map(this::vector).toList());
        }

        private Vec3 vector(final Sheet.Point point) {
            return new Vec3(point.x(), point.y(), point.z());
        }
    }
}
