package com.example.fxsuite.texture.touch;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.touch.Line;

import java.util.ArrayList;
import java.util.List;

/** Lines for one that touches, as they are written: a state and where the figures are from, and then line by line. */
final class Written {

    private final Node touches;
    private final List<Line> lines = new ArrayList<>();
    private Node state;
    private String from;

    Written(final Node touches) {
        this.touches = touches;
    }

    /** What follows is in {@code nowIn}, its figures from {@code nowFrom}. */
    Written in(final Node nowIn, final String nowFrom) {
        this.state = nowIn;
        this.from = nowFrom;
        return this;
    }

    /** A line for something that rolls. */
    Written on(final Node touched, final double grip, final double slip, final double left, final double fades,
               final double rolling, final double sinks) {
        lines.add(new Line(touches, touched, state, new Hold(grip, slip, left, fades, rolling, sinks), from));
        return this;
    }

    /** A line for something that does not roll, and holds alike under any load: what is left as it slides is told. */
    Written on(final Node touched, final double grip, final double left, final double sinks) {
        return on(touched, grip, 0.05, left, 0, 0, sinks);
    }

    List<Line> lines() {
        return List.copyOf(lines);
    }
}
