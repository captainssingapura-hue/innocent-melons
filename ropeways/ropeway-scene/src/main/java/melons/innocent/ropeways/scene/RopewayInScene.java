package melons.innocent.ropeways.scene;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.working.Furnished;
import melons.innocent.core.working.Rest;
import melons.innocent.ropeways.carriers.Seat;
import com.example.fxsuite.existence.Things;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.machine.Timetable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * A ropeway in the scene. Every carrier is a thing of its own at the scene's top, hung on nothing the scene knows of,
 * since the rope is no thing: its solids are the carrier's own, and its bounds no more than itself, so the scene's
 * index finds it where it is. Where it is, is a pure function of how long the ropeway has run: {@link #at} sets each
 * carrier that is near anybody there, and whoever is attached to one goes with it as with anything they stand on. A
 * carrier waits for nobody: what it comes against is not looked for.
 *
 * <p>The carriers are not parts moved by the core's machinery, though the loop is the core's own freedom to follow a
 * course: as parts, each one's bounds are the whole loop's, and every carrier was then looked at for every other each
 * tick, 10 to 20 ms for forty.
 *
 * @param named    what the ropeway is called, which its carriers' names begin with
 * @param ropeway  the ropeway
 * @param course   its loop, worked out once
 * @param timetable its timetable, once
 * @param reckoned its timetable reckoned, once
 * @param along    its loop reckoned for finding a place on it quickly, once
 */
public record RopewayInScene(String named, Ropeway ropeway, Freedom.Follows course, Timetable timetable,
                             Timetable.Reckoned reckoned, Along along) {

    /** The ropeway called {@code named} in a scene. */
    public RopewayInScene(final String named, final Ropeway ropeway) {
        this(named, ropeway, ropeway.course());
    }

    private RopewayInScene(final String named, final Ropeway ropeway, final Freedom.Follows course) {
        this(named, ropeway, course, ropeway.timetable(), new Along(course));
    }

    private RopewayInScene(final String named, final Ropeway ropeway, final Freedom.Follows course,
                           final Timetable timetable, final Along along) {
        this(named, ropeway, course, timetable, timetable.reckoned(), along);
    }

    /** What a carrier is called: "the lift, carrier 7". */
    public String carrier(final int number) {
        return named + ", carrier " + (number + 1);
    }

    /** Where a carrier is in the scene. */
    public Path path(final int number) {
        return new Path(carrier(number));
    }

    /** How many carriers it has. */
    public int carriers() {
        return reckoned.carriers();
    }

    /** How a carrier lies where the loop begins: its grip on the rope there, facing the way the loop goes. */
    public Frame begins() {
        final Spot[] first = course.at(0);
        // turned about the upright so that what is ahead in the carrier's own frame is the way the loop heads
        final double degrees = Math.toDegrees(Math.atan2(first[1].across(), first[1].along()));
        final Frame turned = new Frame(first[0], degrees);
        final boolean right = turned.outward(new Spot(0, 0, 1)).minus(first[0]).minus(first[1]).length() < 1e-6;
        return right ? turned : new Frame(first[0], -degrees);
    }

    /**
     * Where a station's own frame lies in the world: its wheel's hub on its ground, ahead the way its line leaves,
     * level. The lower station's, or the upper's.
     */
    public Frame station(final boolean lower) {
        final Spot at = lower ? ropeway.lower() : ropeway.upper();
        final Spot to = lower ? ropeway.upper() : ropeway.lower();
        final double degrees = Math.toDegrees(Math.atan2(to.across() - at.across(), to.along() - at.along()));
        final Frame turned = new Frame(at, degrees);
        final Spot ahead = turned.outward(new Spot(0, 0, 1)).minus(at);
        final boolean right = ahead.across() * (to.across() - at.across()) + ahead.along() * (to.along() - at.along())
                > 0 && Math.abs(ahead.across() * (to.along() - at.along()) - ahead.along() * (to.across()
                        - at.across())) < 1e-6 * to.minus(at).length();
        return right ? turned : new Frame(at, -degrees);
    }

    /** One carrier as an umbrella object, in its own frame: its grip at the origin, the rope running ahead. */
    public Umbrella carrier() {
        final Umbrella made = made();
        final List<Seat> seats = ropeway.lift().carrier().seats();
        if (seats.isEmpty()) {
            return made;
        }
        // with seats it is something to sit on, by the generic operations: a bench, as the tree of things has one
        return new Furnished(new Things.Bench(), made, seats.stream().map(seat -> new Rest(seat.name(), Action.SIT,
                new Frame(new Spot(seat.at().x(), seat.at().y(), seat.at().z()), seat.turned()))).toList());
    }

    private Umbrella made() {
        final Map<String, Umbrella.Fitted> solids = new TreeMap<>();
        int piece = 0;
        for (final Vec3[] box : ropeway.lift().carrier().solids()) {
            solids.put("piece " + ++piece, fitted(box));
        }
        final List<Vec3[]> doors = ropeway.lift().carrier().doors();
        if (doors.isEmpty()) {
            return new Made(solids);
        }
        final Map<String, Umbrella.Fitted> shut = new TreeMap<>(solids);
        int door = 0;
        for (final Vec3[] box : doors) {
            shut.put("door " + ++door, fitted(box));
        }
        return new Doored(new Made(solids), new Made(shut));
    }

    private Umbrella.Fitted fitted(final Vec3[] box) {
        return new Umbrella.Fitted(new Frame(), new Plain(new Bounds(new Spot(box[0].x(), box[0].y(), box[0].z()),
                new Spot(box[1].x(), box[1].y(), box[1].z()))));
    }

    /** Whether a carrier's doors are open once the ropeway has run so many {@code seconds}: only in a station. */
    public boolean open(final int number, final double seconds) {
        return timetable.boarding(((reckoned.far(number, seconds) % along.whole()) + along.whole())
                % along.whole());
    }

    /** Where every carrier's own frame lies in the world once the ropeway has run so many {@code seconds}. */
    public Frame[] frames(final double seconds) {
        final Frame[] all = new Frame[reckoned.carriers()];
        for (int number = 0; number < all.length; number++) {
            all[number] = along.frame(reckoned.far(number, seconds));
        }
        return all;
    }

    /** Whether any of {@code near} is within {@code reach} of its line, from one end to the other. */
    public boolean about(final List<Spot> near, final double reach) {
        final Spot lower = ropeway.lower();
        final Spot goes = ropeway.upper().minus(lower);
        final double length = goes.length();
        return near.stream().anyMatch(spot -> {
            final Spot from = spot.minus(lower);
            final double far = Math.max(0, Math.min(length, from.dot(goes) / length));
            return from.minus(goes.times(far / length)).length() <= reach + ropeway.lift().gauge();
        });
    }

    /**
     * {@code scene} as it is once the ropeway has run so many {@code seconds}: a carrier is a thing of it while it is
     * within {@code reach} of any of {@code near}, or while anything is attached to it, and is set where it then is;
     * every other carrier is in no scene, being nowhere near anybody, and is only drawn. So a tick costs by the
     * carriers near somebody, not by the ropeway's length.
     */
    public Scene at(final Scene scene, final double seconds, final List<Spot> near, final double reach) {
        final Set<String> ridden = new HashSet<>();
        scene.things().values().forEach(thing -> thing.attached().parent().filter(on -> on.thing().startsWith(named
                + ", carrier ")).ifPresent(on -> ridden.add(on.thing())));
        final boolean had = scene.things().keySet().stream().anyMatch(name -> name.startsWith(named + ", carrier "));
        if (ridden.isEmpty() && !had && !about(near, reach)) {
            // nobody anywhere near it and none of it in the scene: nothing to do, and the very same scene
            return scene;
        }
        final Frame[] frames = frames(seconds);
        final Umbrella carrier = carrier();
        final boolean doored = !ropeway.lift().carrier().doors().isEmpty();
        Changes now = scene.changes();
        for (int number = 0; number < frames.length; number++) {
            final String name = carrier(number);
            final Spot at = frames[number].at();
            final boolean wanted = ridden.contains(name) || near.stream().anyMatch(
                    spot -> spot.minus(at).length() <= reach);
            final boolean there = scene.things().containsKey(name);
            if (wanted) {
                now = there ? now.moved(name, frames[number]) : now.rooted(name, carrier, frames[number]);
                final Optional<State> doors = doored && !open(number, seconds) ? Optional.of(
                        new Doored.Shut()) : Optional.empty();
                if (!there || !scene.state(new Path(name)).equals(doors)) {
                    now = now.state(new Path(name), doors);
                }
            } else if (there) {
                now = now.gone(name);
            }
        }
        return now.scene();
    }
}
