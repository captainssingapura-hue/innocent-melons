package com.example.fxsuite.vulkan.device;

import org.lwjgl.system.APIUtil;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.SharedLibrary;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * The system's timer made fine while a desk is open, so that a thread that sleeps wakes within a millisecond of when
 * it asked and not on the system's own coarse beat, which can be as much as a sixtieth of a second: and the program
 * kept from being slowed as one the system takes to be in the background, which would let it ignore that. Without it
 * a walk's simulation, paced by sleeping between ticks of a hundred-and-twentieth of a second, began its ticks six
 * thousandths of a second late on average whenever the pictures were few. Games ask the same, for as long as they run.
 *
 * <p>Windows has such a timer, and it is made fine there; elsewhere nothing is done.
 */
record FineTimer() {

    private static final String WINDOWS_MULTIMEDIA = "winmm";
    private static final String WINDOWS_KERNEL = "kernel32";
    /** How fine the timer is asked to be, in thousandths of a second. */
    private static final int FINEST = 1;
    /** The current process, as the system names it to itself. */
    private static final long THIS_PROCESS = -1;
    /** What the system calls how much it slows a process; the first version of what is said of it, and its size. */
    private static final int THROTTLING = 4;
    private static final int VERSION = 1;
    private static final int SAID = 12;
    /** Never slowed, and its timer asked for always honoured. */
    private static final int SPEED_AND_TIMER = 1 | 4;

    /** The timer made fine, and the program never slowed, from now until it is {@link #ended}. */
    void begun() {
        asked("timeBeginPeriod");
        if (Platform.get() != Platform.WINDOWS) {
            return;
        }
        try (SharedLibrary kernel = APIUtil.apiCreateLibrary(WINDOWS_KERNEL);
             MemoryStack stack = MemoryStack.stackPush()) {
            final ByteBuffer state = stack.malloc(SAID).order(ByteOrder.nativeOrder());
            state.putInt(0, VERSION).putInt(4, SPEED_AND_TIMER).putInt(8, 0);
            if (JNI.invokePPI(THIS_PROCESS, THROTTLING, MemoryUtil.memAddress(state), SAID,
                    APIUtil.apiGetFunctionAddress(kernel, "SetProcessInformation")) == 0) {
                throw new Refused("SetProcessInformation", "the program could not be kept from being slowed");
            }
        }
    }

    /** The timer left as the system has it. */
    void ended() {
        asked("timeEndPeriod");
    }

    private void asked(final String call) {
        if (Platform.get() != Platform.WINDOWS) {
            return;
        }
        try (SharedLibrary timers = APIUtil.apiCreateLibrary(WINDOWS_MULTIMEDIA)) {
            if (JNI.invokeI(FINEST, APIUtil.apiGetFunctionAddress(timers, call)) != 0) {
                throw new Refused(call, "the system's timer could not be made fine");
            }
        }
    }
}
