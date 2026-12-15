package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Steps that keep a figure going along a lane. Along one that is straight it keeps on ahead and never turns, whatever
 * becomes of it. Along one that turns it faces the next of the lane's spots until it is by it, and at a sharp turn
 * stands for half a second first, as whoever came to a plank would; such a lane is gone along at a walk.
 */
final class Steered implements Source {

    private static final int SETTLING = 36;
    private static final int STANDING = 60;
    private static final double SHARP = 30;
    private static final double BY = 12;
    private static final double TURNS = 6;

    private final Lane lane;
    private final boolean running;
    private final long steps;
    private double yaw;
    private int leg;
    private int standing = SETTLING;
    private Vec3 feet;

    Steered(final Lane lane, final boolean running, final double size) {
        this.lane = lane;
        this.running = running && !sharp(lane);
        this.yaw = lane.yaw();
        this.feet = new Vec3(lane.start().across(), lane.start().up(), lane.start().along());
        // time enough to go along it twice at its pace, and to climb what is in it at every tread
        this.steps = Math.round(120 * (2 * lane.far() / ((this.running ? 760 : 320) * size) + 8));
    }

    private boolean sharp(final Lane along) {
        for (int at = 0; at + 2 < along.by().size(); at++) {
            if (Math.abs(off(along.heading(at), along.heading(at + 1))) > SHARP) {
                return true;
            }
        }
        return false;
    }

    /** How far round it is from one heading to another, the short way. */
    private double off(final double from, final double to) {
        return ((to - from) % 360 + 540) % 360 - 180;
    }

    /** Told where the figure's feet are. */
    void at(final Vec3 now) {
        feet = now;
    }

    @Override
    public Step step(final long step, final int left) {
        double turn = 0;
        if (lane.by().size() > 2) {
            while (leg + 2 < lane.by().size() && passed()) {
                leg++;
                standing = Math.abs(off(lane.heading(leg - 1), lane.heading(leg))) > SHARP ? STANDING : standing;
            }
            final double x = lane.by().get(leg + 1).across() - feet.x();
            final double z = lane.by().get(leg + 1).along() - feet.z();
            turn = Math.clamp(off(yaw, Math.toDegrees(Math.atan2(x, z))), -TURNS, TURNS);
            yaw += turn;
        }
        final List<String> held = new ArrayList<>();
        if (standing > 0) {
            standing--;
        } else {
            held.add("W");
        }
        if (!running) {
            held.add("SHIFT");
        }
        return new Step(Set.copyOf(held), List.of(), turn, 0, false, 0, 0, false);
    }

    /** Whether the figure is by the next of the lane's spots, or has gone past it. */
    private boolean passed() {
        final double x = feet.x() - lane.by().get(leg + 1).across();
        final double z = feet.z() - lane.by().get(leg + 1).along();
        final double way = Math.toRadians(lane.heading(leg));
        return Math.hypot(x, z) < BY || x * Math.sin(way) + z * Math.cos(way) >= 0;
    }

    @Override
    public boolean over(final long taken) {
        return taken >= steps;
    }

    @Override
    public long length() {
        return steps;
    }

    @Override
    public boolean ends() {
        return true;
    }
}
