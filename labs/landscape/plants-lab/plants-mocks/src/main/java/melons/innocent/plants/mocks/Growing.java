package melons.innocent.plants.mocks;

import com.example.fxsuite.existence.Plants;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.PlantSheet.Crop;
import melons.innocent.plants.mocks.PlantSheet.Habit;
import melons.innocent.plants.mocks.PlantSheet.Rows;
import melons.innocent.plants.mocks.PlantSheet.Standing;
import melons.innocent.plants.mocks.PlantSheet.Trunk;
import melons.innocent.plants.mocks.PlantSheet.Wild;
import melons.innocent.plants.mocks.Strewn.Form;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Every plant a land may be planted with, each with the kind it is of, what is said of it, and its sheet. This is the
 * one place any of them is described: a land says which grows where, and whoever draws one, or is stopped by one, goes
 * by its sheet. One more plant is one more of these.
 *
 * <p>Its kind is by what whoever comes to it meets: so maize, which is pushed through over a person's head, and a
 * staked tomato are shrubs, and a cabbage is gone over as grass is.
 */
public enum Growing {

    BROADLEAF(new Plants.Tree(), "Broadleaf", "A tree in full leaf, of no species in particular.",
            new Standing(new Trunk(350, 28, 800, new Vec3(0.34, 0.26, 0.18)), new Crown.Round(800, 400, 500,
                    new Vec3(0.20, 0.42, 0.16))), new Shedding(new Leafing(110, 260, 100, 340),
                    new Vec3(0.42, 0.58, 0.22), new Vec3(0.62, 0.42, 0.14),
                    new Broad(new Vec3(0.34, 0.27, 0.21)).bare())),
    PALE_BROADLEAF(new Plants.Tree(), "Pale broadleaf", "The same, its leaves paler.",
            new Standing(new Trunk(350, 28, 800, new Vec3(0.34, 0.26, 0.18)), new Crown.Round(800, 400, 500,
                    new Vec3(0.36, 0.52, 0.18))), new Shedding(new Leafing(80, 220, 70, 300),
                    new Vec3(0.50, 0.64, 0.28), new Vec3(0.78, 0.62, 0.18),
                    new Broad(new Vec3(0.46, 0.39, 0.32)).bare())),
    CONIFER(new Plants.Tree(), "Conifer", "A fir or a spruce, of no species in particular: a trunk under two cones.",
            new Standing(new Trunk(220, 22, 1_000, new Vec3(0.34, 0.26, 0.18)), new Crown.Cones(List.of(new Crown.Cone(
                    180, 320, 820), new Crown.Cone(620, 230, 1_450)), new Vec3(0.12, 0.30, 0.18)))),
    SPRUCE(new Plants.Tree(), "Spruce", "Slim and dark, branched nearly to the ground, as one stands in a high wood.",
            new Standing(new Trunk(600, 21, 1_100, new Vec3(0.36, 0.30, 0.25)), new Crown.Cones(List.of(new Crown.Cone(
                    220, 290, 1_150), new Crown.Cone(780, 235, 1_680), new Crown.Cone(1_320, 160, 2_200)),
                    new Vec3(0.17, 0.34, 0.20)))),
    LARCH(new Plants.Tree(), "Larch", "Light green and open, its trunk seen between its branches, as in summer.",
            new Standing(new Trunk(1_700, 22, 1_100, new Vec3(0.42, 0.31, 0.24)), new Crown.Cones(List.of(
                    new Crown.Cone(480, 320, 900), new Crown.Cone(880, 285, 1_270), new Crown.Cone(1_250, 215, 1_620),
                    new Crown.Cone(1_560, 130, 2_000)), new Vec3(0.38, 0.52, 0.24))), new Shedding(new Leafing(60, 180,
                    200, 700), new Vec3(0.50, 0.66, 0.30), new Vec3(0.80, 0.58, 0.16), new Crown.Boughs(1_700, 2_000,
                    List.of(new Crown.Whorl(6, 560, 310, 480, 18, 0), new Crown.Whorl(6, 720, 300, 660, 18, 0),
                    new Crown.Whorl(6, 880, 285, 830, 17, 0), new Crown.Whorl(6, 1_050, 260, 1_000, 16, 0),
                    new Crown.Whorl(6, 1_220, 230, 1_180, 15, 0), new Crown.Whorl(5, 1_390, 190, 1_360, 14, 0),
                    new Crown.Whorl(5, 1_560, 145, 1_540, 13, 0), new Crown.Whorl(4, 1_730, 95, 1_730, 11, 0)),
                    new Vec3(0.43, 0.37, 0.29)))),
    OIL_PALM(new Plants.Tree(), "Oil palm", "A plantation's: a stout trunk under fronds of seven metres, up and over.",
            new Standing(new Trunk(900, 32, 950, new Vec3(0.33, 0.28, 0.22)), new Crown.Fronds(900, List.of(
                    new Crown.Fan(9, 520, 985, 700), new Crown.Fan(9, 550, 1_130, 960), new Crown.Fan(8, 400, 1_205,
                            1_250)), new Vec3(0.24, 0.40, 0.15)))),

    SHRUBS(new Plants.Shrub(), "Shrubs", "A patch of low bushes with grass between them.",
            new Wild(250, List.of(new Strewn(Form.BUSHES, 1, 0, 3, 55, 110, new Vec3(0.30, 0.42, 0.20)),
                    new Strewn(Form.TUFTS, 2, 0, 12, 25, 55, new Vec3(0.38, 0.54, 0.20)))),
            new Fading(new Leafing(60, 150, 40, 160), List.of(new Vec3(0.38, 0.32, 0.26),
                    new Vec3(0.68, 0.60, 0.38)))),
    GRASS(new Plants.GroundCover(), "Grass", "A patch of tufts, some of them dry.",
            new Wild(250, List.of(new Strewn(Form.TUFTS, 1, 0, 44, 16, 44, new Vec3(0.38, 0.54, 0.20)),
                    new Strewn(Form.TUFTS, 2, 0, 26, 12, 34, new Vec3(0.58, 0.66, 0.32)))),
            new Fading(new Leafing(40, 90, 40, 160), List.of(new Vec3(0.68, 0.60, 0.38),
                    new Vec3(0.76, 0.69, 0.47)))),
    FLOWERS(new Plants.GroundCover(), "Wild flowers", "A patch of tufts with yellow and white flowers among them.",
            new Wild(250, List.of(new Strewn(Form.TUFTS, 1, 0, 56, 16, 46, new Vec3(0.38, 0.54, 0.20)),
                    new Strewn(Form.HEADS, 1, 0, 14, 16, 46, new Vec3(0.92, 0.78, 0.20)),
                    new Strewn(Form.HEADS, 1, 14, 10, 16, 46, new Vec3(0.88, 0.86, 0.90)))),
            new Fading(new Leafing(40, 90, 40, 160), List.of(new Vec3(0.68, 0.60, 0.38)))),
    UNDERGROWTH(new Plants.GroundCover(), "Undergrowth", "A patch of ferns and small bushes, as under trees.",
            new Wild(250, List.of(new Strewn(Form.FERNS, 1, 0, 9, 30, 60, new Vec3(0.24, 0.42, 0.16)),
                    new Strewn(Form.BUSHES, 2, 0, 2, 30, 60, new Vec3(0.20, 0.34, 0.15)))),
            new Fading(new Leafing(50, 120, 30, 120), List.of(new Vec3(0.48, 0.33, 0.19),
                    new Vec3(0.34, 0.28, 0.22)))),

    CABBAGE(new Plants.GroundCover(), "Cabbage", "Blue-green heads in their outer leaves, 59 cm from row to row.",
            new Crop(new Rows(17, 22, 0), Habit.HEADED, 30, 50, new Vec3(0.34, 0.52, 0.42),
                    new Vec3(0.52, 0.70, 0.50)), new Sown(new Leafing(200, 300, 20, 40))),
    LETTUCE(new Plants.GroundCover(), "Lettuce", "Loose bright leaves with no head, 40 cm from row to row.",
            new Crop(new Rows(25, 30, 0), Habit.ROSETTE, 22, 34, new Vec3(0.46, 0.68, 0.22),
                    new Vec3(0.62, 0.80, 0.34)), new Sown(new Leafing(200, 300, 20, 40))),
    CAULIFLOWER(new Plants.GroundCover(), "Cauliflower", "White curds in long upright leaves, 71 cm from row to row.",
            new Crop(new Rows(14, 18, 0), Habit.HEADED, 48, 68, new Vec3(0.34, 0.50, 0.32),
                    new Vec3(0.88, 0.85, 0.72)), new Sown(new Leafing(200, 300, 20, 40))),
    TOMATO(new Plants.Shrub(), "Tomato", "Tied up to stakes, its fruit red among the leaves, 1.1 m from row to row.",
            new Crop(new Rows(9, 22, 0), Habit.STAKED, 150, 52, new Vec3(0.22, 0.44, 0.18),
                    new Vec3(0.78, 0.16, 0.08)), new Sown(new Leafing(200, 300, 20, 40))),
    MAIZE(new Plants.Shrub(), "Maize", "Over a person's head and in tassel, 77 cm from row to row.",
            new Crop(new Rows(13, 36, 0), Habit.STALKED, 230, 90, new Vec3(0.36, 0.56, 0.18),
                    new Vec3(0.66, 0.58, 0.34)), new Sown(new Leafing(200, 300, 20, 40))),
    POTATO(new Plants.GroundCover(), "Potato", "Low bushes along ridges of drawn-up soil, 77 cm from row to row.",
            new Crop(new Rows(13, 30, 20), Habit.BUSHY, 42, 56, new Vec3(0.24, 0.42, 0.18),
                    new Vec3(0.42, 0.30, 0.20)), new Sown(new Leafing(200, 300, 20, 40))),
    WHEAT(new Plants.GroundCover(), "Wheat", "Drilled close and in ear, as in June; each row is two drilled ones.",
            new Crop(new Rows(40, 40, 0), Habit.EARED, 80, 30, new Vec3(0.34, 0.50, 0.26),
                    new Vec3(0.60, 0.66, 0.36)), new Sown(new Leafing(60, 150, 20, 40))),
    BARLEY(new Plants.GroundCover(), "Barley", "Drilled close and in ear, paler than wheat and sooner ripe.",
            new Crop(new Rows(40, 40, 0), Habit.EARED, 75, 30, new Vec3(0.50, 0.60, 0.30),
                    new Vec3(0.76, 0.72, 0.44)), new Sown(new Leafing(60, 150, 20, 40))),
    OILSEED_RAPE(new Plants.GroundCover(), "Oilseed rape", "Drilled close and in flower, as in May: yellow all over.",
            new Crop(new Rows(40, 40, 0), Habit.FLOWERED, 130, 34, new Vec3(0.34, 0.50, 0.26),
                    new Vec3(0.90, 0.80, 0.14)), new Sown(new Leafing(60, 150, 20, 40)));

    private final Leaf<?> kind;
    private final String title;
    private final String said;
    private final PlantSheet sheet;
    /** What it is like when it is not in full leaf; nothing, for what is the same all year. */
    private final Optional<Yearly> yearly;

    Growing(final Leaf<?> kind, final String title, final String said, final PlantSheet sheet) {
        this(kind, title, said, sheet, Optional.empty());
    }

    Growing(final Leaf<?> kind, final String title, final String said, final PlantSheet sheet,
            final Yearly yearly) {
        this(kind, title, said, sheet, Optional.of(yearly));
    }

    Growing(final Leaf<?> kind, final String title, final String said, final PlantSheet sheet,
            final Optional<Yearly> yearly) {
        this.kind = kind;
        this.title = title;
        this.said = said;
        this.sheet = sheet;
        this.yearly = yearly;
    }

    /** The kind of plant it is. */
    public Leaf<?> kind() {
        return kind;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** What is said of it. */
    public String said() {
        return said;
    }

    /** Its figures, in full leaf. */
    public PlantSheet sheet() {
        return sheet;
    }

    Optional<Yearly> yearly() {
        return yearly;
    }

    /** By what it comes out and goes; nothing, where it is the same all year. */
    public Optional<Leafing> leafing() {
        return yearly.map(Yearly::by);
    }

    /** It in every look it may have. */
    public List<Guise> guises() {
        final List<Boolean> snowed = tree() ? List.of(false, true) : List.of(false);
        return Stream.of(InLeaf.values()).filter(leaf -> leaf == InLeaf.FULL || yearly.isPresent()).flatMap(
                leaf -> snowed.stream().map(under -> new Guise(this, new Look(leaf, under)))).toList();
    }

    /** Whether it stands one by one; else it is a patch of ground. */
    public boolean tree() {
        return sheet instanceof Standing;
    }

    /** Whether somebody planted it, in rows. */
    public boolean crop() {
        return sheet instanceof Crop;
    }

    /** How far a patch of it reaches from its middle each way, in centimetres: nothing, for a tree. */
    public double aside() {
        return sheet.aside();
    }

    /** How high it is at its own size, in centimetres. */
    public double high() {
        return sheet.high();
    }
}
