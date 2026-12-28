package com.example.fxsuite.texture.touch;

import melons.innocent.core.touch.Line;
import melons.innocent.core.touch.Touching;

import java.util.ArrayList;
import java.util.List;

/** How everything that goes over the lab's materials holds on them, in whatever state they are in. */
public record Touches() {

    /** Every line there is, each with where its figures are from. */
    public List<Line> lines() {
        final List<Line> lines = new ArrayList<>(new OnTyres().lines());
        lines.addAll(new OnFeet().lines());
        lines.addAll(new OnTheRest().lines());
        return lines;
    }

    /** The table of them. */
    public Touching table() {
        return new Touching(lines());
    }
}
