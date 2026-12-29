package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.PlantSheet.Crop;
import melons.innocent.plants.mocks.PlantSheet.Habit;

import java.util.ArrayList;
import java.util.List;

/**
 * A patch of a crop from far off: each row a ridge of leaves, its top a little higher and lower as it goes. It ends as
 * high as it begins, so that it runs on into the next patch; and it is as wide and high as the plants are, and of
 * their colour as they are all seen together.
 *
 * @param crop its sheet
 */
record InRows(Crop crop) {

    /** In how many lengths a row goes up and down. */
    private static final int LENGTHS = 4;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    List<PlantMock.Part> parts() {
        final List<PlantMock.Part> parts = new ArrayList<>(List.of(rows()));
        if (crop.rows().ridge() > 0) {
            parts.add(new PlantMock.Part(new Soil(crop.rows()).formed(), crop.bears()));
        }
        return parts;
    }

    private PlantMock.Part rows() {
        final double high = crop.rows().ridge() + crop.high() * 0.9;
        final LowPoly shaping = new LowPoly(new Vec3(0, high / 2, 0));
        final Chance chance = new Chance(3);
        final double wide = Math.min(crop.wide(), crop.rows().apart()) * 0.42;
        final double length = 2 * Crop.ASIDE / LENGTHS;
        for (int row = 0; row < crop.rows().many(); row++) {
            final double x = (row + 0.5) * crop.rows().apart() - Crop.ASIDE;
            for (int one = 0; one < LENGTHS; one++) {
                final double near = one * length - Crop.ASIDE;
                final double from = high * (0.88 + 0.2 * chance.share(row * LENGTHS + one, 1));
                final double to = high * (0.88 + 0.2 * chance.share(row * LENGTHS + (one + 1) % LENGTHS, 1));
                for (final int side : new int[] {-1, 1}) {
                    // half as if it lay flat, as leaves do: a ridge's dark side is not all in shadow
                    shaping.lit(new Vec3(side * 0.7, 1, 0).unit(), new Vec3(x + side * wide, crop.rows().ridge() * 0.6,
                            near), new Vec3(x + side * wide, crop.rows().ridge() * 0.6, near + length), new Vec3(x, to,
                                    near + length), new Vec3(x, from, near));
                }
            }
            ends(shaping, x, wide, high);
        }
        return new PlantMock.Part(shaping.formed(), seen());
    }

    /** What closes a row at both ends of its patch, for where the field ends with it. */
    private void ends(final LowPoly shaping, final double x, final double wide, final double high) {
        for (final int end : new int[] {-1, 1}) {
            shaping.lit(UP, new Vec3(x - wide, 0, end * Crop.ASIDE), new Vec3(x + wide, 0, end * Crop.ASIDE), new Vec3(
                    x, high * 0.88, end * Crop.ASIDE));
        }
    }

    /** Its leaves, and as much of what it bears as shows over them. */
    private Vec3 seen() {
        final double shown = crop.habit() == Habit.BUSHY ? 0 : crop.habit() == Habit.HEADED ? 0.25 : 0.12;
        return crop.leaf().times(1 - shown).plus(crop.bears().times(shown));
    }
}
