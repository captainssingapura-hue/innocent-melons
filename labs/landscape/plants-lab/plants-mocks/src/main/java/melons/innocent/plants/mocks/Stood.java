package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A tree as two meshes, its trunk and its crown; and a third, the snow on it, where there is any.
 *
 * @param tree its sheet
 */
record Stood(PlantSheet.Standing tree) {

    private static final int SIDES = 6;

    List<PlantMock.Part> parts() {
        return tree.snowed() ? List.of(trunk(), crown(), new Snowcap(tree.crown()).part()) : List.of(trunk(), crown());
    }

    /** A trunk of four sides. */
    private PlantMock.Part trunk() {
        final double high = tree.trunk().high();
        final double out = tree.trunk().out();
        final Vec3 middle = new Vec3(0, high / 2, 0);
        final LowPoly shaping = new LowPoly(middle);
        for (int side = 0; side < 4; side++) {
            final Vec3 one = shaping.round(side, 4, out, -60);
            final Vec3 next = shaping.round(side + 1, 4, out, -60);
            shaping.flat(middle, one, next, new Vec3(next.x(), high, next.z()), new Vec3(one.x(), high, one.z()));
        }
        return new PlantMock.Part(shaping.formed(), tree.trunk().tint());
    }

    private PlantMock.Part crown() {
        final LowPoly shaping = new LowPoly(new Vec3(0, 800, 0));
        switch (tree.crown()) {
            case Crown.Round round -> shaping.blob(new Vec3(0, round.middle(), 0), round.out(), round.tall());
            case Crown.Cones cones -> cones.cones().forEach(cone -> cone(shaping, cone));
            case Crown.Ringed ringed -> ringed(shaping, ringed);
            case Crown.Fronds fronds -> new Spread(fronds).faces(shaping, 0);
            case Crown.Boughs boughs -> new Limbs(boughs).all().forEach(limb -> limb.sides(shaping));
        }
        return new PlantMock.Part(shaping.formed(), tree.crown().tint());
    }

    /** A cone and what closes it underneath. */
    private void cone(final LowPoly shaping, final Crown.Cone cone) {
        final Vec3 middle = new Vec3(0, (cone.foot() + cone.top()) / 2, 0);
        for (int side = 0; side < SIDES; side++) {
            final Vec3 one = shaping.round(side, SIDES, cone.out(), cone.foot());
            final Vec3 next = shaping.round(side + 1, SIDES, cone.out(), cone.foot());
            shaping.flat(middle, one, next, new Vec3(0, cone.top(), 0));
            shaping.flat(new Vec3(0, cone.foot() + 1, 0), one, next, new Vec3(0, cone.foot(), 0));
        }
    }

    /** Ring upon ring, each turned half a side from the one under it, so no two faces of it lie in one plane. */
    private void ringed(final LowPoly shaping, final Crown.Ringed crown) {
        final List<Crown.Ring> rings = crown.rings();
        for (int side = 0; side < SIDES; side++) {
            shaping.flat(within(crown.under(), rings.getFirst().up()), corner(shaping, rings, 0, side), corner(shaping,
                    rings, 0, side + 1), new Vec3(0, crown.under(), 0));
            for (int ring = 0; ring + 1 < rings.size(); ring++) {
                final Vec3 middle = within(rings.get(ring).up(), rings.get(ring + 1).up());
                final Vec3 next = corner(shaping, rings, ring, side + 1);
                final Vec3 over = corner(shaping, rings, ring + 1, side);
                shaping.flat(middle, corner(shaping, rings, ring, side), next, over);
                shaping.flat(middle, next, corner(shaping, rings, ring + 1, side + 1), over);
            }
            shaping.flat(within(rings.getLast().up(), crown.top()), corner(shaping, rings, rings.size() - 1, side),
                    corner(shaping, rings, rings.size() - 1, side + 1), new Vec3(0, crown.top(), 0));
        }
    }

    private Vec3 within(final double low, final double high) {
        return new Vec3(0, (low + high) / 2, 0);
    }

    private Vec3 corner(final LowPoly shaping, final List<Crown.Ring> rings, final int ring, final int side) {
        return shaping.round(side + ring / 2.0, SIDES, rings.get(ring).out(), rings.get(ring).up());
    }
}
