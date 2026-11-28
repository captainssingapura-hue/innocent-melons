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
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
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
record Grouped(Roamer flying, Group group) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return new Led(flying.roaming(source, keeping, skies), group,
                new Bot(new Afoot.Said(System.getProperty("bench.bot", "man")).build()));
    }

    @Override
    public List<String> keys() {
        return flying.keys();
    }

    /**
     * The flight, and its group drawn with it.
     *
     * @param flown the flight
     * @param group the group behind it
     * @param bot   the figure each follower is drawn as
     */
    private record Led(Roaming flown, Group group, Bot bot) implements Roaming {

        /** How hard a follower's jets are drawn working. */
        private static final double THRUST = 0.5;

        @Override
        public void inTheWay(final Obstacles blocks) {
            flown.inTheWay(blocks);
        }

        @Override
        public double stepped(final double seconds) {
            final double blend = flown.stepped(seconds);
            flown.motion().ifPresent(motion -> group.led(new Vec3(motion.at().across(), motion.at().up(),
                    motion.at().along()), flown.yaw(1)));
            return blend;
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
            final List<Courier.Placed> figures = new ArrayList<>(flown.figures(blend));
            for (final Vec3 feet : group.followers()) {
                // a body flying where the follower is, the engine's way up, for its gait to hold itself as it would
                final Body body = Body.standing(new com.example.fxsuite.avatar.sim.Vec3(feet.x(), -feet.y(),
                        feet.z()), group.yaw()).toggledFlight();
                figures.addAll(bot.placed(body, THRUST, Gait.of(new Avatar(body, false), group.yaw(), 0)));
            }
            return figures;
        }

        @Override
        public void heard(final Hearing hearing, final double blend) {
            flown.heard(hearing, blend);
        }
    }
}
