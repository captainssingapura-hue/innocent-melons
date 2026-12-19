package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * How the sun or the moon is made up of half discs and where each stands, worked out with no card: {@code size}
 * times as large as it truly looks.
 */
record Phased(double size) {

    /** How far off the discs are drawn, centimetres: beyond any land, and near enough to be placed exactly. */
    private static final double FAR = 20_000_000;
    /** Half of how large the sun and the moon look, degrees. */
    private static final double HALF = 0.2665;

    /** One half disc of an orb: which way its round side lies, how far it reaches that way, how near, its colour. */
    record Half(Vec3 round, double reach, double nearer, Vec3 colour) {
    }

    /**
     * The halves an orb is drawn as: the half toward what lights it, and a second by how much of its face is lit,
     * on the far side in its own light where more than half is lit, over the lit half in the sky's colour where
     * less; none, where exactly half is.
     */
    List<Half> halves(final Orb orb, final Vec3 sky) {
        final Vec3 away = orb.litFrom().minus(orb.toward().times(orb.litFrom().dot(orb.toward())));
        final Vec3 level = new Vec3(0, 1, 0).cross(orb.toward());
        final Vec3 side = away.length() > 1e-6 ? away.unit() : level.length() > 1e-6 ? level.unit() : new Vec3(1,
                0, 0);
        final double more = 2 * Math.clamp(orb.lit(), 0, 1) - 1;
        final Half lit = new Half(side, 1, 0, orb.colour());
        if (Math.abs(more) < 1e-3) {
            return List.of(lit);
        }
        return more > 0 ? List.of(lit, new Half(side.times(-1), more, 0, orb.colour()))
                : List.of(lit, new Half(side, -more, 0.001, sky));
    }

    /** Where a half stands: far off the way its orb is from {@code eye}, as large as the orb looks from there. */
    Mat4 placed(final Vec3 eye, final Vec3 toward, final Half one) {
        final double far = FAR * (1 - one.nearer());
        final double out = far * Math.tan(Math.toRadians(HALF)) * size;
        final Vec3 x = one.round().times(out * one.reach());
        final Vec3 y = toward.cross(one.round()).times(out);
        final Vec3 at = eye.plus(toward.times(far));
        return new Mat4(new double[] {x.x(), y.x(), toward.x(), at.x(), x.y(), y.y(), toward.y(), at.y(), x.z(),
                y.z(), toward.z(), at.z(), 0, 0, 0, 1});
    }
}
