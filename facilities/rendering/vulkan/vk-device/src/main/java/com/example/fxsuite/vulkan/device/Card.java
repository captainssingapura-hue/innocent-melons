package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.shade.Covered;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Shader;
import org.lwjgl.vulkan.VkInstance;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.lwjgl.vulkan.KHRSwapchain.VK_KHR_SWAPCHAIN_EXTENSION_NAME;
import static org.lwjgl.vulkan.VK13.vkDeviceWaitIdle;

/**
 * The graphics card, opened: the one way anything is drawn with Vulkan. The thread that opens it is the only thread
 * that may use it, or anything made on it. The Khronos validation layer is on from its opening, and it is not opened
 * without the layer.
 *
 * <p>What is made on it (a look, a mesh, a picture, a window) is closed by whoever asked for it. Closing the card
 * closes what was left open, newest first, and then says so: anything left open, and anything the validation layer
 * said that nobody heard, is an exception from {@link #close}. Something that fails half made is unmade again
 * before the failure is passed on.
 *
 * <p>Which card is opened, where the computer has more than one, is the one of its own before the one built into
 * the processor; {@code -Dvulkan.card=} with part of a card's name has that card and no other.
 */
public final class Card implements AutoCloseable {

    private static final double MEGABYTE = 1024.0 * 1024;

    private final Said said = new Said();
    private final Owner own = new Owner();
    private final Owner theirs = new Owner();
    private final Compiler compiler;
    private final Optional<Desk> desk;
    private final Reach reach;
    private final Recording recording;
    /**
     * A picture of depths with nothing on it, and with it nothing standing and no lights: what a frame's looks read
     * when it is given no other.
     */
    private final Read nothing;
    private final Unseen unseen;
    /** The pictures kept for things to wear, once any is wanted, or a look that reads one. */
    private Optional<Prints> prints = Optional.empty();
    private boolean closed;

    /** The card, to draw pictures on with no window; its shaders compiled by the standard compiler. */
    public Card() {
        this(new Standard());
    }

    /** The card, to draw pictures on with no window; its shaders compiled by {@code compiler}. */
    public Card(final Compiler compiler) {
        this(compiler, Optional.empty(), true);
    }

    /** The card, to draw in windows on {@code desk} as well; its shaders compiled by the standard compiler. */
    public Card(final Desk desk) {
        this(desk, true);
    }

    /**
     * The same; where not {@code checked}, the validation layer is neither asked for nor needed, and nothing says what
     * is done wrong. For playing, and for measuring how fast a thing is drawn: never for a test, nor while anything is
     * being made. Every draw costs some three times as much to say while it is checked.
     */
    public Card(final Desk desk, final boolean checked) {
        this(new Standard(), Optional.of(desk), checked);
    }

    private Card(final Compiler compiler, final Optional<Desk> desk, final boolean checked) {
        this.compiler = new Remembered(compiler);
        this.desk = desk;
        try {
            final Opening opening = new Opening(said, desk.map(Desk::needed).orElse(List.of()), checked);
            final VkInstance instance = opening.opened(own);
            if (checked) {
                opening.hearing(instance, own);
            }
            final List<String> shown = desk.isPresent() ? List.of(VK_KHR_SWAPCHAIN_EXTENSION_NAME) : List.of();
            final String wanted = System.getProperty("vulkan.card", "");
            this.reach = new Reach(new Choosing(instance, wanted).chosen(), shown, own, theirs);
            this.recording = new Recording(reach, own);
            this.unseen = new Unseen(reach, recording);
            final Depths empty = new Depths(reach, recording, 1);
            this.nothing = new Read(empty, reach.rays() ? Optional.of(new Standing(reach, recording))
                    : Optional.empty(), new Lamps(reach), false, unseen.past(empty));
        } catch (final RuntimeException refused) {
            theirs.swept();
            own.swept();
            said.closed();
            throw refused;
        }
    }

    /** How much memory is held on the card by what was made on it, and how much of its own the card has. */
    public Memory memory() {
        open();
        return new Memory(reach.holding().carded() / MEGABYTE, reach.holding().reached() / MEGABYTE,
                new Stored(reach).whole());
    }

    /**
     * Where the card's thread's time went in what it asked of the card since this was last asked: getting a window's
     * pictures from the screen, writing commands, the card doing them, handing pictures back to the screen.
     */
    public Spent spent() {
        open();
        return recording.spending().taken();
    }

    /** How many triangles were drawn, and in how many draws, since this was last asked. */
    public Counted counted() {
        open();
        return recording.counting().taken();
    }

    /** The card's own name, as its maker has it. */
    public String name() {
        return reach.name();
    }

    /** A picture to draw on with no window, {@code width} pixels by {@code height}. */
    public Canvas canvas(final int width, final int height) {
        return made(() -> new Canvas(reach, recording, nothing, width, height));
    }

    /**
     * A window to draw to, called {@code title}, its inside {@code width} by {@code height} as the screen measures
     * its own windows; hidden until it is shown. Only a card opened with a desk has windows.
     */
    public Window window(final String title, final int width, final int height) {
        final Desk on = desk.orElseThrow(() -> new IllegalStateException(
                "the card was opened to draw pictures only, with no desk for a window to stand on"));
        return made(() -> new Window(reach, recording, nothing, on, title, width, height));
    }

    /**
     * A picture of depths, {@code size} pixels wide and as many tall, to be drawn first and then looked up by the
     * looks of what is drawn after it.
     */
    public Depths depths(final int size) {
        return made(() -> new Depths(reach, recording, size));
    }

    /**
     * Whether the card answers rays: whether a look on it may ask if anything stands along a straight line from a
     * point. So where the card has what that takes, unless the run is told {@code -Dvulkan.rays=false}. Layouts
     * that ask rays ({@link Laid#asking}) are for such a card alone.
     */
    public boolean rays() {
        return reach().rays();
    }

    /**
     * A look that covers a whole picture, as {@code covered} describes it, its shader for each pixel
     * {@code fragment}, drawing {@code onto}: what brings a wide picture onto what is shown is made of these.
     */
    public Covering covering(final Covered covered, final Shader fragment, final Covering.Onto onto) {
        return made(() -> new Covering(reach, compiler, covered, fragment, onto));
    }

    /**
     * A wide picture for frames to be drawn on before they are shown ({@link Target#widened}), {@code many} levels
     * under it brought down by {@code down} and up by {@code up}, and brought onto what is shown by {@code last};
     * measured by {@code first} and {@code reduce} down to one pixel read back; and a picture made several times over
     * gathered by {@code gather}, which begins the gathering, and {@code added}, which adds to it.
     */
    public Wide wide(final Covering down, final Covering up, final Covering last, final int many,
                     final Covering first, final Covering reduce, final Covering gather, final Covering added) {
        return made(() -> new Wide(reach, down, up, last, many, first, reduce, gather, added));
    }

    /** Lights kept for the looks that are lit by them ({@link Target#lit}): none, until it is filled. */
    public Lamps lamps() {
        return made(() -> new Lamps(reach));
    }

    /**
     * {@code picture} kept for things to wear, of whatever size and shape it is, in a place of its own in the one list
     * of them that every look that reads pictures reads from.
     */
    public Print print(final Layers picture) {
        return prints(List.of(picture)).getFirst();
    }

    /** The same of several, in their order, handed to the card all at once: quicker than one after another. */
    public List<Print> prints(final List<Layers> pictures) {
        return printing().made(pictures);
    }

    /** What of its list of pictures is in use. */
    public Printed printed() {
        return printing().said();
    }

    /** Whether the card builds looks that read pictures: every one of the last ten years does. */
    public boolean pictures() {
        return reach().lists();
    }

    private Prints printing() {
        if (!pictures()) {
            throw new IllegalStateException("the card " + name() + " keeps no list of pictures, and builds no look that"
                    + " reads any");
        }
        if (prints.isEmpty()) {
            prints = Optional.of(made(() -> new Prints(reach, recording)));
        }
        return prints.get();
    }

    /** The list of pictures, for a look laid out as {@code laid} to read, where it reads any. */
    private Optional<Listing> listing(final Laid laid) {
        return laid.pictures() ? Optional.of(printing().listing()) : Optional.empty();
    }

    /** What stands in a frame, kept for rays to be asked of: nothing, until it is gathered. */
    public Standing standing() {
        if (!rays()) {
            throw new IllegalStateException("the card " + name() + " answers no rays, and keeps nothing for them");
        }
        return made(() -> new Standing(reach, recording));
    }

    /** {@code laid}, where the card can build what it asks: layouts that ask rays are refused by one that cannot. */
    private Laid answered(final Laid laid) {
        if (laid.rays() && !rays()) {
            throw new IllegalArgumentException("the card " + name() + " answers no rays, and builds no look that"
                    + " asks any");
        }
        return laid;
    }

    /** The look of {@code vertex} and {@code fragment}, laid out as {@code laid} says, built ready to draw with. */
    public Drawing drawing(final Laid laid, final Shader vertex, final Shader fragment) {
        final Optional<Listing> listing = listing(laid);
        return made(() -> new Drawing(reach, compiler, answered(laid), vertex, Optional.of(fragment), false, listing));
    }

    /**
     * The same, for what is seen through: what it draws is mixed with what is already drawn. Its fragment shader's
     * fourth number says how much of what was there it hides, from none to all; its colour is added to the rest.
     * It is hidden by whatever is nearer and already drawn, and hides nothing drawn after it, so it is drawn last,
     * and of several such, the furthest first.
     */
    public Drawing mixing(final Laid laid, final Shader vertex, final Shader fragment) {
        final Optional<Listing> listing = listing(laid);
        return made(() -> new Drawing(reach, compiler, answered(laid), vertex, Optional.of(fragment), true, listing));
    }

    /** The look of {@code vertex} alone, which colours nothing: what a picture of depths is drawn with. */
    public Tracing tracing(final Laid laid, final Shader vertex) {
        return made(() -> new Tracing(reach, compiler, answered(laid), vertex));
    }

    /**
     * Room for {@code most} copies of what is drawn, laid out as {@code laid} lays a copy out, to be filled and drawn
     * many at once; more room is made as more are filled.
     */
    public Copies copies(final Laid laid, final int most) {
        return made(() -> new Copies(reach, laid.copy(), most));
    }

    /** {@code mesh} sent to the card, to be drawn from. */
    public Sent sent(final Packed mesh) {
        return made(() -> new Sent(reach, recording, mesh));
    }

    /**
     * {@code mesh} sent to the card, to be drawn from; standing for rays in {@code groups} of its corners, one after
     * another and all of them, which a ray that meets it tells apart, in order: for a thing of several parts, each
     * to answer a ray by itself.
     */
    public Sent sent(final Packed mesh, final List<Part> groups) {
        return made(() -> new Sent(reach, recording, mesh, true, groups));
    }

    /**
     * {@code mesh} sent to the card to be drawn from, but standing in the way of no ray: its triangles are not
     * kept for rays, which spares the memory and time that takes. For what is too far off for its shadow to
     * matter. Gathered for rays, it is passed over.
     */
    public Sent sentUnstanding(final Packed mesh) {
        return made(() -> new Sent(reach, recording, mesh, false));
    }

    /**
     * {@code mesh} sent to the card to bend: drawn from as any other, and its points filled again as often as it is
     * posed ({@link Sent#bent}), its triangles for rays fitted again to them each time.
     */
    public Sent sentBending(final Packed mesh) {
        return made(() -> new Sent(reach, recording, mesh, true, List.of(), true));
    }

    /**
     * A rule the card works meshes' points out by ({@link Working}): {@code rule} is run for each point, and reads
     * what {@link Working} says.
     */
    public Working working(final Shader rule) {
        return made(() -> new Working(reach, recording, compiler, rule));
    }

    /**
     * {@code mesh} sent to the card for {@code by} to work its points out: with {@code more} said of each point
     * besides, and the rule told {@code telling} bytes each time ({@link Working#done}). Drawn from as any other.
     */
    public Sent sentWorked(final Packed mesh, final Working by, final ByteBuffer more, final int telling) {
        return made(() -> new Sent(reach, recording, mesh, by, more, telling));
    }

    /** The card as the kit reaches it: for the kit, and for its tests to misuse the card with. */
    Reach reach() {
        open();
        return reach;
    }

    /** What the validation layer has said since it was last asked; once heard here, it is not said again. */
    public List<String> heard() {
        return said.heard();
    }

    /** What {@code making} makes; or, where it fails part way, what it had made unmade and the failure passed on. */
    private <T> T made(final Supplier<T> making) {
        open();
        final int before = theirs.alive();
        try {
            return making.get();
        } catch (final RuntimeException refused) {
            theirs.unmade(before);
            throw refused;
        }
    }

    private void open() {
        own.mine();
        if (closed) {
            throw new IllegalStateException("the card is closed, and nothing more is made on it");
        }
    }

    @Override
    public void close() {
        own.mine();
        if (closed) {
            return;
        }
        closed = true;
        new Checked("vkDeviceWaitIdle").of(vkDeviceWaitIdle(reach.device()));
        prints.ifPresent(Prints::close);
        nothing.lamps().close();
        nothing.standing().ifPresent(Standing::close);
        nothing.depths().close();
        unseen.close();
        final List<String> left = theirs.swept();
        own.swept();
        final List<String> unheard = said.heard();
        said.closed();
        if (!left.isEmpty()) {
            throw new IllegalStateException("left open when the card was closed, and closed with it: " + left);
        }
        if (!unheard.isEmpty()) {
            throw new Refused("the validation layer", String.join("\n", unheard));
        }
    }
}
