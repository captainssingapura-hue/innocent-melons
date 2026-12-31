package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Shader;
import com.example.fxsuite.vulkan.space.Mat4;

import java.util.List;
import java.util.Optional;

import static org.lwjgl.vulkan.VK13.VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT;

/**
 * A look on the card, built once and ready to draw with: its two shaders compiled, what it is told described, and
 * the bytes its frame's telling is read from. Everything the card is told of its layouts comes from {@code laid},
 * which the shaders' declarations and the mesh's bytes come from too. It either writes its colours over what is
 * already drawn, as nearly every look does, or mixes them with it, as a look for what is seen through does. Each
 * frame it is told what the frame holds, and which picture of depths to look things up in. Closed, it lets go of
 * all it made, newest first.
 */
public final class Drawing implements AutoCloseable {

    private final Laid laid;
    private final boolean mixed;
    private final Described described;
    private final Kept<Of.Told> told;
    private final Kept<Of.Telling> telling;
    /** Its look as it draws on the colours a screen takes, and as it draws on wide colours, in that order. */
    private final List<Kept<Of.Pipeline>> pipelines;
    private final Bytes frame;
    private final Kept<Of.Tellings> tellings;
    private final Kept<Of.Bound> bound;
    /** One copy, unmoved: what a thing drawn once is drawn as. */
    private final Copies once;
    /** The picture of depths it is set to look things up in, once it has been set to one. */
    private Optional<Depths> looked = Optional.empty();
    /** What draws its things into a picture of depths alone, for a look that moves its points by a rule of its own. */
    private Optional<Drawing> outline = Optional.empty();
    private int answers = 0x808080;
    private int glows;
    /** What it is set to ask rays of, as the card has it, once it has been set to any. */
    private Optional<Asked> asked = Optional.empty();
    /** The lights it is set to be lit by, as the card keeps them, once it has been set to any. */
    private Optional<Bytes> lamped = Optional.empty();
    /** What of a frame was drawn before it that it is set to read, for a look that reads what is behind it. */
    private Optional<Past> behind = Optional.empty();
    /** The list of pictures, for a look that reads any. */
    private final Optional<Listing> listing;

    /** What stands in a frame and the table of what it answers, as a look is set to ask rays of them. */
    private record Asked(Kept<Of.Structure> structure, Bytes answers) {
    }

    /**
     * The look of {@code vertex} and, where it colours anything, {@code fragment}; where {@code mixed}, what it
     * draws is mixed with what is already drawn and not written over it. Laid out to read pictures, it reads those of
     * {@code listing}.
     */
    Drawing(final Reach reach, final Compiler compiler, final Laid laid, final Shader vertex,
            final Optional<Shader> fragment, final boolean mixed, final Optional<Listing> listing) {
        if (laid.pictures() && listing.isEmpty()) {
            throw new IllegalArgumentException("a look that reads pictures is built with the list of them");
        }
        this.listing = laid.pictures() ? listing : Optional.empty();
        this.described = new Described(reach, laid);
        this.laid = laid;
        this.mixed = mixed;
        this.told = described.told();
        this.telling = described.telling(told, laid.draw(), this.listing);
        this.pipelines = new Piped(reach, compiler).pipelines(laid, vertex, fragment, mixed, telling,
                List.of(Paper.COLOUR, Paper.WIDE));
        this.frame = new Bytes(reach, "a look's frame", laid.frame().blockBytes(),
                VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT);
        this.tellings = described.tellings();
        this.bound = described.bound(tellings, told, frame);
        this.once = new Copies(reach, laid.copy(), 1).filled(List.of(laid.copied(new Mat4())));
    }

    /** The layouts it was built from. */
    public Laid laid() {
        return laid;
    }

    /**
     * This, whose things are drawn into a picture of depths alone by {@code by} and not by the one look for all: for a
     * look that moves the points of what it draws by a rule of its own, so that they stand there as they do in a frame.
     * It is laid out as this is; whoever made it closes it, after this.
     */
    public Drawing outlinedBy(final Tracing by) {
        if (!by.laid().point().equals(laid.point()) || !by.laid().draw().equals(laid.draw())) {
            throw new IllegalArgumentException("what draws a look's things as depths takes and is told what it is: "
                    + by.laid() + ", and not " + laid);
        }
        outline = Optional.of(by.drawing());
        return this;
    }

    /** What draws its things into a picture of depths alone, where it has one of its own. */
    Optional<Drawing> outline() {
        return outline;
    }

    /**
     * This, answering a ray that meets what is drawn with it with {@code red}, {@code green} and {@code blue}, each
     * from nothing to one and kept to eight bits: what stands for rays keeps this with each thing, scaled by the
     * colour the thing is told, for a look that asks what a ray met. A middling grey, until it is said.
     */
    public Drawing answering(final double red, final double green, final double blue) {
        answers = new Gathered.Eight().of(red, green, blue);
        return this;
    }

    int answers() {
        return answers;
    }

    /**
     * This, answering a ray that meets what is drawn with it with a glow of {@code red}, {@code green} and
     * {@code blue} besides, each from nothing to one and kept to eight bits: what the thing gives of its own, lit by
     * nothing, scaled by the colour the thing is told as its colour is. Nothing, until it is said.
     */
    public Drawing glowing(final double red, final double green, final double blue) {
        glows = new Gathered.Eight().of(red, green, blue);
        return this;
    }

    /**
     * The same, the glow being as bright as {@code candelas} candelas a square metre for a glow of one, where
     * brightness is true: kept in eight bits more, beside the colours, as so many sixteenths of a doubling, one
     * candela to some sixty-five thousand, a third of a hundredth out at most.
     */
    public Drawing glowing(final double red, final double green, final double blue, final double candelas) {
        final long steps = Math.round(16 * Math.log(Math.max(1, candelas)) / Math.log(2));
        glows = new Gathered.Eight().of(red, green, blue) | (int) Math.min(255, steps) << 24;
        return this;
    }

    int glows() {
        return glows;
    }

    /**
     * Whether what it draws is mixed with what is already drawn. Such a look is drawn after every look that
     * writes over what is there, and leaves nothing in a picture of depths.
     */
    public boolean mixes() {
        return mixed;
    }

    /**
     * Told what {@code filling} holds of the frame, and to read what {@code read} has where there is any: its
     * picture of depths to look things up in and, for a look that asks rays, what stands in the frame; a frame laid out
     * otherwise than the look reads it is refused.
     */
    void told(final Filling filling, final Optional<Read> read) {
        final Optional<Depths> depths = read.map(Read::depths);
        final Optional<Asked> stood = read.flatMap(Read::standing).map(standing -> new Asked(standing
                .structure(), standing.table()));
        if (!filling.layout().equals(laid.frame())) {
            throw new IllegalArgumentException("the look reads a frame laid out as " + laid.frame() + ", not as "
                    + filling.layout());
        }
        frame.filled(filling.filled());
        if (depths.isPresent() && !depths.equals(looked)) {
            described.looked(bound, depths.get().view(), depths.get().sampler());
            looked = depths;
        }
        if (laid.rays() && stood.isPresent() && !stood.equals(asked)) {
            described.asked(bound, stood.get().structure(), stood.get().answers());
            asked = stood;
        }
        final Optional<Past> past = read.map(Read::past);
        if (laid.beyond() && past.isPresent() && !past.equals(behind)) {
            described.behind(bound, past.get());
            behind = past;
        }
        final Optional<Bytes> lamps = read.map(those -> those.lamps().bytes());
        if (lamps.isPresent() && !lamps.equals(lamped)) {
            described.lit(bound, lamps.get());
            lamped = lamps;
        }
    }

    /**
     * Its look as it draws on a picture of {@code paper}'s kind; on wide colours, lit by lights where {@code lit}.
     */
    Kept<Of.Pipeline> pipeline(final Paper paper, final boolean lit) {
        if (paper != Paper.WIDE || pipelines.size() < 2) {
            return pipelines.getFirst();
        }
        return lit && pipelines.size() > 2 ? pipelines.get(2) : pipelines.get(1);
    }

    Kept<Of.Telling> telling() {
        return telling;
    }

    Kept<Of.Bound> bound() {
        return bound;
    }

    /** The list of pictures it reads, where it reads any: bound after what is of the frame. */
    Optional<Listing> listing() {
        return listing;
    }

    /** One copy, unmoved. */
    Copies once() {
        return once;
    }

    @Override
    public void close() {
        once.close();
        bound.close();
        tellings.close();
        frame.close();
        pipelines.reversed().forEach(Kept::close);
        telling.close();
        told.close();
    }
}
