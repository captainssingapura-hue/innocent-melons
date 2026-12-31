package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.Optional;

/**
 * A free camera to look round a place with: a point flown about as the flying-only engine flies, with nothing
 * drawn there, and the camera on it as the chase camera is, swung round it, tilted and brought nearer or further.
 * Brought right in by the wheel, the camera is where the point is. It is kept half a metre over the ground and meets
 * nothing; no engine of the game is attached to it. It starts so far across and along, turned so far round and so
 * high as {@code first} says, in metres and degrees, unless {@code -Dbench.at=} says otherwise.
 *
 * @param first where it starts: across, along, round, how high, as {@code "x,z,yaw,height"}
 */
public record Roving(String first) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final Below flat = (x, z) -> 0;
        return new Roved(new Flying(flat, first).roaming(source, keeping, skies));
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, a free camera, nothing attached:",
                "  mouse: turn, and look up or down (Esc stops the game and lets it go)", "  W, S: ahead and back",
                        "  A, D: sideways",
                "  Space: climb; Ctrl: sink", "  Shift: a quarter speed",
                "  Shift with Up or Down: twice or half as fast (80 cm to 100 m a second)",
                "  Q, E: swing the view round; C: back behind", "  scroll: nearer to or further from where it flies",
                "  -Dbench.at=x,z,yaw,height in metres and degrees says where it starts");
    }

    /**
     * The flight with nothing drawn where it flies: every question but what is drawn handed to it.
     *
     * @param flown the flight
     */
    private record Roved(Roaming flown) implements Roaming {

        @Override
        public void inTheWay(final Obstacles blocks) {
            flown.inTheWay(blocks);
        }

        @Override
        public double stepped(final double seconds) {
            return flown.stepped(seconds);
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
        public List<Courier.Placed> figures(final double blend) {
            return List.of();
        }

        @Override
        public void heard(final Hearing hearing, final double blend) {
            // nothing to hear: there is nobody there
        }
    }
}
