package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.layout.Field;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.layout.Kind;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.space.Mat4;

import java.util.ArrayList;
import java.util.List;

/**
 * The layouts a look is laid out by, each described here once: what a point of a mesh brings, what the vertex shader
 * hands on to the fragment shader, what every frame is told, and what each thing drawn is told. The bytes Java
 * fills, the shaders' declarations and what the pipeline is told all come from these.
 */
public final class Laid {

    /** Which picture of the list a thing wears, told with each draw and with each copy. */
    private static final String WEARS = "wears";
    private static final String COPIED = "copied";
    /** How high a point lies besides its own height, and what is told of how far it has slid: for looks that slide. */
    private static final String LIES = "lies";
    private static final String BAND = "band";
    private static final String WAY_ACROSS = "wayAcross";
    private static final String WAY_ALONG = "wayAlong";
    private static final String MOVED = "moved";

    private final boolean rays;
    private final boolean pictures;
    private final boolean slides;
    private final Layout point;
    private final Layout copy = new Layout("Copy", List.of(new Field(COPIED, Kind.MATRIX),
            new Field(WEARS, Kind.REAL)));
    private final Layout passed = new Layout("Passed", List.of(new Field("at", Kind.TRIPLE),
            new Field("faces", Kind.TRIPLE), new Field("from", Kind.TRIPLE)));
    private final Layout frame = new Layout("Frame", List.of(new Field("seen", Kind.MATRIX),
            new Field("sunTowards", Kind.TRIPLE), new Field("sun", Kind.TRIPLE), new Field("ambient", Kind.TRIPLE),
            new Field("sky", Kind.TRIPLE), new Field("ground", Kind.TRIPLE), new Field("beam", Kind.MATRIX),
            new Field("eased", Kind.PAIR), new Field("rays", Kind.PAIR), new Field("mirrors", Kind.REAL),
            new Field("bright", Kind.REAL), new Field("eye", Kind.TRIPLE), new Field("lamps", Kind.QUAD)));
    private final Layout draw;
    private final Layout heeded;
    private final Layout heededCopy;

    /** The layouts, for looks that ask rays where {@code rays}: each made here, once, and handed out from then on. */
    public Laid(final boolean rays) {
        this(rays, false, false);
    }

    private Laid(final boolean rays, final boolean pictures, final boolean slides) {
        this.rays = rays;
        this.pictures = pictures;
        this.slides = slides;
        this.point = new Layout("Point", also(List.of(new Field("point", Kind.TRIPLE), new Field("facing",
                Kind.TRIPLE), new Field("on", Kind.TRIPLE)), new Field(LIES, Kind.REAL)));
        this.draw = new Layout("Draw", also(List.of(new Field("placed", Kind.MATRIX), new Field("coarsened",
                Kind.REAL), new Field("tint", Kind.TRIPLE), new Field(WEARS, Kind.REAL)), new Field(BAND,
                        Kind.TRIPLE), new Field(WAY_ACROSS, Kind.REAL), new Field(MOVED, Kind.TRIPLE),
                new Field(WAY_ALONG, Kind.REAL)));
        this.heeded = heeded(draw);
        this.heededCopy = heeded(copy);
    }

    /** {@code fields}, and for looks whose points slide {@code more} after them. */
    private List<Field> also(final List<Field> fields, final Field... more) {
        final List<Field> all = new ArrayList<>(fields);
        if (slides) {
            all.addAll(List.of(more));
        }
        return all;
    }

    /** What of {@code all} the looks declare: for looks that read no picture, all but which one is worn. */
    private Layout heeded(final Layout all) {
        return pictures ? all : new Layout(all.name(), all.fields().stream().filter(field -> !field.name().equals(
                WEARS)).toList());
    }

    /** Whether its looks ask rays. */
    public boolean rays() {
        return rays;
    }

    /** Whether its looks read pictures. */
    public boolean pictures() {
        return pictures;
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Laid laid && laid.rays == rays && laid.pictures == pictures
                && laid.slides == slides;
    }

    @Override
    public int hashCode() {
        return 4 * Boolean.hashCode(rays) + 2 * Boolean.hashCode(pictures) + Boolean.hashCode(slides);
    }

    @Override
    public String toString() {
        return "Laid[rays=" + rays + ", pictures=" + pictures + ", slides=" + slides + "]";
    }

    /** The layouts of looks that ask no rays: what any card draws. */
    public Laid() {
        this(false);
    }

    /**
     * The same layouts, for looks that ask rays where {@code able}: whether anything stands along a straight line
     * from a point, asked of whatever stands in the frame as the card keeps it. Only a card that answers rays
     * builds such looks.
     */
    public Laid asking(final boolean able) {
        return new Laid(able, pictures, slides);
    }

    /**
     * The same layouts, for looks that read pictures where {@code worn}: the long list of them the card keeps, of
     * which each thing drawn, or each copy of it, is told its own. What a point, a frame, a thing drawn and a copy are
     * told is laid out alike either way, so looks that read pictures and looks that read none are drawn in one frame,
     * and with the same copies.
     */
    public Laid picturing(final boolean worn) {
        return new Laid(rays, worn, slides);
    }

    /**
     * The same layouts, for looks whose points slide where {@code able}: a point of a mesh then says besides how high
     * it lies on a plainer form ({@code lies}), and each thing drawn is told what its rule goes by, of which and of
     * where a point is the look's own rule works out how far the point has slid ({@link Sliding}). A frame and a copy
     * are laid out alike either way, so what slides and what does not are drawn in one frame.
     */
    public Laid sliding(final boolean able) {
        return new Laid(rays, pictures, able);
    }

    /** Whether its looks' points slide. */
    public boolean slides() {
        return slides;
    }

    /** A telling of {@link #draw}, filled as far as {@code by} says it: how far the points of what is drawn slide. */
    public Filling slid(final Filling telling, final Sliding.Told by) {
        return telling.with(BAND, by.band().x(), by.band().y(), by.band().z()).with(WAY_ACROSS,
                by.across()).with(WAY_ALONG, by.along()).with(MOVED, by.moved().x(), by.moved().y(), by.moved().z());
    }

    /**
     * A point of a mesh: where it is, the way the thing's surface faces there, and where on the thing's surface it
     * is, which is what the surface's terms are worked out from. And, for looks whose points slide, how high it lies on
     * the plainer form.
     */
    public Layout point() {
        return point;
    }

    /**
     * One copy of a mesh, of the many one draw may make of it: what takes the mesh from its own frame to the frame of
     * the thing drawn, turned, moved and made bigger or smaller alike every way (never stretched one way more than
     * another, or the way its surface faces would come out wrong). A thing drawn once is drawn as one copy, unmoved.
     * And which picture of the card's list the copy wears ({@code wears}), for a look that reads any: its own, where it
     * says one; or nothing, and it wears what the draw says ({@link #draw}). Whoever fills a copy by hand must fill
     * both, whatever look it is for; {@link #copied} fills them.
     */
    public Layout copy() {
        return copy;
    }

    /** What of {@link #copy} a look's shaders declare: all, where they read pictures; else all but the picture. */
    public Layout heededCopy() {
        return heededCopy;
    }

    /** A copy taken from the mesh's own frame by {@code placed}, wearing whatever picture the draw says, if any. */
    public Filling copied(final Mat4 placed) {
        return copied(placed, 0);
    }

    /** The same, wearing the picture whose place in the card's list is {@code wears}; nothing, the draw's. */
    public Filling copied(final Mat4 placed, final int wears) {
        return new Filling(copy).with(COPIED, placed.columns()).with(WEARS, wears);
    }

    /** Where a vertex shader takes a copy in: straight after a point's fields. */
    public int copyPlace() {
        return point().fields().size();
    }

    /** What of a point a look that colours nothing takes: where it is, with how it may slide, and no more. */
    public List<String> placing() {
        return slides ? List.of("point", LIES) : List.of("point");
    }

    /**
     * Handed from the vertex shader on to the fragment shader: where on the thing the point is, in the thing's own
     * frame; the way its surface faces, in the world's; and where it is as the camera sees it, the eye at the middle.
     */
    public Layout passed() {
        return passed;
    }

    /**
     * Told once a frame: the camera's turning and flattening together; the way the sun shines, its light, and the
     * light that falls on everything alike; what is mirrored from above and from below; and, for shadows, where the
     * sun's own picture of the frame has a point the camera sees ({@code beam}), with how far a point is eased
     * before it is looked up there: so many centimetres the way its surface faces, and so much nearer the sun.
     * Or, for shadows found by rays ({@code rays}): how far a point is eased the way its surface faces before a
     * ray is sent from it toward the sun, and how far the ray reaches, both in centimetres; no reach, for a frame
     * whose shadows are not found so. Last, whether brightness is true ({@code bright}, one) or as it always was
     * (nothing): true, the light is in candelas a square metre, what a thing gives of its own is as bright as it
     * says, and nothing is held to what a screen shows; as it was, colours are what a screen shows, held to it. The
     * looks themselves are built for one or the other by the picture they draw on (their constant {@code WIDE}); the
     * field says it to whatever else reads the frame. Then where the eye is in the world ({@code eye}), in
     * centimetres, since a point is said from the eye; and how lights light what is drawn ({@code lamps}): the way,
     * nothing for their glow alone, one for each point lit by the lights nearest it, two for lights found by rays,
     * by chance; which time the picture is being made of so many, the number of the picture, and how many times it
     * is made. Lights light only a look built to draw with them (its constant {@code LAMPS}).
     */
    public Layout frame() {
        return frame;
    }

    /**
     * Where the lights a look is lit by are bound, as its shaders declare them and the card is told: numbers in
     * fours, laid out as {@link Lamping} lays them.
     */
    public int lampsBound() {
        return 4;
    }

    /**
     * Where the list of pictures is bound, for a look that reads any: by itself, in a set after everything else a look
     * is bound, since it is one and the same for every look of every frame.
     */
    public int picturesSet() {
        return 1;
    }

    /** Where in that set it is. */
    public int picturesBound() {
        return 0;
    }

    /**
     * Which of what a thing is told is its colour: what a thing that stands for rays answers a ray with is scaled
     * by it, so a thing painted a colour of its own answers in that colour.
     */
    public String tinted() {
        return "tint";
    }

    /** Where a look's frame is bound, as its shaders declare it and the card is told. */
    public int frameBound() {
        return 0;
    }

    /** Where what stands in the frame is bound for a look that asks rays of it, the same way. */
    public int standingBound() {
        return 2;
    }

    /**
     * Where the table of what each group of the triangles that stand answers a ray that meets it is bound, for a look
     * that asks rays, the same way: two numbers to a group, its colour and its glow, each three colours of eight
     * bits, red highest.
     */
    public int answersBound() {
        return 3;
    }

    /**
     * Which of what a thing drawn is told says where it stands: what whoever keeps the things of a frame, to
     * answer rays, takes of each.
     */
    public String stands() {
        return "placed";
    }

    /** Where the picture of depths a look looks things up in is bound, the same way. */
    public int depthsBound() {
        return 1;
    }

    /**
     * Told once for each thing drawn: where it stands, as the camera sees it; and how many times as far off it is to
     * seem as it is, each pixel on it counted as covering that many times as much of its surface. 1, for a thing
     * shown as it is; more, for a bench to show what the game would from further off without the thing shrinking.
     * And the thing's own colour, for a look whose surface takes its colour from the thing and not from its
     * material: one look then draws a thing of any colour. Last, which picture of the card's list it wears
     * ({@code wears}), for a look whose surface reads one: its place, as the picture says it. Nothing, for a thing that
     * wears none: a look that reads one all the same finds it white. A copy that says a picture of its own wears that
     * instead ({@link #copy}). Whoever fills this by hand must fill that too, whatever look it is for.
     */
    public Layout draw() {
        return draw;
    }

    /**
     * What of {@link #draw} a look's shaders declare: all of it, for looks that read pictures; for any other, all but
     * the picture, which is last, so what they declare lies where it does in the whole.
     */
    public Layout heeded() {
        return heeded;
    }
}
