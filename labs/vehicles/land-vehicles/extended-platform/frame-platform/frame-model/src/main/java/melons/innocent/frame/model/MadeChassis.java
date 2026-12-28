package melons.innocent.frame.model;

import melons.innocent.frame.spec.LadderFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.Platform;

import java.util.List;

/** A chassis on a ladder frame, a pickup's or a truck's, made: how its parts are joined, and them put together. */
public interface MadeChassis {

    /** What it is: "heavy pickup". */
    String title();

    /** Its frame, said as figures. */
    LadderFrame frame();

    /** That, made by itself. */
    MadeLadder ladder();

    /** How its parts are joined. */
    Platform platform();

    /** Them put together: the ground at nought, and the front axle's line at nought along. */
    Assembled assembled();

    /** Which parts are where another is, though nothing joins them, the most first; none if all of it fits. */
    List<Overlapping.Pair> overlaps();
}
