package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;

import java.util.ArrayList;
import java.util.List;

/**
 * A rider sat for a ride, where it cannot be sat afresh at every frame: sat once for each of so many turns of the bars
 * from full lock one way to full lock the other, evenly apart, and between them held as far between the two nearest
 * as the bars are, each joint turned so far from the one to the other. In the motorcycle's own frame how a rider sits
 * goes by the bars alone: leaning the motorcycle carries its rider along, and asks nothing new of how it sits.
 */
public final class Turnings {

    private final BikeRidden bike;
    private final Seating seating;
    private final double under;
    private final double apart;
    private final List<Sitting> sat;

    /**
     * A figure {@code tall} cm tall, in footwear {@code under} cm deep under its feet, seated on {@code bike} by
     * {@code seated} for every turn of the bars from full lock to full lock, no further than {@code apart} degrees
     * from the next.
     */
    public Turnings(final BikeRidden bike, final Seated seated, final double tall, final double under,
                    final double apart) {
        this.bike = bike;
        this.under = under;
        this.seating = new Seating(bike.places(0).seat(), tall);
        final int spans = (int) Math.ceil(2 * bike.lock() / apart);
        this.apart = 2 * bike.lock() / spans;
        final Sitting[] each = new Sitting[spans + 1];
        final int middle = spans / 2;
        each[middle] = seated.sat(seating, bike.places(-bike.lock() + middle * this.apart), under);
        for (int s = middle - 1; s >= 0; s--) {
            each[s] = seated.resat(each[s + 1], seating, bike.places(-bike.lock() + s * this.apart), under);
        }
        for (int s = middle + 1; s <= spans; s++) {
            each[s] = seated.resat(each[s - 1], seating, bike.places(-bike.lock() + s * this.apart), under);
        }
        this.sat = List.of(each);
    }

    /** What puts the rider on the seat, as large as it stands. */
    public Seating seating() {
        return seating;
    }

    /** How it sits at each of the turns it was sat at, full lock one way first. */
    public List<Sitting> sat() {
        return sat;
    }

    /** How it holds itself, the bars turned {@code bars} degrees: as far between the two nearest as the bars are. */
    public Pose posed(final double bars) {
        final double at = (Math.clamp(bars, -bike.lock(), bike.lock()) + bike.lock()) / apart;
        final int below = Math.min((int) Math.floor(at), sat.size() - 2);
        final double share = at - below;
        final Pose from = sat.get(below).pose();
        final Pose to = sat.get(below + 1).pose();
        Pose p = from;
        for (final Part part : Part.values()) {
            for (final Dof dof : part.dofs()) {
                final double a = from.get(part, dof);
                final double b = to.get(part, dof);
                if (a != b) {
                    p = p.with(part, dof, a + (b - a) * share);
                }
            }
        }
        return p;
    }

    /** Its body as it sits, the bars turned {@code bars} degrees, in its own frame, where it sits at nought. */
    public Rig rig(final double bars) {
        return seating.rig(posed(bars));
    }

    /**
     * How far each reach is missed, the bars turned {@code bars} degrees, held so: in the world's centimetres, each
     * hand's two points first, then the right foot's and the left's, as {@link Sitting#misses} has them.
     */
    public List<Double> missed(final double bars) {
        final Goals goals = new Goals();
        final List<Goals.Goal> asked = goals.of(seating, bike.places(bars), under);
        return goals.reached(asked, rig(bars), seating);
    }
}
