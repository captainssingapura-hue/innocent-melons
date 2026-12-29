package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.PlantSheet.Crop;

import java.util.ArrayList;
import java.util.List;

/**
 * A patch of a crop with every plant of it standing by itself in its row, each a little larger or smaller than the next
 * and turned another way: its leaves one mesh, and what it bears another.
 *
 * @param crop its sheet
 */
record Planted(Crop crop) {

    /** How much of a plant's width its head is. */
    private static final double HEAD = 0.52;
    /** How many leaves a stalk has. */
    private static final int BLADES = 6;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** One plant: its number, its foot, how many times its usual size it is, and how far round it is turned. */
    private record Plant(int number, Vec3 foot, double sized, double turned) {
    }

    /** What is being made of the patch. */
    private record Making(LowPoly leaves, LowPoly bears) {
    }

    List<PlantMock.Part> parts() {
        final Making making = new Making(new LowPoly(new Vec3(0, 0, 0)), new LowPoly(new Vec3(0, 0, 0)));
        for (final Plant plant : plants()) {
            switch (crop.habit()) {
                case HEADED -> headed(making, plant);
                case ROSETTE -> rosette(making, plant);
                case STALKED -> stalked(making, plant);
                case STAKED -> staked(making, plant);
                case BUSHY -> bush(making.leaves(), plant, 0, 0.62);
                case EARED -> drilled(making, plant, 5, 0.72);
                case FLOWERED -> drilled(making, plant, 15, 0.86);
            }
        }
        final boolean ridged = crop.rows().ridge() > 0;
        return List.of(new PlantMock.Part(making.leaves().formed(), crop.leaf()), new PlantMock.Part(ridged ? new Soil(
                crop.rows()).formed() : making.bears().formed(), crop.bears()));
    }

    private List<Plant> plants() {
        final Chance chance = new Chance(4);
        final List<Plant> plants = new ArrayList<>();
        for (int row = 0; row < crop.rows().many(); row++) {
            for (int one = 0; one < crop.rows().each(); one++) {
                final int number = row * crop.rows().each() + one;
                final double off = (chance.share(number, 1) - 0.5) * 0.2 * crop.rows().along();
                plants.add(new Plant(number, new Vec3((row + 0.5) * crop.rows().apart() - Crop.ASIDE, crop.rows()
                        .ridge(), (one + 0.5) * crop.rows().along() - Crop.ASIDE + off), 0.85 + 0.25 * chance.share(
                                number, 2), chance.share(number, 3)));
            }
        }
        return plants;
    }

    /** A cup of five broad leaves, and the head sitting in it. */
    private void headed(final Making making, final Plant plant) {
        final double out = crop.wide() / 2 * plant.sized();
        final double high = crop.high() * plant.sized();
        leaves(making.leaves(), plant, 5, out, high);
        final Vec3 top = plant.foot().plus(new Vec3(0, high * 0.9, 0));
        for (int side = 0; side < 5; side++) {
            final Vec3 one = plant.foot().plus(making.bears().round(side + plant.turned(), 5, out * HEAD, high * 0.55));
            final Vec3 next = plant.foot().plus(making.bears().round(side + 1 + plant.turned(), 5, out * HEAD, high
                    * 0.55));
            making.bears().flat(plant.foot(), one, next, top);
        }
    }

    /** Five leaves lying out, and within them three paler ones standing. */
    private void rosette(final Making making, final Plant plant) {
        final double out = crop.wide() / 2 * plant.sized();
        leaves(making.leaves(), plant, 5, out, crop.high() * 0.55 * plant.sized());
        leaves(making.bears(), plant, 3, out * 0.62, crop.high() * plant.sized());
    }

    /** Broad leaves round one foot, each a face from there to its two far corners. */
    private void leaves(final LowPoly shaping, final Plant plant, final int many, final double out,
                        final double high) {
        for (int leaf = 0; leaf < many; leaf++) {
            final double way = leaf + plant.turned();
            final Vec3 middle = shaping.round(way, many, 1, 0);
            shaping.lit(new Vec3(-middle.x() * 0.4, 1, -middle.z() * 0.4).unit(), plant.foot(), plant.foot().plus(
                    shaping.round(way - 0.46, many, out, high)), plant.foot().plus(shaping.round(way + 0.46, many, out,
                            high * 0.86)));
        }
    }

    /** A stalk, its leaves to one side and the other in turn, each up and over, and the tassel. */
    private void stalked(final Making making, final Plant plant) {
        final double high = crop.high() * plant.sized();
        final LowPoly leaves = making.leaves();
        final double way = plant.turned() * 0.5;
        final Vec3 across = leaves.round(way + 0.25, 1, 2.6, 0);
        leaves.lit(UP, plant.foot().minus(across), plant.foot().plus(across), plant.foot().plus(new Vec3(0, high * 0.92,
                0)));
        for (int leaf = 0; leaf < BLADES; leaf++) {
            final double from = high * (0.12 + 0.125 * leaf);
            final double out = crop.wide() / 2 * plant.sized() * (leaf == 0 || leaf == BLADES - 1 ? 0.75 : 1);
            final double round = way + 0.5 * leaf + 0.09 * (leaf % 3 - 1);
            final Vec3 aside = leaves.round(round + 0.25, 1, 6, 0);
            final Vec3 bend = plant.foot().plus(leaves.round(round, 1, out * 0.5, from + high * 0.14));
            final Vec3 tip = plant.foot().plus(leaves.round(round, 1, out, from + high * 0.02));
            // the half that rises is seen dark against the half that hangs over
            leaves.lit(leaves.round(round, 1, -0.6, 1).unit(), plant.foot().plus(new Vec3(0, from, 0)), bend.minus(
                    aside), bend.plus(aside));
            leaves.lit(leaves.round(round, 1, 0.6, 1).unit(), bend.minus(aside), bend.plus(aside), tip);
        }
        final Vec3 foot = plant.foot().plus(new Vec3(0, high * 0.88, 0));
        for (int spike = 0; spike < 3; spike++) {
            final Vec3 aside = making.bears().round(spike + 0.75 + way, 3, 1.1, 0);
            making.bears().lit(UP, foot.minus(aside), foot.plus(aside), plant.foot().plus(making.bears().round(spike
                    + way, 3, 13, high)));
        }
    }

    /**
     * A tuft of what is drilled too close for one plant to be told from the next: three blades leaning out, and two
     * heads over them, so wide to either side and from so far up of its height.
     */
    private void drilled(final Making making, final Plant plant, final double wide, final double from) {
        final double high = crop.high() * plant.sized();
        for (int blade = 0; blade < 3; blade++) {
            final double way = blade + plant.turned();
            final Vec3 aside = making.leaves().round(way + 0.75, 3, crop.wide() / 3, 0);
            making.leaves().lit(making.leaves().round(way, 3, 0.5, 1).unit(), plant.foot().minus(aside), plant.foot()
                    .plus(aside), plant.foot().plus(making.leaves().round(way, 3, crop.wide() / 2, high * 0.88)));
        }
        for (int head = 0; head < 2; head++) {
            final double way = head + plant.turned();
            final Vec3 aside = making.bears().round(way + 0.5, 2, wide, 0);
            final Vec3 foot = plant.foot().plus(making.bears().round(way, 2, crop.wide() * 0.2, high * from));
            making.bears().lit(UP, foot.minus(aside), foot.plus(aside), plant.foot().plus(making.bears().round(way, 2,
                    crop.wide() * 0.35, high)));
        }
    }

    /** A stake, the plant grown up it, and three trusses of fruit among its leaves. */
    private void staked(final Making making, final Plant plant) {
        final double high = crop.high() * plant.sized();
        final Vec3 aside = making.leaves().round(plant.turned(), 1, 2, 0);
        making.leaves().lit(UP, plant.foot().minus(aside), plant.foot().plus(aside), plant.foot().plus(new Vec3(0, high
                * 1.12, 0)));
        bush(making.leaves(), plant, high * 0.1, 0.84);
        final double out = crop.wide() / 2 * plant.sized();
        for (int truss = 0; truss < 3; truss++) {
            final Vec3 at = plant.foot().plus(making.bears().round(truss + plant.turned(), 3, out * 0.98, high * (0.3
                    + 0.17 * truss)));
            for (int side = 0; side < 2; side++) {
                final Vec3 wide = making.bears().round(truss + plant.turned() + 0.75 * side, 3, 4.5, 0);
                making.bears().lit(new Vec3(at.x() - plant.foot().x(), out, at.z() - plant.foot().z()).unit(), at
                        .minus(wide), at.plus(new Vec3(0, 6, 0)), at.plus(wide), at.plus(new Vec3(0, -8, 0)));
            }
        }
    }

    /** A bush of leaves from so high up: widest under its middle, its shoulders so much of that, a point over it. */
    private void bush(final LowPoly shaping, final Plant plant, final double low, final double shoulders) {
        final double out = crop.wide() / 2 * plant.sized();
        final double tall = crop.high() * plant.sized() - low;
        final Vec3 middle = plant.foot().plus(new Vec3(0, low + tall / 2, 0));
        for (int side = 0; side < 5; side++) {
            final double way = side + plant.turned();
            final Vec3 one = plant.foot().plus(shaping.round(way, 5, out, low + tall * 0.35));
            final Vec3 next = plant.foot().plus(shaping.round(way + 1, 5, out, low + tall * 0.35));
            final Vec3 over = plant.foot().plus(shaping.round(way + 0.5, 5, out * shoulders, low + tall * 0.8));
            final Vec3 beside = plant.foot().plus(shaping.round(way + 1.5, 5, out * shoulders, low + tall * 0.8));
            shaping.flat(middle, plant.foot().plus(new Vec3(0, low, 0)), one, next);
            shaping.flat(middle, one, next, over);
            shaping.flat(middle, next, beside, over);
            shaping.flat(middle, over, beside, plant.foot().plus(new Vec3(0, low + tall, 0)));
        }
    }
}
