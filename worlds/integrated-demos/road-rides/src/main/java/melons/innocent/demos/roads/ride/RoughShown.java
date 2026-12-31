package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.flying.Controls;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.flying.Rolls;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.free.Moves;
import melons.innocent.vehicles.mocks.Cargo;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.core.vehicles.Blown;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Hung;
import melons.innocent.core.vehicles.Folds;
import melons.innocent.core.vehicles.Leg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A car off the road as it is drawn at a moment, between its last two steps.
 *
 * @param at     where its own nought is, under its front axle, in centimetres
 * @param middle where its middle of mass is
 * @param turned how it is turned
 * @param wheels each of its wheels
 * @param steer  how far its front wheels are turned, in degrees to the right
 * @param behind what it draws, if it draws anything
 * @param fans   its rotors, if it flies
 * @param slung  what is on its hook, or was let go by it
 */
record RoughShown(Vec3 at, Vec3 middle, Turn turned, List<Of> wheels, double steer, Optional<RoughShown> behind,
                  List<Fanned> fans, Optional<Loaded.Shown> slung) {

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

    /**
     * A rotor made fast to it.
     *
     * @param hub   where its middle is, from the aircraft's own nought, in centimetres
     * @param faces which way it faces, one long, as the aircraft has it
     * @param round how far round that it is, to the right as it is more
     * @param reach how long its blades are, in centimetres
     * @param on    what it goes round with besides, if it is on anything that turns: a pod, or a leg that folds
     * @param up    how much higher it is, before it goes round with that
     */
    record Fanned(Vec3 hub, Spot faces, double round, double reach, Optional<Fanned> on, double up) {

        /** One that stays as high. */
        Fanned(final Vec3 hub, final Spot faces, final double round, final double reach, final Optional<Fanned> on) {
            this(hub, faces, round, reach, on, 0);
        }

        /** One made fast to the aircraft itself. */
        Fanned(final Vec3 hub, final Spot faces, final double round, final double reach) {
            this(hub, faces, round, reach, Optional.empty());
        }
    }

    /** One with none of those. */
    RoughShown(final Vec3 at, final Vec3 middle, final Turn turned, final List<Of> wheels, final double steer,
               final Optional<RoughShown> behind) {
        this(at, middle, turned, wheels, steer, behind, List.of(), Optional.empty());
    }

    /** An aircraft {@code blend} of the way on from {@code before} to {@code now}, with what is {@code hung} to it,
     * and what
     * is {@code let} down. */
    record Aired(Flight before, Flight now, List<Hung> hung, List<Fanned> let, double blend) {

        /** How far from its hub a propeller that swivels about that is seen to, in metres. */
        private static final double ASIDE = 0.2;

        RoughShown shown() {
            final Blend on = new Blend(blend);
            final Turn turned = on.turned(before.moves().turned(), now.moves().turned());
            final Spot middle = before.moves().at().plus(now.moves().at().minus(before.moves().at()).times(blend));
            final List<Fanned> fans = new ArrayList<>(let);
            for (int k = 0; k < now.spins().size(); k++) {
                final Optional<Fanned> pod = pod(k, on);
                final Fan fan = standing(k);
                fans.add(new Fanned(on.vec(fan.at().plus(now.craft().middle())), fan.faces(), fan.way() *
                        on.on(before.spins().get(k) .round(), now.spins().get(k).round()), fan
                                .reach() * CM, pod));
                pod.ifPresent(fans::add);
            }
            hung.forEach(one -> fans.add(new Fanned(on.vec(one.at()), one.about(), on.on(turned(one, before.controls()),
                    turned(one, now.controls())), 0)));
            fans.addAll(folding(on));
            return new RoughShown(on.vec(middle.minus(turned.turned(now.craft().middle()))), on.vec(middle), turned,
                    wheels(on), steered(on), Optional.empty(), fans, now.slung()
                            .flatMap(one -> slung(one, on, on.vec(middle.plus(turned.turned(one.hook()))))));
        }

        /** Those of its legs that fold, as far as they are, and the wheels of each, pressed in, steered and rolled. */
        private List<Fanned> folding(final Blend on) {
            final double up = 1 - on.on(before.controls().legs(), now.controls().legs());
            final List<Fanned> all = new ArrayList<>();
            for (int k = 0; k < now.craft().legs().size(); k++) {
                final Leg leg = now.craft().legs().get(k).leg();
                if (leg.folds().isPresent()) {
                    final Folds folds = leg.folds().orElseThrow();
                    final Fanned hinge = new Fanned(on.vec(folds.hinge().plus(now.craft().middle())), folds.about(), up
                            * folds.round(), 0);
                    final Rolls one = before.rolls().get(k);
                    final Rolls other = now.rolls().get(k);
                    final Vec3 hub = on.vec(leg.at().plus(now.craft().middle()));
                    all.add(hinge);
                    all.add(new Fanned(hub, new Spot(1, 0, 0), on.on(one.round(), other.round()), 0, Optional.of(new
                            Fanned(hub, new Spot(0, 1, 0), on.on(one.steered(), other.steered()), 0, Optional.of(
                                    hinge))), (on.on(one.in(), other.in()) - leg.stands()) * CM));
                }
            }
            return all;
        }

        /** Its {@code k}th rotor as it is drawn: one on a pod, as that stands up, and an airship's ahead. */
        private Fan standing(final int k) {
            return switch (now.craft().by()) {
                case MovedBy.Swivelled by -> (k == 0 ? by.left() : by.right()).fan();
                case MovedBy.Floating by -> by.ahead().get(k).fan();
                default -> now.craft().fans().get(k);
            };
        }

        /** What leans the rotor over it that the air turns: about its hub, as the stick has it. */
        private Fanned leant(final Blown one, final Blend on) {
            final Turn leant = on.turned(one.leant(before.controls().pitch(), before.controls().roll()), one.leant(now
                    .controls().pitch(), now.controls().roll()));
            final Spot about = new Spot(leant.x(), leant.y(), leant.z());
            return new Fanned(on.vec(one.fan().at().plus(now.craft().middle())), about.unit(), 2 * Math.atan2(about
                    .length(), leant.w()), 0);
        }

        /** The pod that one is on, if it is on any: turned ahead from standing up, about the way across. */
        private Optional<Fanned> pod(final int k, final Blend on) {
            if (now.craft().by() instanceof MovedBy.Winged by) {
                return by.blown().filter(one -> k == by.propellers().size()).map(one -> leant(one, on));
            }
            if (now.craft().by() instanceof MovedBy.Floating by && before.craft().by() instanceof MovedBy.Floating was
                    && k < by.swivels()) {
                // about its own hub, so about any place on the line across through that: a little to one side
                final Spot hub = standing(k).at().plus(new Spot(standing(k).at().across() > 0 ? -ASIDE : ASIDE, 0, 0));
                return Optional.of(new Fanned(on.vec(hub.plus(now.craft().middle())), new Spot(1, 0, 0), -on.on(was.up(
                        k), by.up(k)), 0));
            }
            return now.craft().by() instanceof MovedBy.Swivelled by && before.craft().by() instanceof MovedBy.Swivelled
                    was ? Optional.of(new Fanned(on.vec(new Spot(standing(k).at().across(), by.pivot().up(), by.pivot()
                            .along()).plus(now.craft().middle())), new Spot(1, 0, 0), Math.PI / 2 - on.on(was.up(), by
                                    .up()), 0)) : Optional.empty();
        }

        /** What hangs from it, or lies where it was let go. */
        private Optional<Loaded.Shown> slung(final Slung one, final Blend on, final Vec3 hook) {
            final Moves was = before.slung().filter(other -> other.load().mass() == one.load().mass()).orElse(one)
                    .moves();
            final Spot at = was.at().plus(one.moves().at().minus(was.at()).times(blend));
            return Arrays.stream(Cargo.values()).filter(cargo -> new Loaded(cargo).is(one)).findFirst().map(cargo -> new
                    Loaded.Shown(cargo, one.load().ring(), on.vec(at), on.turned(was.turned(), one.moves().turned()),
                            hook, one.rope(), one.on()));
        }

        /** Its wheels, each as far up as its leg is pressed in beyond how it stands. */
        private List<Of> wheels(final Blend on) {
            final List<Of> wheels = new ArrayList<>();
            for (int k = 0; k < now.rolls().size(); k++) {
                final Leg leg = now.craft().legs().get(k).leg();
                final Rolls one = before.rolls().get(k);
                final Rolls other = now.rolls().get(k);
                wheels.add(new Of(on.vec(leg.at().plus(now.craft().middle())), (on.on(one.in(), other.in()) - leg
                        .stands()) * CM, on.on(one.round(), other.round()) * leg.radius() * CM));
            }
            return wheels;
        }

        private double steered(final Blend on) {
            return Math.toDegrees(on.on(steered(before), steered(now)));
        }

        /** How far those of its wheels that are steered are, one with another. */
        private double steered(final Flight one) {
            return IntStream.range(0, one.rolls().size()).filter(k -> one.craft().legs().get(k).leg().steers())
                    .mapToDouble(k -> one.rolls().get(k).steered()).average().orElse(0);
        }

        /** How far something is turned to lift more, its control as {@code controls} have it. */
        private double turned(final Hung one, final Controls controls) {
            return one.hinge().turned(switch (one.hinge().by()) {
                case FLAPS -> controls.flaps();
                case ROLL -> -one.side() * controls.roll();
                case PITCH -> -controls.pitch();
                case YAW -> -controls.yaw();
                case SPOILS -> -controls.spoils();
            });
        }
    }

    /** So much of the way from one step to the next, in its amounts, its spots and its turnings. */
    private record Blend(double far) {

        /** Between two turnings a tick apart: along the straight line between them, which is as good as round. */
        private Turn turned(final Turn one, final Turn other) {
            final double same = Math.signum(one.w() * other.w() + one.x() * other.x() + one.y() * other.y() + one.z()
                    * other.z());
            return new Turn(on(one.w(), same * other.w()), on(one.x(), same * other.x()), on(one.y(), same * other
                    .y()), on(one.z(), same * other.z()));
        }

        private double on(final double one, final double other) {
            return one + (other - one) * far;
        }

        private Vec3 vec(final Spot spot) {
            return new Vec3(spot.across() * CM, spot.up() * CM, spot.along() * CM);
        }
    }

    /** It {@code blend} of the way on from {@code before} to {@code now}. */
    static final class Between {

        private final Rough before;
        private final Rough now;
        private final Blend far;
        private final double blend;

        Between(final Rough before, final Rough now, final double blend) {
            this.before = before;
            this.now = now;
            this.blend = blend;
            this.far = new Blend(blend);
        }

        RoughShown shown() {
            final Turn turned = far.turned(before.moves().turned(), now.moves().turned());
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
                            Between(one.it(), other.it(), blend).shown())));
        }

        private double on(final double one, final double other) {
            return far.on(one, other);
        }

        private Vec3 vec(final Spot spot) {
            return far.vec(spot);
        }
    }

    /** How far its nose is up, in degrees. */
    double nose() {
        return Math.toDegrees(Math.asin(Math.clamp(turned.turned(new Spot(0, 0, 1)).up(), -1, 1)));
    }

    /** Which way it heads over the map, in degrees as a compass goes. */
    double heading() {
        final Spot ahead = turned.turned(new Spot(0, 0, 1));
        return Math.toDegrees(Math.atan2(ahead.across(), ahead.along()));
    }
}
