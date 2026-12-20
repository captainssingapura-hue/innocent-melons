package melons.innocent.road.sections.making;

import melons.innocent.road.sections.Step;

import java.util.ArrayList;
import java.util.List;

/**
 * How a road falls across as it goes: its camber on a straight, and turned into each bend that is banked. It comes from
 * the one to the other over some way, done by where the bend is as tight as it gets; and where two bends are too near
 * each other for that it goes from how the one is banked to how the next is. Part of making a specification.
 */
final class Leaning {

    private final double camber;
    private final double over;
    private final List<Step> steps = new ArrayList<>();
    private double fell;
    private double gone;

    /** From {@code first} where the road begins, going over from one fall to another in {@code over} centimetres. */
    Leaning(final double first, final double camber, final double over) {
        this.fell = first;
        this.camber = camber;
        this.over = over;
    }

    /** So banked from {@code from} along the road to {@code to}. */
    void banked(final double from, final double to, final double banked) {
        to(from, banked);
        steps.add(new Step(to - from, banked));
        gone = to;
    }

    /** Come to {@code fall} by {@code along}, over its camber if there is room for that. */
    private void to(final double along, final double fall) {
        final double room = along - gone;
        if (room >= 2 * over && !(fell == camber && fall == camber)) {
            steps.add(new Step(over, camber));
            steps.add(new Step(room - 2 * over, camber));
            steps.add(new Step(over, fall));
        } else {
            steps.add(new Step(room, fall));
        }
        fell = fall;
    }

    /** All of it, falling {@code last} across where the road ends, {@code length} along. */
    List<Step> ended(final double length, final double last) {
        to(length, last);
        return List.copyOf(steps);
    }
}
