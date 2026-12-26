package melons.innocent.houses.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.houses.core.Bays;
import melons.innocent.houses.core.Clay;
import melons.innocent.houses.core.Enclosed;
import melons.innocent.houses.core.Floors;
import melons.innocent.houses.core.Framed;
import melons.innocent.houses.core.Gable;
import melons.innocent.houses.core.House;
import melons.innocent.houses.core.Infill;
import melons.innocent.towers.core.Matrix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Village houses in their variations, each differing from the usual house in what its row is about: a frame of timber
 * bare, walled and whole, and one of concrete the same; how large; how many storeys; what the walls are filled in
 * with; and the roof, its pitch and the colour of its tiles. A house is given only what differs. They front the walk's
 * start, and stand in rows away from it.
 */
public record Variations(House house) {

    /** How far apart the houses stand, across and along. */
    private static final double ACROSS = 1_900;
    private static final double ALONG = 1_700;

    public Variations() {
        this(new House());
    }

    public List<Matrix.Stood> stood() {
        final List<Matrix.Stood> all = new ArrayList<>();
        final List<Framed> frames = List.of(new Framed.Timber(), new Framed.Concrete());
        for (int kind = 0; kind < frames.size(); kind++) {
            final String of = kind == 0 ? "timber" : "concrete";
            building(all, 0, of, frames.get(kind));
        }
        one(all, 1, "size", "two bays", Map.of(house.bays(), new Bays(2, 330, 560)));
        one(all, 1, "size", "the usual three bays", Map.of());
        one(all, 1, "size", "five bays, deep", Map.of(house.bays(), new Bays(5, 330, 750)));
        one(all, 1, "storeys", "two storeys of timber", Map.of(house.floors(), new Floors(2, 300)));
        one(all, 1, "storeys", "two storeys of concrete, brick", Map.of(house.floors(), new Floors(2, 300),
                house.frame(), new Framed.Concrete(), house.infill(), new Infill.GreyBrick()));
        one(all, 2, "walls", "adobe", Map.of(house.infill(), new Infill.Adobe()));
        one(all, 2, "walls", "grey brick", Map.of(house.infill(), new Infill.GreyBrick()));
        one(all, 2, "walls", "boards", Map.of(house.infill(), new Infill.Boards()));
        one(all, 2, "walls", "ochre render", Map.of(house.infill(), new Infill.Rendered(0.78, 0.6, 0.36)));
        one(all, 3, "roof", "22 degrees", Map.of(house.roof(), new Gable(22, 60, 40)));
        one(all, 3, "roof", "38 degrees", Map.of(house.roof(), new Gable(38, 70, 50)));
        one(all, 3, "roof", "red tiles", Map.of(house.clay(), new Clay(0.56, 0.31, 0.23)));
        one(all, 3, "roof", "dark tiles, white walls", Map.of(house.clay(), new Clay(0.2, 0.21, 0.23), house.infill(),
                new Infill.Rendered(0.93, 0.93, 0.91)));
        return all;
    }

    /** One frame bare, with its walls and gables, and whole. */
    private void building(final List<Matrix.Stood> all, final int row, final String of, final Framed frame) {
        one(all, row, of, of + ", the frame alone", Map.of(house.frame(), frame, house.enclosed(), new Enclosed(false,
                false, false)));
        one(all, row, of, of + ", walled and not roofed", Map.of(house.frame(), frame, house.enclosed(), new Enclosed(
                true, true, false)));
        one(all, row, of, of + ", whole", Map.of(house.frame(), frame));
    }

    private void one(final List<Matrix.Stood> all, final int row, final String called, final String said,
                     final Map<Attribute, ValueObject> given) {
        final int column = (int) all.stream().filter(other -> other.along() == -row * ALONG).count();
        final int number = (int) all.stream().filter(other -> other.row().equals(called)).count() + 1;
        all.add(new Matrix.Stood(house.existence(called + " " + number, new HashMap<>(given)), called, said,
                (column - 2) * ACROSS, -row * ALONG));
    }
}
