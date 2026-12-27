package melons.innocent.ropeways.machine;

import com.example.fxsuite.vulkan.form.Mesh;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A ropeway on a land: a lift's sizes, its line from one station to the other with its towers, the rope's loop, and
 * where each carrier is at any moment. It is given the lift, the two places and the land; everything else is an
 * attribute of its line ({@link Lines}) or of one of its towers ({@link Towers}), worked out when it is first asked for
 * and never again. Made, it has asked nothing of the land yet.
 */
public final class Ropeway {

    /** What its line is called: it is the only one that is resolved with it. */
    private static final String LINE = "the line";

    private final Lines lines = new Lines();
    private final Towers towers = new Towers();
    private final Lift lift;
    private final Ends ends;
    private final Hillside land;
    private final Existence line;
    /** The line, and those of its towers that were asked for. */
    private final Map<Id, Existence> known = new HashMap<>();
    private final Resolver resolver;

    /**
     * A ropeway of {@code lift} between {@code lower}, its lower wheel's middle on the ground, and {@code upper}, its
     * upper one's, over {@code land}.
     */
    public Ropeway(final Lift lift, final Spot lower, final Spot upper, final Hillside land) {
        this.lift = lift;
        this.ends = new Ends(lower, upper);
        this.land = land;
        this.line = new Existence(new Id(lines.kind(), LINE), Map.of(lines.lift(), lift, lines.ends(), ends,
                lines.land(), land));
        this.known.put(line.id(), line);
        final Map<Attribute, Slot> slots = new HashMap<>(lines.slots());
        slots.putAll(towers.slots(lines));
        this.resolver = new Resolver(new Plan(slots), wanted -> Map.copyOf(known));
    }

    public Lift lift() {
        return lift;
    }

    /** Its lower wheel's middle on the ground. */
    public Spot lower() {
        return ends.lower();
    }

    /** Its upper wheel's middle on the ground. */
    public Spot upper() {
        return ends.upper();
    }

    public Hillside land() {
        return land;
    }

    /** How long its line is over the ground, wheel to wheel. */
    public double length() {
        return ends.length();
    }

    /** What holds its rope up, and so how high that is anywhere. */
    public Held held() {
        return had(line, lines.held(), Held.class);
    }

    /** The rope's loop. */
    public Loop loop() {
        return had(line, lines.loop(), Loop.class);
    }

    /** The course its carriers follow. */
    public Freedom.Follows course() {
        return loop().course();
    }

    /** Where its carriers are when. */
    public Timetable timetable() {
        return had(line, lines.timetable(), Timetable.class);
    }

    /** How many towers it has. */
    public int towers() {
        return held().towers().size();
    }

    /** Where the tower numbered so stands, the first of them being nothing. */
    public Tower tower(final int number) {
        return had(towers.one(line.id(), number), towers.stands(), Tower.class);
    }

    /** That tower's shape as it is met, its foot at the origin. */
    public Massed solid(final int number) {
        return had(towers.one(line.id(), number), towers.solid(), Massed.class);
    }

    /** What that tower is drawn as, its foot at the origin and the line running ahead. */
    public Mesh drawn(final int number) {
        return had(towers.one(line.id(), number), towers.drawn(), Meshed.class).mesh();
    }

    /** What the rope is drawn as, in the frame of the line's lower end. */
    public Mesh rope() {
        return had(line, lines.rope(), Meshed.class).mesh();
    }

    /** What the lower great wheel is drawn as, or the upper, its hub at the origin and the line leaving ahead. */
    public Mesh wheel(final boolean lower) {
        return had(line, lines.wheel(lower), Meshed.class).mesh();
    }

    /** One at a time: whoever draws it and whoever steps it may both ask. */
    private synchronized <V extends ValueObject> V had(final Existence of, final Attribute what,
                                                           final Class<V> as) {
        known.put(of.id(), of);
        final Ask ask = new Ask(of.id(), what);
        final Resolved resolved = resolver.resolved(List.of(ask));
        return resolved.value(ask, as).orElseThrow(() -> new IllegalArgumentException(String.join("; ", resolved
                .problems())));
    }
}
