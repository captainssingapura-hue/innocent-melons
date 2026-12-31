package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.space.Vec3;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkCommandBuffer;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.lwjgl.vulkan.VK13.*;

/**
 * What draws. It is made when drawing on a picture is begun and ended when that drawing ends, and is handed only to
 * whoever draws in between: nothing else can draw, and once ended it refuses. Each look it draws with is told what
 * the frame holds, and which picture of depths to look things up in, once, the first time the look is drawn with.
 *
 * <p>Drawing on a picture of depths alone, it draws everything with the one look that colours nothing, whatever
 * look a thing is asked to be drawn with: only where a thing is goes into such a picture. Whoever draws cannot tell
 * which kind of picture it draws on, so what is drawn for the one can be drawn for the other as it stands. A look that
 * moves its things' points by a rule of its own brings one of its own for that ({@link Drawing#outlinedBy}).
 *
 * <p>A look that is mixed with what is already drawn ({@link Drawing#mixes}) is for what is seen through. Drawn on
 * colours, it has to come after every look that writes over what is there, since it leaves no depth to hide what
 * comes after it: once one has been drawn with, a look that writes over is refused. Drawn on depths alone, it
 * leaves nothing: what is seen through stands in the way of nothing.
 */
public final class Pass {

    private final VkCommandBuffer commands;
    private final Filling frame;
    private final Optional<Read> read;
    private final Optional<Drawing> instead;
    /** Where the things drawn are gathered, when they are drawn on no picture but only to be kept for rays. */
    private final Optional<Gathered> gathered;
    /** What brings the wide picture drawn on onto what is shown, where it is drawn on one: until it is brought. */
    private Optional<Runnable> bringing;
    /** What kind of picture it draws on now: what its looks are built for. */
    private Paper paper;
    private final Set<Drawing> told = new HashSet<>();
    /** Whether a look that is mixed with what is drawn has been drawn with: after one, nothing is written over. */
    private boolean mixing;
    /** What was last told to the card, which keeps to it: what is the same for the next draw is not said again. */
    private Drawing drawn;
    private Sent meshed;
    private Copies copied;
    private boolean ended;
    private final Counting counting;
    /** How many times as wide as it is tall the picture is, where it draws what the frame's camera sees. */
    private final Optional<Double> aspect;
    private Behind behind = (least, most) -> false;
    /** What parts the frame for a look that reads what is behind it, drawing having ended; until it has. */
    private Optional<Runnable> parting = Optional.empty();

    /**
     * What draws on depths alone, as the sun or whatever else sees them, everything drawn with {@code instead}, told
     * {@code frame}. Each draw is told {@code counting}.
     */
    Pass(final VkCommandBuffer commands, final Filling frame, final Drawing instead, final Counting counting) {
        this(commands, frame, Optional.empty(), Optional.of(instead), Optional.empty(), Optional.empty(), counting);
    }

    /**
     * What draws, each look told {@code frame}: on colours, each look reading what {@code read} has, in a picture
     * {@code aspect} times as wide as it is tall; or on depths alone. It draws on a wide picture where
     * {@code bringing} is said, which brings it onto what is shown and begins drawing there once whatever draws is
     * laid over, or is done.
     */
    Pass(final VkCommandBuffer commands, final Filling frame, final Optional<Read> read,
         final Optional<Drawing> instead, final Optional<Runnable> bringing, final Optional<Double> aspect,
         final Counting counting) {
        this.counting = counting;
        this.aspect = aspect;
        this.bringing = bringing;
        this.paper = bringing.isPresent() ? Paper.WIDE : Paper.COLOUR;
        this.commands = commands;
        this.frame = frame;
        this.read = read;
        this.instead = instead;
        this.gathered = Optional.empty();
    }

    /** What draws on no picture: each thing drawn is added to {@code gathered}, where it stands, and no more. */
    Pass(final Gathered gathered) {
        this.counting = new Counting();
        this.aspect = Optional.empty();
        this.bringing = Optional.empty();
        this.paper = Paper.COLOUR;
        this.commands = null;
        this.frame = null;
        this.read = Optional.empty();
        this.instead = Optional.empty();
        this.gathered = Optional.of(gathered);
    }

    /**
     * {@code mesh} drawn with {@code drawing}, told {@code placed}: where it stands, as the camera sees it. A mesh
     * laid out otherwise than the look takes its points, and a telling laid out otherwise than the look reads it,
     * are refused.
     */
    public void draw(final Drawing drawing, final Sent mesh, final Filling placed) {
        draw(drawing, mesh, whole(mesh), placed, Optional.empty());
    }

    /**
     * {@code mesh} drawn with {@code drawing} once for each of {@code copies}, in one draw: each copy where it takes
     * the mesh, and then where {@code placed} says the whole stands, as the camera sees it. None, and nothing is
     * drawn. Gathered for rays, each copy stands of itself.
     */
    public void draw(final Drawing drawing, final Sent mesh, final Filling placed, final Copies copies) {
        draw(drawing, mesh, whole(mesh), placed, Optional.of(copies));
    }

    /**
     * {@code part} of {@code mesh} and nothing else of it, otherwise as above. A mesh stands whole in the way of a
     * ray, so what gathers for rays is not asked for a part.
     */
    public void draw(final Drawing drawing, final Sent mesh, final Part part, final Filling placed,
                     final Copies copies) {
        if (gathers()) {
            throw new IllegalStateException("a mesh stands whole in the way of a ray, and not a part of it");
        }
        if (part.from() + part.many() > mesh.count()) {
            throw new IllegalArgumentException(part + " of a mesh of " + mesh.count() + " corners");
        }
        draw(drawing, mesh, part, placed, Optional.of(copies));
    }

    /** The frame parted, if it is to be and has not been: what is drawn so far kept apart, and drawing gone on. */
    private void parted() {
        if (parting.isPresent()) {
            vkCmdEndRendering(commands);
            parting.get().run();
            parting = Optional.empty();
            drawn = null;
            meshed = null;
            copied = null;
        }
    }

    /** The frame parted by {@code how} the first time a look that reads what is behind it is drawn with. */
    void parting(final Runnable how) {
        parting = Optional.of(how);
    }

    private Part whole(final Sent mesh) {
        return new Part(0, mesh.count());
    }

    private void draw(final Drawing drawing, final Sent mesh, final Part part, final Filling placed,
                      final Optional<Copies> asked) {
        if (ended) {
            throw new IllegalStateException("drawing on this picture has ended, and nothing more is drawn on it");
        }
        if (drawing.mixes() && (instead.isPresent() || gathered.isPresent())) {
            // what is seen through is nowhere in a picture of depths, and stands in the way of no ray
            return;
        }
        final Copies copies = asked.orElse(drawing.once());
        if (copies.count() == 0) {
            return;
        }
        if (gathered.isPresent()) {
            if (copies.stands() && mesh.solid().isPresent()) {
                gathered.get().stood(drawing.laid(), mesh, placed, copies.rows(), Collections.nCopies(mesh.groups(),
                        new Answered(drawing, placed)), Optional.of(copies));
            }
            return;
        }
        if (mixing && !drawing.mixes()) {
            throw new IllegalStateException("a look that writes over what is drawn comes before every look that is"
                    + " mixed with it: once one is mixed in, nothing more is written over");
        }
        mixing = drawing.mixes();
        final Drawing with = instead.map(plain -> drawing.outline().orElse(plain)).orElse(drawing);
        if (!mesh.layout().equals(with.laid().point())) {
            throw new IllegalArgumentException("the look takes points laid out as " + with.laid().point()
                    + ", and the mesh's are " + mesh.layout());
        }
        if (!placed.layout().equals(with.laid().draw())) {
            throw new IllegalArgumentException("the look is told what is laid out as " + with.laid().draw()
                    + ", not as " + placed.layout());
        }
        if (with.laid().beyond()) {
            parted();
        }
        if (told.add(with)) {
            with.told(frame, read);
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            settled(with, mesh, copies, stack);
            final ByteBuffer telling = placed.filled();
            final ByteBuffer pushed = stack.malloc(telling.remaining()).put(telling).flip();
            vkCmdPushConstants(commands, with.telling().raw(), Described.PUSHED, 0, pushed);
            vkCmdDrawIndexed(commands, part.many(), copies.count(), part.from(), 0, 0);
            counting.drawn(part.many(), copies.count());
        }
    }

    /** The card told what it draws with and what it draws, where that is not what it was last told. */
    private void settled(final Drawing with, final Sent mesh, final Copies copies, final MemoryStack stack) {
        if (with != drawn) {
            vkCmdBindPipeline(commands, VK_PIPELINE_BIND_POINT_GRAPHICS,
                    with.pipeline(paper, read.map(Read::lit).orElse(false)).raw());
            vkCmdBindDescriptorSets(commands, VK_PIPELINE_BIND_POINT_GRAPHICS, with.telling().raw(), 0,
                    with.listing().map(list -> stack.longs(with.bound().raw(), list.ready().raw())).orElseGet(
                            () -> stack.longs(with.bound().raw())), null);
            drawn = with;
        }
        if (mesh != meshed || copies != copied) {
            vkCmdBindVertexBuffers(commands, 0,
                    stack.longs(mesh.points().buffer().raw(), copies.bytes().buffer().raw()), stack.longs(0, 0));
        }
        if (mesh != meshed) {
            vkCmdBindIndexBuffer(commands, mesh.corners().buffer().raw(), 0, VK_INDEX_TYPE_UINT32);
        }
        meshed = mesh;
        copied = copies;
    }

    /**
     * {@code mesh}, gathered for rays, standing as {@code placed} says once for each of {@code copies}, each of its
     * groups answering a ray that meets it as the one of {@code groups} in its place does: for a thing of several
     * parts, each drawn in a look of its own. Drawing on a picture, this draws nothing; what is seen through, or none
     * of {@code copies}, or a mesh not kept for rays, stands for none.
     */
    public void stood(final Sent mesh, final Filling placed, final List<Answered> groups, final Copies copies) {
        kept(mesh, placed, groups, copies, copies.rows());
    }

    /**
     * The same, of {@code copies} only those {@code which} says, each by its place among them: for whoever knows which
     * of many are near enough to matter to a ray, and spares the rest the work done for each that stands.
     */
    public void stood(final Sent mesh, final Filling placed, final List<Answered> groups, final Copies copies,
                      final List<Integer> which) {
        kept(mesh, placed, groups, copies, copies.rows(which));
    }

    private void kept(final Sent mesh, final Filling placed, final List<Answered> groups, final Copies copies,
                      final List<double[]> each) {
        if (ended) {
            throw new IllegalStateException("drawing on this picture has ended, and nothing more is drawn on it");
        }
        if (gathered.isEmpty() || groups.isEmpty() || groups.getFirst().drawing().mixes() || each.isEmpty()
                || !copies.stands() || mesh.solid().isEmpty()) {
            return;
        }
        gathered.get().stood(groups.getFirst().drawing().laid(), mesh, placed, each, groups);
    }

    /**
     * Whether this draws on no picture, but gathers what stands for rays: whoever draws may then leave out what
     * stands in the way of none, and spare the work of saying where it stands.
     */
    public boolean gathers() {
        return gathered.isPresent();
    }

    /**
     * How many times as wide as it is tall the picture is that this draws, seen by the frame's own camera: whoever
     * draws may then leave out what is out of that camera's view. Nothing where it draws what the sun sees, or gathers
     * for rays: what is out of the camera's view casts its shadow into it all the same.
     */
    public Optional<Double> aspect() {
        return aspect;
    }

    /**
     * Has it that what {@code now} hides is hidden in this picture, which it draws as the frame's own camera sees
     * it ({@link #aspect}): said by whoever draws what hides it, before anything else is drawn.
     */
    public void hiding(final Behind now) {
        this.behind = now;
    }

    /** Whether nothing in that box can be seen in this picture: it need not be drawn. No, for what it was not told. */
    public boolean hides(final Vec3 least, final Vec3 most) {
        return behind.hides(least, most);
    }

    /**
     * What is drawn from now on laid over the finished picture: where the frame is drawn on a wide picture, that is
     * brought onto what is shown now, and whatever is drawn after is drawn on what is shown, as a screen takes it,
     * every look free to write over again, even after what is seen through, and hidden by what of the scene stands
     * nearer, as it is where the frame is drawn on what is shown itself. Lines and letters over a picture, and
     * whatever a place lays over it, are drawn so. Drawing on any other picture, or once laid over, nothing else
     * changes.
     */
    public void laidOver() {
        if (ended) {
            throw new IllegalStateException("drawing on this picture has ended, and nothing more is drawn on it");
        }
        // what is laid over is drawn after what is seen through, and may write over it
        mixing = false;
        if (bringing.isEmpty()) {
            return;
        }
        vkCmdEndRendering(commands);
        bringing.get().run();
        bringing = Optional.empty();
        parting = Optional.empty();
        paper = Paper.COLOUR;
        mixing = false;
        drawn = null;
        meshed = null;
        copied = null;
    }

    /** Drawing ended: this draws no more. */
    void ended() {
        if (!ended && gathered.isPresent()) {
            ended = true;
        }
        if (!ended) {
            laidOver();
            ended = true;
            vkCmdEndRendering(commands);
        }
    }
}
