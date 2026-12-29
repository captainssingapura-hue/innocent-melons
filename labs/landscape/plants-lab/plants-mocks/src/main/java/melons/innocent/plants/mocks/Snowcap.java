package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The snow that lies on a tree: over the upper part of a leafed crown, coming down further on one side of a corner than
 * on the other, and along the top of a bare bough.
 *
 * @param crown the crown it lies on
 */
record Snowcap(Crown crown) {

    private static final Vec3 SNOW = new Vec3(0.90, 0.92, 0.96);
    private static final int SIDES = 6;
    /** How far it is off what it lies on, in centimetres. */
    private static final double DEEP = 8;
    /** How far down a cone's side it comes, of all of it, at one corner and at the next. */
    private static final double FAR = 0.8;
    private static final double NEAR = 0.5;

    PlantMock.Part part() {
        final LowPoly shaping = new LowPoly(new Vec3(0, 800, 0));
        switch (crown) {
            case Crown.Round round -> domed(shaping, round.middle(), round.out(), round.tall());
            case Crown.Cones cones -> cones.cones().forEach(cone -> coned(shaping, cone));
            case Crown.Ringed ringed -> coned(shaping, new Crown.Cone(ringed.rings().getLast().up(), ringed.rings()
                    .getLast().out(), ringed.top()));
            case Crown.Fronds fronds -> new Spread(fronds).faces(shaping, DEEP);
            case Crown.Boughs boughs -> new Limbs(boughs).all().stream().skip(1).forEach(limb -> limb.covered(shaping,
                    DEEP / 2));
        }
        return new PlantMock.Part(shaping.formed(), SNOW);
    }

    /** Over a lump: from its top down over its upper ring, and part of the way to its lower one. */
    private void domed(final LowPoly shaping, final double middle, final double out, final double tall) {
        final Vec3 within = new Vec3(0, middle, 0);
        final Vec3 top = new Vec3(0, middle + tall + DEEP, 0);
        for (int side = 0; side < SIDES; side++) {
            final Vec3 one = shaping.round(side + 0.5, SIDES, out * 0.7 + DEEP, middle + tall * 0.5 + DEEP);
            final Vec3 next = shaping.round(side + 1.5, SIDES, out * 0.7 + DEEP, middle + tall * 0.5 + DEEP);
            shaping.flat(within, one, next, top);
            shaping.flat(within, one, next, shaping.round(side + 1, SIDES, out * 0.85 + DEEP, middle + tall * 0.15));
        }
    }

    private void coned(final LowPoly shaping, final Crown.Cone cone) {
        final Vec3 middle = new Vec3(0, (cone.foot() + cone.top()) / 2, 0);
        final Vec3 top = new Vec3(0, cone.top() + DEEP, 0);
        for (int side = 0; side < SIDES; side++) {
            shaping.flat(middle, down(shaping, cone, side), down(shaping, cone, side + 1), top);
        }
    }

    /** A point down a corner of a cone, further at every other. */
    private Vec3 down(final LowPoly shaping, final Crown.Cone cone, final int side) {
        final double far = side % 2 == 0 ? FAR : NEAR;
        final double high = cone.top() - (cone.top() - cone.foot()) * far;
        return shaping.round(side, SIDES, cone.out() * far + DEEP, high + DEEP);
    }
}
