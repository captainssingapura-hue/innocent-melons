package com.example.fxsuite.vulkan.device;

import java.util.Set;

/**
 * A game controller as it is held now: how far each of its two sticks is pushed, to the right and away from whoever
 * holds it, less one to one; how far each of its two triggers is pulled, nought to one; and which of its buttons are
 * held, by name.
 */
public record Pad(double leftAcross, double leftUp, double rightAcross, double rightUp, double leftTrigger,
                  double rightTrigger, Set<Button> held) {

    /** A button of a controller, named as an Xbox controller has them. */
    public enum Button {
        A, B, X, Y, LEFT_BUMPER, RIGHT_BUMPER, BACK, START, GUIDE, LEFT_STICK, RIGHT_STICK, UP, RIGHT, DOWN, LEFT
    }

    public Pad {
        held = Set.copyOf(held);
    }
}
