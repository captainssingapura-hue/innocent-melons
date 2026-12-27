package melons.innocent.ropeways.machine;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A ropeway's line as a kind of existence. It is given its lift, its two ends and the land it goes over, and nothing
 * else. What holds its rope up is worked out from those three; its loop from that and no more of the land; and its
 * timetable, and what its rope and its great wheels are drawn as, from the loop and the lift. Its towers are
 * existences of their own ({@link Towers}).
 */
public record Lines() {

    /** What it is called among kinds. */
    public Kind kind() {
        return new Kind("ropeway lines");
    }

    /** Its lift's sizes. */
    public Attribute lift() {
        return its("lift");
    }

    /** Where its two wheels are. */
    public Attribute ends() {
        return its("ends");
    }

    /** The land it goes over. */
    public Attribute land() {
        return its("land");
    }

    /** What holds its rope up. */
    public Attribute held() {
        return its("held");
    }

    /** Its rope's loop. */
    public Attribute loop() {
        return its("loop");
    }

    /** Where its carriers are when. */
    public Attribute timetable() {
        return its("timetable");
    }

    /** What its rope is drawn as. */
    public Attribute rope() {
        return its("rope");
    }

    /** What its lower great wheel is drawn as, which drives, or its upper one, which does not. */
    public Attribute wheel(final boolean drives) {
        return its(drives ? "driving wheel" : "return wheel");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    /** Every attribute it has, and where each comes from. */
    public Map<Attribute, Slot> slots() {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(lift(), new Slot(Lift.class, new Source.Given()));
        slots.put(ends(), new Slot(Ends.class, new Source.Given()));
        slots.put(land(), new Slot(Hillside.class, new Source.Given()));
        slots.put(held(), new Slot(Held.class, from(LinePartOf.Which.HELD, ends(), land())));
        slots.put(loop(), new Slot(Loop.class, from(LinePartOf.Which.LOOP, ends(), held())));
        slots.put(timetable(), new Slot(Timetable.class, from(LinePartOf.Which.TIMETABLE, loop())));
        slots.put(rope(), new Slot(Meshed.class, from(LinePartOf.Which.ROPE, ends(), loop())));
        slots.put(wheel(true), new Slot(Meshed.class, from(LinePartOf.Which.DRIVING_WHEEL)));
        slots.put(wheel(false), new Slot(Meshed.class, from(LinePartOf.Which.RETURN_WHEEL)));
        return slots;
    }

    /** Derived from the lift and {@code more}. */
    private Source from(final LinePartOf.Which which, final Attribute... more) {
        return new Source.Derived(new LinePartOf(which, lift(), List.of(more)));
    }
}
