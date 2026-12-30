package com.example.fxsuite.vulkan.device;

import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER;
import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_LEFT_X;
import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y;
import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER;
import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X;
import static org.lwjgl.glfw.GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y;
import static org.lwjgl.glfw.GLFW.GLFW_JOYSTICK_1;
import static org.lwjgl.glfw.GLFW.GLFW_JOYSTICK_LAST;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.glfwGetGamepadState;
import static org.lwjgl.glfw.GLFW.glfwJoystickIsGamepad;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import org.lwjgl.glfw.GLFWGamepadState;
import org.lwjgl.system.MemoryStack;

/**
 * The game controllers plugged in, as the desk knows them: the first of them is the one that is asked. It may be
 * plugged in or out at any time.
 */
final class Pads {

    /** The first controller as it is held now; nothing, where none is plugged in. */
    Optional<Pad> first() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final GLFWGamepadState state = GLFWGamepadState.malloc(stack);
            for (int at = GLFW_JOYSTICK_1; at <= GLFW_JOYSTICK_LAST; at++) {
                if (glfwJoystickIsGamepad(at) && glfwGetGamepadState(at, state)) {
                    return Optional.of(held(state));
                }
            }
            return Optional.empty();
        }
    }

    private Pad held(final GLFWGamepadState state) {
        final Set<Pad.Button> held = EnumSet.noneOf(Pad.Button.class);
        // the desk numbers them in the order they are named in
        for (final Pad.Button button : Pad.Button.values()) {
            if (state.buttons(button.ordinal()) == GLFW_PRESS) {
                held.add(button);
            }
        }
        // the desk has a stick pulled toward one as more than nothing, and a trigger let go as less one
        return new Pad(state.axes(GLFW_GAMEPAD_AXIS_LEFT_X), -state.axes(GLFW_GAMEPAD_AXIS_LEFT_Y), state.axes(
                GLFW_GAMEPAD_AXIS_RIGHT_X), -state.axes(GLFW_GAMEPAD_AXIS_RIGHT_Y), (state.axes(
                        GLFW_GAMEPAD_AXIS_LEFT_TRIGGER) + 1) / 2, (state.axes(GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER) + 1) / 2,
                held);
    }
}
