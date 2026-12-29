package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.offroad.Rotor;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A car off the road as it is drawn at a moment, between its last two steps.
 *
 * @param at     where its own nought is, under its front axle, in centimetres
 * @param middle where its middle of mass is
 * @param turned how it is turned
 * @param wheels each of its wheels
 * @param steer  how far its front wheels are turned, in degrees to the right
 * @param behind what it draws, if it draws anything
 * @param rotor  its rotor and its propeller, if it flies by those
 */
record RoughShown(Vec3 at, Vec3 middle, Turn turned, List<Of> wheels, double steer, Optional<RoughShown> behind,
                  Optional<Rotor> rotor) {

    private static final double CM = 100;

    /**
     * A wheel.
     *
     * @param middle where its middle is as the car stands, from the car's own nought, in centimetres
     * @param up     how much higher it is
     * @param rolled how far its tyre has rolled
     */
    record Of(Vec3 middle, double up, double rolled) {
    }

    /** It {@code blend} of the way on from {@code before} to {@code now}. */
    static final class Between {

        private final Rough before;
        private final Rough now;
        private final double blend;

        Between(final Rough before, final Rough now, final double blend) {
            this.before = before;
            this.now = now;
            this.blend = blend;
        }

        RoughShown shown() {
            final Turn turned = turned(before.moves().turned(), now.moves().turned());
            final Spot middle = before.moves().at().plus(now.moves().at().minus(before.moves().at()).times(blend));
            final Spot at = middle.minus(turned.turned(now.build().middle()));
            final List<Of> wheels = new ArrayList<>();
            for (int k = 0; k < now.wheels().size(); k++) {
                final Wheel one = before.wheels().get(k);
                final Wheel other = now.wheels().get(k);
                final double radius = now.build().corners().get(k).radius();
                wheels.add(new Of(vec(now.build().corners().get(k).at().plus(now.build().middle())), CM * on(one.up(),
                        other.up()), CM * radius * on(one.round(), other.round())));
            }
            return new RoughShown(vec(at), vec(middle), turned, wheels, Math.toDegrees(on(before.steered(), now
                    .steered()) * now.build().lock()), before.behind().flatMap(one -> now.behind().map(other -> new
                            Between(one.it(), other.it(), blend).shown())), before.rotor().flatMap(one -> now.rotor()
                                    .map(other -> rotor(one, other))));
        }

        private Rotor rotor(final Rotor one, final Rotor other) {
            return new Rotor(other.turns(), on(one.round(), other.round()), on(one.back(), other.back()),
                    on(one.aside(), other.aside()), on(one.pushed(), other.pushed()));
        }

        /** Between two turnings a tick apart: along the straight line between them, which is as good as round. */
        private Turn turned(final Turn one, final Turn other) {
            final double same = Math.signum(one.w() * other.w() + one.x() * other.x() + one.y() * other.y() + one.z()
                    * other.z());
            return new Turn(on(one.w(), same * other.w()), on(one.x(), same * other.x()), on(one.y(), same * other
                    .y()), on(one.z(), same * other.z()));
        }

        private double on(final double one, final double other) {
            return one + (other - one) * blend;
        }

        private Vec3 vec(final Spot spot) {
            return new Vec3(spot.across() * CM, spot.up() * CM, spot.along() * CM);
        }
    }

    /** Which way it heads over the map, in degrees as a compass goes. */
    double heading() {
        final Spot ahead = turned.turned(new Spot(0, 0, 1));
        return Math.toDegrees(Math.atan2(ahead.across(), ahead.along()));
    }
}
