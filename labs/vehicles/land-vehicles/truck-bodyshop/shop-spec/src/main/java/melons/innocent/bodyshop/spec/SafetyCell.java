package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.existences.MountParts;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.frame.truck.spec.CabKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A truck cab's safety cell said as figures: hollow bars in two side frames, the beams across between them, what the
 * floor lies on, and the plates in the corners; and how thick each kind is. A day cab's; or, with a box behind it to
 * sleep in, open to that, its back posts, its roof bows and the beam across its back left out and the box's own there.
 *
 * @param side     where a side frame's bars run
 * @param across   where the beams across over the floor do
 * @param floor    where what the floor lies on does
 * @param sleeper  the box behind it, if it has one
 * @param sections how big the bars are outside
 * @param thick    how thick each kind's walls are
 */
public record SafetyCell(SideLines side, CrossLines across, FloorLines floor, Optional<SleeperLines> sleeper,
                         CellSections sections, Thicknesses thick) {

    /** What it is put together from. */
    public static final String ROOT = FloorBars.crossmember(2);
    private static final String SEAT = "cab spring seat";

    /** The day cab's. */
    public SafetyCell() {
        this(CabKind.DAY);
    }

    /** That of a cab of a {@code kind}, its walls as thick as chosen. */
    public SafetyCell(final CabKind kind) {
        this(new SideLines(), new CrossLines(), new FloorLines(), kind == CabKind.DAY ? Optional.empty()
                : Optional.of(new SleeperLines()), new CellSections(), new InsideWalls().added(new Thicknesses(0.6))
                .with(new CabParts.Sill(), 0.5).with(new CabParts.RoofRail(), 0.5)
                .with(new CabParts.CowlBeam(), 0.5).with(new CabParts.WindscreenHeader(), 0.5)
                .with(new CabParts.RoofBow(), 0.5).with(new CabParts.BackBeam(), 0.5)
                .with(new CabParts.FloorCrossmember(), 0.7).with(new CabParts.FootBeam(), 0.7)
                .with(new CabParts.EngineHoop(), 0.7).with(new CabParts.HoopStrut(), 0.4)
                .with(new MountParts.SpringSeat(), 0.8)
                .with(new CabParts.WallSheet(), 0.2).with(new CabParts.EngineCover(), 0.3)
                .with(new CabParts.SidePost(), 0.4).with(new CabParts.WaistRail(), 0.3)
                .with(new CabParts.RoofPost(), 0.4).with(new CabParts.ShoulderRail(), 0.4)
                .with(new CabParts.SideSkin(), 0.15).with(new CabParts.BackSkin(), 0.15)
                .with(new CabParts.RoofCap(), 0.35).with(new CabParts.CowlPanel(), 0.15)
                .with(new CabParts.FloorPanel(), 0.3).with(new CabParts.DoorSkin(), 0.15)
                .with(new CabParts.DoorFrame(), 0.15).with(new CabParts.LockerDoor(), 0.2)
                .with(new CabParts.Windscreen(), 0.65).with(new CabParts.DoorWindow(), 0.4)
                .with(new CabParts.SideWindow(), 0.4).with(new CabParts.BackWindow(), 0.4)
                .with(new CabParts.DoorHinge(), 0.5).with(new CabParts.HandleCup(), 0.2)
                .with(new CabParts.DoorHandle(), 0.8).with(new CabParts.GrabHandle(), 0.3)
                .with(new CabParts.MirrorArm(), 0.4).with(new CabParts.MirrorHousing(), 0.25)
                .with(new CabParts.MirrorGlass(), 0.3).with(new CabParts.ConvexMirror(), 0.3));
    }

    /** Every bar of it, one of each pair. */
    public List<CellBar> bars() {
        final List<CellBar> all = new ArrayList<>(sides().all());
        all.addAll(crossing().all());
        all.addAll(under().all());
        all.removeIf(b -> !has(b.name()));
        behind().ifPresent(b -> all.addAll(b.all()));
        return all;
    }

    /** The plates in its corners, one of each pair. */
    public List<CellGusset> gussets() {
        final List<CellGusset> all = new ArrayList<>(new CellCorners(this, sides(), under()).all());
        all.removeIf(g -> !has(g.in()) || !has(g.to()));
        behind().ifPresent(b -> all.addAll(new SleeperJoints(b).gussets()));
        return all;
    }

    /** Where its parts are joined, from its root on. */
    public List<CellJoint> joints() {
        final List<CellJoint> all = new ArrayList<>(new CellJoints(this).all());
        all.removeIf(j -> !has(j.carrier()) || !has(j.carried()));
        behind().ifPresent(b -> all.addAll(new SleeperJoints(b).all()));
        return all;
    }

    /** Where it is held up: under its floor rails ahead, and by its back crossmember behind. */
    public List<CellHold> held() {
        return List.of(new CellHold(FloorBars.RAIL, "cab foot", new Place(floor.rail(), 0, floor.mount())),
                sleeper.map(s -> new CellHold(SleeperBars.BACK, SEAT, new Place(s.seat(), under().crossUp(),
                        -s.length()))).orElseGet(() -> new CellHold(FloorBars.crossmember(0), SEAT,
                                new Place(floor.rail(), under().crossUp(), 0))));
    }

    /** The same, {@code part} {@code centimetres} thick: as big outside, so only its walls change. */
    public SafetyCell thickened(final Leaf<?> part, final double centimetres) {
        return new SafetyCell(side, across, floor, sleeper, sections, thick.with(part, centimetres));
    }

    /** Whether it has the bar of a day cab's called {@code name}: a box behind it takes the place of some. */
    private boolean has(final String name) {
        return sleeper.isEmpty() || !name.equals(SideBars.BACK) && !name.equals(CrossBars.BEAM)
                && IntStream.range(0, across.bows().size()).noneMatch(k -> name.equals(CrossBars.bow(k)));
    }

    private Optional<SleeperBars> behind() {
        return sleeper.map(s -> new SleeperBars(s, this));
    }

    SideBars sides() {
        return new SideBars(side, sections);
    }

    CrossBars crossing() {
        return new CrossBars(across, side, sections);
    }

    FloorBars under() {
        return new FloorBars(floor, side, across.cowl().up(), sections);
    }
}
