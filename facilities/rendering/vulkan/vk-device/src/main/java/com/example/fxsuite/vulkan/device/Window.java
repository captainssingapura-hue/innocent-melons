package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.space.Vec3;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPresentInfoKHR;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.vulkan.KHRSwapchain.*;
import static org.lwjgl.vulkan.VK13.*;

/**
 * A window the card draws to, on the desk. It is made hidden and shown when asked, so nothing is seen of it before
 * its first frame. Its size is asked for as the screen's own windows are measured; on a screen that draws everything
 * larger it has more pixels than that, and its width and height here are its pixels. Drawn on exactly as a picture
 * with no window is. When its size changes, its pictures are made again at the new size before the next frame;
 * while it has no size at all, as when it is put away, nothing is drawn.
 *
 * <p>Its keys come as they are pressed: the system's input method, which would gather key presses to compose the
 * characters of some scripts, is parted from it when it is made ({@link PlainKeys}).
 */
public final class Window implements Target, AutoCloseable {

    /** How long a picture of the window's is waited for, in nanoseconds: ten seconds. */
    private static final long PATIENCE = 10_000_000_000L;

    private final Reach reach;
    private final Recording recording;
    private final Read nothing;
    private final Kept<Of.Glass> glass;
    private final Pointed pointed;
    private final Grasped grasped;
    private final Kept<Of.Surface> surface;
    private final Kept<Of.Signal> ready;
    private Shown shown;
    private boolean stale;
    /** Whether the picture got last no longer quite fits the window. */
    private boolean suboptimal;
    /** A picture got ahead from the screen, for the next frame: its place among the window's; -1, none. */
    private int ahead = -1;
    private Optional<Wide> wide = Optional.empty();
    /** How many pixels a frame is drawn on, at most, and what it is drawn on where the window has more. */
    private Pixels most = Pixels.WHOLE;
    private final Smaller smaller;
    private Optional<Lamps> lamps = Optional.empty();

    /** A window on {@code desk}; a frame drawn to it with nothing to look up looks things up in {@code nothing}. */
    Window(final Reach reach, final Recording recording, final Read nothing, final Desk desk, final String title,
           final int width, final int height) {
        desk.mine();
        this.reach = reach;
        this.recording = recording;
        this.nothing = nothing;
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CLIENT_API, GLFW_NO_API);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_SCALE_TO_MONITOR, GLFW_TRUE);
        final long made = glfwCreateWindow(width, height, title, 0, 0);
        if (made == 0) {
            throw new Refused("glfwCreateWindow", "no window " + width + " by " + height + " could be made");
        }
        this.glass = reach.owner().kept("the window " + title, made, raw -> {
            glfwFreeCallbacks(raw);
            glfwDestroyWindow(raw);
        });
        new PlainKeys(glass).kept();
        this.pointed = new Pointed(glass);
        this.grasped = new Grasped(glass);
        this.surface = new Surfaced(reach).of(glass);
        this.ready = new Signalled(reach).by("a window's picture being ready");
        this.shown = new Shown(reach, surface);
        this.smaller = new Smaller(reach);
    }

    /**
     * Shown on the screen, the top left corner of its frame {@code x} across the screen and {@code y} down, measured
     * as the screen's own windows are: on a screen that draws everything larger, that is more pixels than it says.
     */
    public void shown(final int x, final int y) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final FloatBuffer across = stack.mallocFloat(1);
            final FloatBuffer down = stack.mallocFloat(1);
            glfwGetWindowContentScale(glass.raw(), across, down);
            // the window is placed by its inside, so its frame's left and top are added to stand the frame there
            final IntBuffer left = stack.mallocInt(1);
            final IntBuffer top = stack.mallocInt(1);
            glfwGetWindowFrameSize(glass.raw(), left, top, null, null);
            glfwSetWindowPos(glass.raw(), Math.round(x * across.get(0)) + left.get(0),
                    Math.round(y * down.get(0)) + top.get(0));
            glfwShowWindow(glass.raw());
        }
    }

    /**
     * Shown on the screen {@code on}, the top left corner of its frame {@code x} across that screen's part for
     * windows and {@code y} down it, measured as the screen's own windows are.
     */
    public void shown(final Monitor on, final int x, final int y) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final IntBuffer left = stack.mallocInt(1);
            final IntBuffer top = stack.mallocInt(1);
            glfwGetWindowFrameSize(glass.raw(), left, top, null, null);
            // by the measure of the screen it is going to, which may not be the one it was made on
            glfwSetWindowPos(glass.raw(), (int) (on.left() + Math.round(x * on.larger()) + left.get(0)),
                    (int) (on.top() + Math.round(y * on.larger()) + top.get(0)));
            glfwShowWindow(glass.raw());
        }
    }

    /** Shown on the screen {@code on}, as large as that screen lets a window be. */
    public void maximized(final Monitor on) {
        // stood on that screen first: a window is made as large as the screen it stands on lets it be
        glfwSetWindowPos(glass.raw(), on.left() + on.wide() / 4, on.top() + on.high() / 4);
        glfwMaximizeWindow(glass.raw());
        glfwShowWindow(glass.raw());
    }

    /** Its inside made {@code width} by {@code height}, as the screen measures its own windows. */
    public void sized(final int width, final int height) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final FloatBuffer across = stack.mallocFloat(1);
            final FloatBuffer down = stack.mallocFloat(1);
            glfwGetWindowContentScale(glass.raw(), across, down);
            glfwSetWindowSize(glass.raw(), Math.round(width * across.get(0)), Math.round(height * down.get(0)));
        }
    }

    /** Where it stands on the desk now, how big it is, and whether it is as large as its screen lets it be. */
    public Stands stands() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final FloatBuffer across = stack.mallocFloat(1);
            final FloatBuffer down = stack.mallocFloat(1);
            glfwGetWindowContentScale(glass.raw(), across, down);
            final IntBuffer x = stack.mallocInt(1);
            final IntBuffer y = stack.mallocInt(1);
            glfwGetWindowPos(glass.raw(), x, y);
            final IntBuffer left = stack.mallocInt(1);
            final IntBuffer top = stack.mallocInt(1);
            glfwGetWindowFrameSize(glass.raw(), left, top, null, null);
            final IntBuffer wide = stack.mallocInt(1);
            final IntBuffer high = stack.mallocInt(1);
            glfwGetWindowSize(glass.raw(), wide, high);
            return new Stands(x.get(0) - left.get(0), y.get(0) - top.get(0),
                    Math.round(wide.get(0) / across.get(0)), Math.round(high.get(0) / down.get(0)), across.get(0),
                    glfwGetWindowAttrib(glass.raw(), GLFW_MAXIMIZED) == GLFW_TRUE);
        }
    }

    /** What the mouse did in it since this was last asked: to be asked once a frame, after the desk has heard. */
    public Moved mouse() {
        grasp();
        return pointed.moved();
    }

    /** The clicks of its first button since this was last asked, each where it was in the picture, the first first. */
    public List<Clicked> clicks() {
        final double across = (double) width() / Math.max(1, shown.width());
        final double down = (double) height() / Math.max(1, shown.height());
        return pointed.clicks().stream().map(click -> new Clicked(click.across() * across, click.down() * down))
                .toList();
    }

    /**
     * The mouse taken ({@code true}) or let go: taken, its pointer is hidden and held in this window, and it goes on
     * saying how far it moves however far that is, as a game wants of it; let go, it is the desk's again. It is the
     * window's only while the window is in front of all others, and from when the pointer is over its picture: taken
     * as another is used, it is left to that one, and had once this one is used again.
     */
    public void taken(final boolean taken) {
        grasped.wanted(taken);
        grasp();
    }

    /** Whether it has the mouse now: it is taken, and this window is the one being used. */
    public boolean holding() {
        return grasped.had();
    }

    private void grasp() {
        if (grasped.changed()) {
            pointed.anew();
        }
    }

    /** Whether the mouse's first button is held down now, over this window. */
    public boolean pressing() {
        return glfwGetMouseButton(glass.raw(), GLFW_MOUSE_BUTTON_LEFT) == GLFW_PRESS;
    }

    /** Whether {@code key} is held down now, with this window the one being typed in. */
    public boolean held(final Key key) {
        return glfwGetKey(glass.raw(), key.one()) == GLFW_PRESS || glfwGetKey(glass.raw(), key.other()) == GLFW_PRESS;
    }

    /** Whether its keys come as they are pressed, no input method of the system's gathering them first. */
    boolean plainKeys() {
        return new PlainKeys(glass).plain();
    }

    /** Whether it is still wanted: true until whoever sits at the desk closes it. */
    public boolean open() {
        return !glfwWindowShouldClose(glass.raw());
    }

    @Override
    public void lit(final Optional<Lamps> lamps) {
        this.lamps = lamps;
    }

    @Override
    public void widened(final Optional<Wide> wide) {
        this.wide = wide;
    }

    /** From the next frame on, each drawn on as many pixels as {@code most} says at most, and stretched over it. */
    public void pixels(final Pixels most) {
        this.most = most;
    }

    /** How many pixels wide a frame of it is drawn: as many as it has, or fewer where it is asked so. */
    @Override
    public int width() {
        return most.width(shown.width(), shown.height());
    }

    @Override
    public int height() {
        return most.height(shown.width(), shown.height());
    }

    /** A frame drawn and handed to the screen, which shows it when it next draws itself. */
    @Override
    public void drawn(final Vec3 sky, final Filling frame, final Consumer<Pass> drawing) {
        drawn(sky, frame, nothing, drawing);
    }

    /** The same, its looks looking things up in {@code looked}. */
    @Override
    public void drawn(final Vec3 sky, final Filling frame, final Depths looked, final Consumer<Pass> drawing) {
        drawn(sky, frame, nothing.looking(looked), drawing);
    }

    /** The same, its looks asking rays of {@code stood}. */
    @Override
    public void drawn(final Vec3 sky, final Filling frame, final Standing stood, final Consumer<Pass> drawing) {
        drawn(sky, frame, nothing.asking(stood), drawing);
    }

    /**
     * The picture the next frame is drawn on got from the screen now, waiting while the screen still shows every
     * other: so that whoever draws next waits for nothing, and may hold something up only while it draws. Nothing,
     * where one was got already or the window has no size; the next frame is drawn as ever.
     */
    public void awaited() {
        if (ahead < 0 && fitted()) {
            ahead = lent();
        }
    }

    /**
     * A frame that is {@code pictures}, each drawn beforehand on a picture of its own, hung on {@code ground}, a
     * colour as a screen takes it: for a window that shows several views at once, each drawn as a frame is. What of a
     * picture is past the window's edge is not seen.
     */
    public void hung(final Vec3 ground, final List<Hung> pictures) {
        // one never drawn on is refused before anything is begun
        pictures.forEach(one -> one.picture().image());
        handed((strokes, onto) -> {
            strokes.moved(onto.colours(), Move.TO_BE_HUNG_ON);
            strokes.hung(onto.colours(), onto.width(), onto.height(), ground, pictures);
            strokes.moved(onto.colours(), Move.HUNG_TO_BE_SHOWN);
        });
    }

    private void drawn(final Vec3 sky, final Filling frame, final Read read, final Consumer<Pass> drawing) {
        handed((strokes, ground) -> {
            if (width() == ground.width() && height() == ground.height()) {
                smaller.close();
                strokes.drawn(ground, sky, frame, read.lit(lamps), drawing, wide);
                strokes.moved(ground.colours(), Move.TO_BE_SHOWN);
                return;
            }
            final Ground fewer = smaller.ground(width(), height());
            strokes.drawn(fewer, sky, frame, read.lit(lamps), drawing, wide);
            strokes.moved(fewer.colours(), Move.TO_BE_READ);
            strokes.moved(ground.colours(), Move.TO_BE_HUNG_ON);
            strokes.stretched(fewer, ground);
            strokes.moved(ground.colours(), Move.HUNG_TO_BE_SHOWN);
        });
    }

    /** What {@code writing} writes for the window's next picture done, and that handed to the screen. */
    private void handed(final BiConsumer<Strokes, Ground> writing) {
        final int which = ahead >= 0 ? ahead : fitted() ? lent() : -1;
        ahead = -1;
        if (which < 0) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            writing.accept(recording.begun(), shown.ground(which));
            final Kept<Of.Signal> done = shown.drawn(which);
            recording.sent(ready, done);
            final long showing = System.nanoTime();
            final int handed = new Checked("vkQueuePresentKHR").allowing(vkQueuePresentKHR(reach.queue(),
                    VkPresentInfoKHR.calloc(stack).sType$Default().pWaitSemaphores(stack.longs(done.raw()))
                            .swapchainCount(1).pSwapchains(stack.longs(shown.chain().raw()))
                            .pImageIndices(stack.ints(which))),
                    VK_SUBOPTIMAL_KHR, VK_ERROR_OUT_OF_DATE_KHR);
            recording.spending().shown(System.nanoTime() - showing);
            stale = suboptimal || handed != VK_SUCCESS;
        }
    }

    /** The next of the window's pictures got from the screen, waiting for it if it must: its place; -1, none. */
    private int lent() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final IntBuffer which = stack.mallocInt(1);
            final long asking = System.nanoTime();
            final int lent = new Checked("vkAcquireNextImageKHR").allowing(vkAcquireNextImageKHR(reach.device(),
                    shown.chain().raw(), PATIENCE, ready.raw(), VK_NULL_HANDLE, which),
                    VK_SUBOPTIMAL_KHR, VK_ERROR_OUT_OF_DATE_KHR);
            recording.spending().gotten(System.nanoTime() - asking);
            if (lent == VK_ERROR_OUT_OF_DATE_KHR) {
                stale = true;
                return -1;
            }
            suboptimal = lent != VK_SUCCESS;
            return which.get(0);
        }
    }

    /** Its pictures made again where they no longer fit it; false while it has no size, and nothing can be drawn. */
    private boolean fitted() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            final IntBuffer wide = stack.mallocInt(1);
            final IntBuffer tall = stack.mallocInt(1);
            glfwGetFramebufferSize(glass.raw(), wide, tall);
            if (wide.get(0) == 0 || tall.get(0) == 0) {
                return false;
            }
            if (stale || wide.get(0) != shown.width() || tall.get(0) != shown.height()) {
                shown.close();
                shown = new Shown(reach, surface);
                stale = false;
            }
            return true;
        }
    }

    @Override
    public void close() {
        smaller.close();
        shown.close();
        ready.close();
        surface.close();
        glass.close();
    }
}
