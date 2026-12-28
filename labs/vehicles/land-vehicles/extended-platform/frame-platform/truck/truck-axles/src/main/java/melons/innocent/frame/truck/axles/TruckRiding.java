package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.SharedAir;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.axles.TwinWheels;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's frame on its axles as these go up and down and their wheels turn: where all that goes with them is, how
 * hard their springs push back, and what goes round. How far each axle's wheels are up is always said from the front.
 *
 * @param truck the frame on its axles
 */
public record TruckRiding(RollingTruck truck) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final List<String> SIDES = List.of("right ", "left ");
    /** What turns with a front wheel, and with a pair of driven ones: not their tyres, as round one way as another. */
    private static final List<String> FRONT = List.of("front hub", "front brake disc", "front wheel");
    private static final List<String> DRIVEN = List.of(TwinEnds.HUB, TwinEnds.DISC, TwinWheels.INNER, TwinWheels.OUTER,
            TwinEnds.SHAFT);

    /** What its axles are called, from the front: what a wheel's name begins with after its side. */
    public List<String> axles() {
        final List<String> all = new ArrayList<>(List.of("front"));
        driven().forEach(by -> all.add(by.called().trim()));
        return all;
    }

    /** Where the middle of each axle's right wheel is, or of its two. */
    public List<Vec3> middles() {
        final List<Vec3> all = new ArrayList<>(List.of(front().wheel()));
        driven().forEach(by -> all.add(by.between()));
        return all;
    }

    /** Where all of its axles has got to, but for the shaft between the driven ones, each {@code lifted} so. */
    public Posture posed(final List<Lifted> lifted) {
        Posture all = new SteerPosed(front()).at(lifted.getFirst().left(), lifted.getFirst().right(), 0);
        final List<TandemPoints> driven = driven();
        for (int k = 0; k < driven.size(); k++) {
            all = all.with(new TandemPosed(driven.get(k)).at(lifted.get(k + 1).left(), lifted.get(k + 1).right()));
        }
        return all;
    }

    /** Its front wheels turned, as it stands. */
    public TruckSteered steered() {
        return new TruckSteered(front());
    }

    /** What the propeller shaft from the gearbox is bolted to, the axles {@code lifted} so. */
    public Flange flange(final List<Lifted> lifted) {
        final Moved here = moved(driven().getFirst(), lifted.get(1));
        final Flange standing = truck.flange();
        return new Flange(here.of(standing.at()), here.turned(standing.way()));
    }

    /**
     * The shaft from the first driven axle to the second, where there are two, the axles {@code lifted} so and it
     * turned {@code turn} radians as a screw going from the one to the other is.
     */
    public Posture between(final List<Lifted> lifted, final double turn) {
        final List<TandemPoints> driven = driven();
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        if (driven.size() > 1) {
            all.put(TandemRear.BETWEEN, new TandemPosed(driven.getFirst()).between(driven.getLast(),
                    moved(driven.getFirst(), lifted.get(1)), moved(driven.getLast(), lifted.get(2)), turn));
        }
        return new Posture(all);
    }

    /** How hard the front springs push back, each wheel pushed down with {@code standing} newtons as it stands. */
    public Springing frontSprings(final double standing) {
        return new SteerSpringing(front(), standing);
    }

    /** What driven axle {@code k}, the first of them nought, does to its wheels apart from its air. */
    public Springing drivenSprings(final int k) {
        return new TandemSpringing(driven().get(k));
    }

    /** The air they stand on, each of their wheels pushed down with {@code standing} newtons as it stands. */
    public SharedAir air(final double standing) {
        final List<TandemPoints> driven = driven();
        return new TandemAir(driven.getFirst(), driven.size(), standing);
    }

    /** How hard pressed that air is, in bar, each of their wheels pushed down with {@code newtons} by it. */
    public double pressure(final double newtons) {
        return new TandemAir(driven().getFirst(), driven().size(), newtons).pressure(newtons);
    }

    /**
     * What turns in its axles, where it stands: with the propeller {@code shaft}, or with a wheel, that called as it is
     * itself: "right front wheel", "left first rear wheel".
     */
    public List<Spinning> turning(final String shaft) {
        final List<Spinning> all = new ArrayList<>();
        final Vec3 wheel = front().wheel();
        for (final String side : SIDES) {
            final Hinge at = hinge(side, wheel);
            FRONT.forEach(name -> all.add(new Spinning(side + name, at, side + "front wheel", 1)));
        }
        for (final TandemPoints by : driven()) {
            all.addAll(new TandemRear(by).geared(shaft));
            for (final String side : SIDES) {
                final Hinge at = hinge(side, by.between());
                DRIVEN.forEach(name -> all.add(new Spinning(side + by.called() + name, at, side + by.called() + "wheel",
                        1)));
            }
        }
        return all;
    }

    private Hinge hinge(final String side, final Vec3 right) {
        return new Hinge("right ".equals(side) ? right : new Vec3(-right.x(), right.y(), right.z()), ACROSS);
    }

    private Moved moved(final TandemPoints points, final Lifted lifted) {
        return new TandemTravel(points).at(lifted.left(), lifted.right()).axle();
    }

    private SteerPoints front() {
        return new SteerPoints(truck.frame());
    }

    private List<TandemPoints> driven() {
        return truck.frame().rear().stream().map(by -> new TandemPoints(truck.frame(), by)).toList();
    }
}
