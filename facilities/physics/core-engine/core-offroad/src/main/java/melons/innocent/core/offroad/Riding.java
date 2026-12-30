package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Leaning;

import java.util.List;

/**
 * Whoever rides a vehicle on wheels in one line, which nothing else keeps up. Going, it is kept up by its steering
 * alone, as any motorcycle is: turned to where it leans it comes up again, and to lean it one way it is first turned
 * the other. Slow, its rider's feet hold it, as hard as feet can. What is asked is a bend, and its rider leans it as
 * far as that bend needs, and no further than its tyres hold and it is clear of the ground.
 *
 * <p>It is a body as free as any, so all this may not be enough: then it falls, and its rider lets go of it.
 *
 * @param build   the vehicle
 * @param leaning how quickly its rider leans it, and how far
 * @param pull    how hard the world pulls, in metres a second each second
 */
record Riding(Build build, Leaning leaning, double pull) {

    /**
     * Slower than the one it is steered as any vehicle is, faster than the other by its balance, in metres a
     * second.
     */
    private static final double SLOW = 1;
    private static final double BALANCED = 2.5;
    /** Slower than the one its rider's feet are down, faster than the other they are up. */
    private static final double DOWN = 2;
    private static final double UP = 6;
    /** How far aside its rider's weight is put on their feet standing, and off its seat at speed, in metres. */
    private static final double FEET = 0.35;
    private static final double SEAT = 0.03;
    /** How much its rider goes by of what its tyres would hold, and of how far it may lean. */
    private static final double SURE = 0.7;
    private static final double CLEAR = 0.95;
    /** And of the bend it can be steered into: the rest is for coming up out of that again. */
    private static final double STEERED = 0.7;
    /** How fast its steering goes over at most, of its lock, a second: slow, and keeping it up. */
    private static final double STEERS = 2.6;
    private static final double QUICK = 12;
    /** How quickly its turning is brought to what its bend needs, a second. */
    private static final double TURNS = 8;
    /** Leant further than this, as its cosine, it is let go. */
    private static final double LOST = Math.cos(Math.toRadians(65));
    /** How much of what it carries standing a wheel is left with before its rider eases off, and how much is eased. */
    private static final double LIGHT = 0.25;
    private static final double LEAST = 0.05;
    /** How fast it is pushed back by its rider at the most, in metres a second. */
    private static final double BACK = 1.5;

    /** Which way it points over level ground, and to the right of that; how far it leans that way, and how fast. */
    private record Lie(Spot ahead, Spot right, double lean, double leaning, double speed, double turning) {
    }

    private Lie lie(final Body body) {
        final Spot up = new Spot(0, 1, 0);
        final Spot points = body.way(new Spot(0, 0, 1));
        final Spot ahead = new Spot(points.across(), 0, points.along()).unit();
        final Spot right = up.cross(ahead);
        final Spot over = body.way(up);
        return new Lie(ahead, right, Math.atan2(over.dot(right), over.up()), -body.spins().dot(ahead), body.goes().dot(
                ahead), body.spins().up());
    }

    /** Whether it has fallen, or stands on end, and nobody holds it. */
    boolean lost(final Body body) {
        return body.way(new Spot(0, 1, 0)).up() < LOST;
    }

    /**
     * What is left of {@code asked} by a rider who keeps both wheels down, asks no more of its tyres than its bend
     * leaves them, and lets go of what has fallen.
     */
    Asked eased(final Asked asked, final Body body, final List<Rolling> wheels) {
        if (lost(body)) {
            return new Asked();
        }
        final double back = body.goes().dot(body.way(new Spot(0, 0, 1)));
        final double bends = pull * Math.tan(lie(body).lean()) / Math.max(held(wheels), pull * LEAST);
        final double left = Math.sqrt(Math.max(LEAST, 1 - bends * bends));
        final double drive = asked.drive() < 0 ? asked.drive() * Math.clamp(BACK + back, 0, 1) : asked.drive() * left
                * down(wheels.getFirst());
        // no harder than its tyres would stop it, or neither would turn it any more
        final double brake = Math.min(asked.brake(), SURE * held(wheels) * left / stops());
        return new Asked(drive, brake * down(wheels.getLast()), asked.steer(), asked.handbrake());
    }

    /** How hard its brakes would stop it full on, in metres a second each second. */
    private double stops() {
        return build.corners().stream().mapToDouble(corner -> corner.braked() / corner.radius()).sum() / build.mass();
    }

    private double down(final Rolling wheel) {
        return Math.clamp(wheel.wheel().load() / (LIGHT * wheel.corner().usual()), LEAST, 1);
    }

    /** How far its steering is over a step of {@code seconds} on, of its lock, having been over {@code by}. */
    double steered(final Body body, final List<Rolling> wheels, final double by, final Asked asked,
                   final double seconds) {
        if (lost(body)) {
            return by;
        }
        final Lie lie = lie(body);
        final double going = Math.clamp((lie.speed() - SLOW) / (BALANCED - SLOW), 0, 1);
        final double lock = build.lock();
        final double balanced = going > 0 ? turned(body, wheels, lie, asked) / lock : 0;
        final double to = Math.clamp((1 - going) * asked.steer() + going * balanced, -1, 1);
        final double most = (STEERS + (QUICK - STEERS) * going) * seconds;
        return by + Math.clamp(to - by, -most, most);
    }

    /** How fast its leaning is to gather, for it to come to what is asked. */
    private double gathers(final Lie lie, final List<Rolling> wheels, final Asked asked) {
        final double bend = lie.speed() * Math.abs(lie.speed()) * Math.tan(asked.steer() * build.lock()) / build
                .wheelbase();
        final double tightest = lie.speed() * lie.speed() * Math.tan(build.lock()) / build.wheelbase();
        final double most = Math.min(Math.min(SURE * held(wheels), STEERED * tightest), pull * Math.tan(CLEAR * leaning
                .most()));
        final double to = Math.atan(Math.clamp(bend, -most, most) / pull);
        final double quick = leaning.quick() / (1 + Math.abs(lie.speed()) / leaning.halved());
        // gently where its tyres hold little, or it could not be caught again
        final double fastest = leaning.fastest() * Math.min(1, held(wheels) / pull);
        final double rate = Math.clamp(quick / (2 * leaning.damped()) * (to - lie.lean()), -fastest, fastest);
        // however slowly it is leant, it is caught as quickly as its rider can
        return 2 * leaning.damped() * leaning.quick() * (rate - lie.leaning());
    }

    /** How hard its tyres hold it, in metres a second each second, on the worse of what they are on. */
    private double held(final List<Rolling> wheels) {
        return build.grip() * pull * wheels.stream().mapToDouble(wheel -> wheel.wheel().hold().grip()).min().orElse(0);
    }

    /** How high its middle would be over the ground, were it a weight on a stick that leans as slowly as it does. */
    private double stick() {
        final double high = build.middle().up();
        return high + build.turning().along() / (build.mass() * high);
    }

    /**
     * How far its front wheel is turned for it to be pushed across as its balance asks: as that wheel already goes,
     * and askew to that by as much as makes its tyre push so hard.
     */
    private double turned(final Body body, final List<Rolling> wheels, final Lie lie, final Asked asked) {
        final double most = CLEAR * held(wheels);
        final double across = Math.clamp(pull * Math.tan(lie.lean()) - stick() * gathers(lie, wheels, asked) / Math.cos(
                lie.lean()), -most, most);
        final Rolling front = wheels.getFirst();
        final double before = front.corner().at().along();
        final double share = 1 - before / build.wheelbase();
        // along the ground, which may fall to one side: there it is held from sliding down as well
        final Spot out = front.faces();
        final Spot beside = lie.right().minus(out.times(lie.right().dot(out))).unit();
        final double push = share * build.mass() * (across * lie.right().dot(beside) + pull * beside.up()) + TURNS
                * build.turning().up() / before * (across / lie.speed() - lie.turning());
        final Spot goes = body.goes(body.out(front.at().minus(new Spot(0, front.corner().radius(), 0))));
        final double way = Math.atan2(goes.dot(lie.right()), goes.dot(lie.ahead()));
        // its fork leans with it, so what it is turned by comes to more on the ground
        return Math.atan(Math.tan(way + Math.asin(front.askew(push))) * Math.cos(lie.lean()));
    }

    /** Held up by its rider's feet, slow, and a little by where they sit, going: while anything of it stands. */
    void propped(final Body body, final List<Rolling> wheels, final Asked asked) {
        if (lost(body) || wheels.stream().noneMatch(wheel -> wheel.wheel().stands())) {
            return;
        }
        final Lie lie = lie(body);
        final double going = Math.clamp((Math.abs(lie.speed()) - DOWN) / (UP - DOWN), 0, 1);
        final double most = (FEET + (SEAT - FEET) * going) * build.mass() * pull;
        final double high = build.middle().up();
        final double needs = build.mass() * high * (stick() * gathers(lie, wheels, asked) - pull * Math.sin(lie.lean())
                + lie.speed() * lie.turning() * Math.cos(lie.lean()));
        body.wrung(lie.ahead().times(-Math.clamp(needs, -most, most)));
    }
}
