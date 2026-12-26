package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a tenancy's fit-out puts in its rooms: nothing for a bare one; for an eating place its counter, the partition
 * shutting its kitchen off, and each table with a bench before and behind it.
 */
record Furnishing(Fitout fitout) {

    /** A table's half width and height; a bench's half width, height and depth, and its gap from its table. */
    private static final double TABLE = 40;
    private static final double TALL = 75;
    private static final double BENCH = 40;
    private static final double SEAT = 45;
    private static final double DEEP = 35;
    private static final double GAP = 10;

    List<Work> works() {
        if (fitout instanceof Fitout.Partitioned rooms) {
            return rooms.walls().stream().map(wall -> new Work("the partition " + (rooms.walls().indexOf(wall) + 1),
                    new Panel(wall, new Cover(new Materials.Render(), 0.95, 0.94, 0.9, false)))).toList();
        }
        if (!(fitout instanceof Fitout.Eatery eatery)) {
            return List.of();
        }
        final List<Work> all = new ArrayList<>();
        all.add(new Work("the counter", new Panel(eatery.counter(), new Cover(new Materials.Timber()))));
        for (int piece = 0; piece < eatery.kitchen().size(); piece++) {
            all.add(new Work("the kitchen's partition piece " + (piece + 1), new Panel(eatery.kitchen().get(piece),
                    new Cover(new Materials.Render(), 0.95, 0.95, 0.93, false))));
        }
        for (int which = 0; which < eatery.tables().size(); which++) {
            final Spot at = eatery.tables().get(which);
            final String table = "table " + (which + 1);
            all.add(new Work(table, new Panel(box(at, -TABLE, TABLE, TALL, -TABLE, TABLE),
                    new Cover(new Materials.Timber()))));
            final double near = TABLE + GAP;
            all.add(new Work("the bench before " + table, new Panel(box(at, -BENCH, BENCH, SEAT, -near - DEEP, -near),
                    seat())));
            all.add(new Work("the bench behind " + table, new Panel(box(at, -BENCH, BENCH, SEAT, near, near + DEEP),
                    seat())));
        }
        return all;
    }

    private Cover seat() {
        return new Cover(new Materials.GlossPaint(), 0.85, 0.14, 0.1, false);
    }

    private Bounds box(final Spot at, final double x0, final double x1, final double high, final double z0,
                       final double z1) {
        return new Bounds(new Spot(at.across() + x0, at.up(), at.along() + z0), new Spot(at.across() + x1,
                at.up() + high, at.along() + z1));
    }
}
