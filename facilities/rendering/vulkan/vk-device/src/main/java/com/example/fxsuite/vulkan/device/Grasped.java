package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.APIUtil;
import org.lwjgl.system.JNI;
import org.lwjgl.system.Platform;
import org.lwjgl.system.windows.User32;

import static org.lwjgl.glfw.GLFW.GLFW_CURSOR;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_DISABLED;
import static org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL;
import static org.lwjgl.glfw.GLFW.GLFW_FOCUSED;
import static org.lwjgl.glfw.GLFW.GLFW_HOVERED;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.glfwGetWindowAttrib;
import static org.lwjgl.glfw.GLFW.glfwSetInputMode;
import static org.lwjgl.glfw.GLFWNativeWin32.glfwGetWin32Window;

/**
 * Whether a window has the mouse: its pointer hidden and held in it. It may be wanted at any time, and is had only
 * while the window is the one in front of all others on the screen: got as the pointer is over its picture, so that
 * its frame can still be dragged, and let go as soon as another window comes to the front, till it is back there.
 *
 * <p>Which window is in front is asked of the system. The desk knows only which is the first of its own program's,
 * and that is so of a window opened behind another program's: it would hold the pointer of whoever works there.
 */
final class Grasped {

    private final Kept<Of.Glass> glass;
    private boolean wanted;
    private boolean had;

    Grasped(final Kept<Of.Glass> glass) {
        this.glass = glass;
    }

    /** From now on wanted, or not. */
    void wanted(final boolean now) {
        wanted = now;
    }

    boolean had() {
        return had;
    }

    /** Got or let go, as is right now; whether that changed. */
    boolean changed() {
        final boolean now = wanted && front() && (had || is(GLFW_HOVERED));
        if (now == had) {
            return false;
        }
        had = now;
        glfwSetInputMode(glass.raw(), GLFW_CURSOR, now ? GLFW_CURSOR_DISABLED : GLFW_CURSOR_NORMAL);
        return true;
    }

    private boolean front() {
        if (Platform.get() != Platform.WINDOWS) {
            return is(GLFW_FOCUSED);
        }
        return JNI.invokeP(APIUtil.apiGetFunctionAddress(User32.getLibrary(), "GetForegroundWindow"))
                == glfwGetWin32Window(glass.raw());
    }

    private boolean is(final int attribute) {
        return glfwGetWindowAttrib(glass.raw(), attribute) == GLFW_TRUE;
    }
}
