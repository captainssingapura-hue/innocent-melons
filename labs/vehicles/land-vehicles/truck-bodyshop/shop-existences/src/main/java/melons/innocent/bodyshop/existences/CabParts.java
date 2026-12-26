package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Cab parts: the kinds of part a truck's cab is broken down into, by what each does in it, as far as it is
 * made. Its safety cell: the frame at each side, a door's opening in it; the beams across between the two; those its
 * floor lies on; and what holds the corners where they meet. Its front wall, and what a box behind it
 * to sleep in is framed by. And what covers all that: its skins, its doors and its glass.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code CabParts.md}.
 */
public record CabParts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("cab parts", new CabPart(), List.of(
                new Sill(), new HingePost(), new WindscreenPillar(), new RoofRail(), new LockPost(), new BackPost(),
                new CowlBeam(), new WindscreenHeader(), new RoofBow(), new BackBeam(),
                new FloorRail(), new FloorCrossmember(), new FootBeam(), new EngineHoop(), new HoopStrut(),
                new CornerGusset(),
                new WallSheet(), new EngineCover(),
                new CornerPost(), new SidePost(), new WaistRail(), new RoofPost(), new ShoulderRail(),
                new SideSkin(), new BackSkin(), new RoofCap(), new CowlPanel(), new FloorPanel(),
                new DoorSkin(), new DoorFrame(), new LockerDoor(),
                new DoorHinge(), new HandleCup(), new DoorHandle(), new GrabHandle(),
                new Windscreen(), new DoorWindow(), new SideWindow(), new BackWindow(),
                new MirrorArm(), new MirrorHousing(), new MirrorGlass(), new ConvexMirror()),
                Meanings.INSTANCE.beside(CabParts.class));
    }

    /** The root: a part of a cab. */
    public record CabPart() implements L0 {
    }

    // The side frames: round each door
    public record SideFrame() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record Sill() implements Leaf<SideFrame> { public SideFrame parent() { return new SideFrame(); } }
    public record HingePost() implements Leaf<SideFrame> { public SideFrame parent() { return new SideFrame(); } }
    public record WindscreenPillar() implements Leaf<SideFrame> {
        public SideFrame parent() { return new SideFrame(); }
    }
    public record RoofRail() implements Leaf<SideFrame> { public SideFrame parent() { return new SideFrame(); } }
    public record LockPost() implements Leaf<SideFrame> { public SideFrame parent() { return new SideFrame(); } }
    public record BackPost() implements Leaf<SideFrame> { public SideFrame parent() { return new SideFrame(); } }

    // Beams across, over the floor
    public record CrossBeams() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record CowlBeam() implements Leaf<CrossBeams> { public CrossBeams parent() { return new CrossBeams(); } }
    public record WindscreenHeader() implements Leaf<CrossBeams> {
        public CrossBeams parent() { return new CrossBeams(); }
    }
    public record RoofBow() implements Leaf<CrossBeams> { public CrossBeams parent() { return new CrossBeams(); } }
    public record BackBeam() implements Leaf<CrossBeams> { public CrossBeams parent() { return new CrossBeams(); } }

    // What the floor lies on, and what goes over the engine's end
    public record FloorFrame() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record FloorRail() implements Leaf<FloorFrame> { public FloorFrame parent() { return new FloorFrame(); } }
    public record FloorCrossmember() implements Leaf<FloorFrame> {
        public FloorFrame parent() { return new FloorFrame(); }
    }
    public record FootBeam() implements Leaf<FloorFrame> { public FloorFrame parent() { return new FloorFrame(); } }
    public record EngineHoop() implements Leaf<FloorFrame> { public FloorFrame parent() { return new FloorFrame(); } }
    public record HoopStrut() implements Leaf<FloorFrame> { public FloorFrame parent() { return new FloorFrame(); } }

    // What holds the corners
    public record Corners() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record CornerGusset() implements Leaf<Corners> { public Corners parent() { return new Corners(); } }

    // What a box behind it, to sleep in, has besides more of the same
    public record SleeperFrame() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record CornerPost() implements Leaf<SleeperFrame> {
        public SleeperFrame parent() { return new SleeperFrame(); }
    }
    public record SidePost() implements Leaf<SleeperFrame> {
        public SleeperFrame parent() { return new SleeperFrame(); }
    }
    public record WaistRail() implements Leaf<SleeperFrame> {
        public SleeperFrame parent() { return new SleeperFrame(); }
    }
    public record RoofPost() implements Leaf<SleeperFrame> {
        public SleeperFrame parent() { return new SleeperFrame(); }
    }
    public record ShoulderRail() implements Leaf<SleeperFrame> {
        public SleeperFrame parent() { return new SleeperFrame(); }
    }

    // What closes its front, under the windscreen
    public record FrontWall() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record WallSheet() implements Leaf<FrontWall> { public FrontWall parent() { return new FrontWall(); } }
    public record EngineCover() implements Leaf<FrontWall> { public FrontWall parent() { return new FrontWall(); } }

    // What covers it, outside and underfoot
    public record Skins() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record SideSkin() implements Leaf<Skins> { public Skins parent() { return new Skins(); } }
    public record BackSkin() implements Leaf<Skins> { public Skins parent() { return new Skins(); } }
    public record RoofCap() implements Leaf<Skins> { public Skins parent() { return new Skins(); } }
    public record CowlPanel() implements Leaf<Skins> { public Skins parent() { return new Skins(); } }
    public record FloorPanel() implements Leaf<Skins> { public Skins parent() { return new Skins(); } }

    // What shuts its doorways
    public record Doors() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record DoorSkin() implements Leaf<Doors> { public Doors parent() { return new Doors(); } }
    public record DoorFrame() implements Leaf<Doors> { public Doors parent() { return new Doors(); } }
    public record LockerDoor() implements Leaf<Doors> { public Doors parent() { return new Doors(); } }

    // What a door turns on and is opened by, and what is held on to climbing in
    public record Hardware() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record DoorHinge() implements Leaf<Hardware> { public Hardware parent() { return new Hardware(); } }
    public record HandleCup() implements Leaf<Hardware> { public Hardware parent() { return new Hardware(); } }
    public record DoorHandle() implements Leaf<Hardware> { public Hardware parent() { return new Hardware(); } }
    public record GrabHandle() implements Leaf<Hardware> { public Hardware parent() { return new Hardware(); } }

    // What is looked behind in
    public record Mirrors() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record MirrorArm() implements Leaf<Mirrors> { public Mirrors parent() { return new Mirrors(); } }
    public record MirrorHousing() implements Leaf<Mirrors> { public Mirrors parent() { return new Mirrors(); } }
    public record MirrorGlass() implements Leaf<Mirrors> { public Mirrors parent() { return new Mirrors(); } }
    public record ConvexMirror() implements Leaf<Mirrors> { public Mirrors parent() { return new Mirrors(); } }

    // What is looked out of
    public record Glazing() implements L1<CabPart> { public CabPart parent() { return new CabPart(); } }
    public record Windscreen() implements Leaf<Glazing> { public Glazing parent() { return new Glazing(); } }
    public record DoorWindow() implements Leaf<Glazing> { public Glazing parent() { return new Glazing(); } }
    public record SideWindow() implements Leaf<Glazing> { public Glazing parent() { return new Glazing(); } }
    public record BackWindow() implements Leaf<Glazing> { public Glazing parent() { return new Glazing(); } }
}
