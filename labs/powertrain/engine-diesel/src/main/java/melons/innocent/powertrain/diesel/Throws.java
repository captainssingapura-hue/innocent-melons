package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where a diesel's crankpins, its pistons' pins and its rods are, its crank turned any way on from rest: clockwise seen
 * from the front, as truck engines turn, so a crankpin at the top goes to the left.
 *
 * @param figures what the engine is made to
 */
record Throws(DieselFigures figures) {

    /** How far round cylinder {@code k}'s crankpin is from straight up, in radians. */
    double angle(final int k, final double turned) {
        return Math.toRadians(figures.cylinders().throwsAt().get(k) + turned);
    }

    /** Where cylinder {@code k}'s crankpin is, the crank turned {@code turned} degrees on. */
    Vec3 pin(final int k, final double turned) {
        final double a = angle(k, turned);
        final double r = figures.cylinders().stroke() / 2;
        return new Vec3(-r * Math.sin(a), r * Math.cos(a), figures.along(k));
    }

    /** Where its piston's pin is then: straight up its bore, a rod's length from the crankpin. */
    Vec3 small(final int k, final double turned) {
        final Vec3 p = pin(k, turned);
        final double l = figures.cylinders().rod();
        return new Vec3(0, p.y() + Math.sqrt(l * l - p.x() * p.x()), p.z());
    }

    /** How far its rod leans then, in degrees, turned as the crank's axis is. */
    double leaning(final int k, final double turned) {
        final Vec3 way = small(k, turned).minus(pin(k, turned));
        return Math.toDegrees(Math.atan2(-way.x(), way.y()));
    }
}
