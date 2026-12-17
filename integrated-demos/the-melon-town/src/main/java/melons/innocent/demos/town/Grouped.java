package melons.innocent.demos.town;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.avatar.look.Gait;
import com.example.fxsuite.avatar.sim.Avatar;
import com.example.fxsuite.avatar.sim.Body;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Motion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A flight with a group behind it: the flight is flown as it is, and after each of its steppings the group is told
 * where its lead now is, and every follower is drawn flying where it has come to.
 *
 * @param flying the flight
 * @param group  the group behind it
 */
record Grouped(Flying flying, Group group) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return new Led(flying.flown(source, keeping, skies), group,
                new Bot(new Afoot.Said(System.getProperty("bench.bot", "man")).build()));
    }

    @Override
    public List<String> keys() {
        final List<String> keys = new ArrayList<>(flying.keys());
        keys.add("  F: its jets on and off; off in the air, it falls");
        keys.add("  Ctrl down onto ground, road or floor: it lands and walks (Shift: at a walk)");
        keys.add("  Space, on its feet: a jump; let go at once a hop, held to gather a full one");
        return keys;
    }

    /**
     * The flight, and its group drawn with it.
     *
     * @param flown the flight
     * @param group the group behind it
     * @param bot   the figure each follower is drawn as
     */
    private record Led(Flown flown, Group group, Bot bot) implements Roaming {

        /** How hard a follower's jets are drawn working. */
        private static final double THRUST = 0.5;


        @Override
        public void inTheWay(final Obstacles blocks) {
            flown.inTheWay(blocks);
        }

        @Override
        public double stepped(final double seconds) {
            flown.sized(group.scale());
            final double blend = flown.stepped(seconds);
            flown.motion().ifPresent(motion -> group.led(new Vec3(motion.at().across(), motion.at().up(),
                    motion.at().along()), flown.yaw(1)));
            return blend;
        }

        @Override
        public void carried(final Carried by) {
            flown.carried(by);
        }

        @Override
        public boolean over() {
            return flown.over();
        }

        @Override
        public boolean ends() {
            return flown.ends();
        }

        @Override
        public double seconds() {
            return flown.seconds();
        }

        @Override
        public Vec3 head(final double blend) {
            return flown.head(blend);
        }

        @Override
        public double yaw(final double blend) {
            return flown.yaw(blend);
        }

        @Override
        public Camera camera(final double blend) {
            return flown.camera(blend);
        }

        @Override
        public Vec3 foot(final double blend) {
            return flown.foot(blend);
        }

        @Override
        public Optional<Motion> motion() {
            return flown.motion();
        }

        @Override
        public List<Courier.Placed> figures(final double blend) {
            return with(flown.figures(blend));
        }

        @Override
        public List<Courier.Placed> seen(final double blend) {
            return with(flown.seen(blend));
        }

        @Override
        public void steadied(final boolean steady) {
            flown.steadied(steady);
        }

        /** {@code lead}, the parts of the one flown, and every follower flying where it has come to. */
        private List<Courier.Placed> with(final List<Courier.Placed> lead) {
            final List<Courier.Placed> figures = new ArrayList<>(lead);
            for (final Vec3 feet : group.followers()) {
                // a body flying where the follower is, turned the way up the engine has it, for its gait to hold it
                final Body body = Body.standing(new com.example.fxsuite.avatar.sim.Vec3(feet.x(), -feet.y(),
                        feet.z()), group.yaw()).toggledFlight();
                figures.addAll(sized(bot.placed(body, THRUST, Gait.of(new Avatar(body, false), group.yaw(), 0)),
                        feet));
            }
            return figures;
        }

        /** {@code parts} made as big as the group's figures are, about {@code feet}, which stay where they are. */
        private List<Courier.Placed> sized(final List<Courier.Placed> parts, final Vec3 feet) {
            if (group.scale() == 1) {
                return parts;
            }
            final Mat4 about = new Mat4(feet).times(new Sized(group.scale()).matrix())
                    .times(new Mat4(feet.times(-1)));
            return parts.stream().map(part -> new Courier.Placed(part.tone(), about.times(part.stands()),
                    part.round(), part.tint())).toList();
        }

        @Override
        public void heard(final Hearing hearing, final double blend) {
            flown.heard(hearing, blend);
        }
    }
}
