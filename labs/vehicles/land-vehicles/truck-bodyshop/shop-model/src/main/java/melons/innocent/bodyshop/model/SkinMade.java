package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.FrontWall;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * What covers a cab, as pieces and how they are joined: aluminium sheet glued on its sides, across its back, at the
 * windscreen's foot and underfoot; a cap of moulded fibre over its roof; its doors, each a skin with a frame behind;
 * and its glass, glued in from inside; the lamps on its roof; what its doors turn on and are opened by; and its
 * mirrors.
 *
 * @param skins its figures
 */
record SkinMade(CabSkins skins) {

    static final String SIDE = "cab side skin";
    static final String BEHIND = "sleeper side skin";
    static final String BACK = "cab back skin";
    static final String ROOF = "roof cap";
    static final String COWL = "cowl panel";
    static final String FLOOR = "cab floor";
    static final String DOOR = "door skin";
    static final String FRAME = "door frame";
    static final String LOCKER = "locker door";
    static final String SCREEN = "windscreen";
    static final String DOOR_WINDOW = "door window";
    static final String REAR_WINDOW = "back window";
    static final String SIDE_WINDOW = "sleeper window";
    static final String ROOF_WINDOW = "roof window";
    /** How far apart two are that are glued flat on each other, how far a pane goes on round its opening. */
    private static final double GLUE = 0.05;
    private static final double LAP = 1.5;
    /** How far a door's frame is clear of its window's opening. */
    private static final double CLEAR = 2.5;

    /** Its pieces. */
    List<Piece> pieces() {
        final SkinForms forms = new SkinForms(skins);
        final double side = thick(new CabParts.SideSkin());
        final double back = thick(new CabParts.BackSkin());
        final Traced opening = skins.door().skin().grown(skins.door().gap());
        final List<Piece> all = new ArrayList<>(List.of(
                sheet(SIDE, new CabParts.SideSkin(), true, forms.side(skins.side(), List.of(opening), side, side)),
                new Piece(ROOF, Group.BODYWORK, new CabParts.RoofCap(), false, Material.FIBRE, forms.roof(sleeps()
                        ? List.of(skins.high()) : List.of(), thick(new CabParts.RoofCap()))),
                sheet(BACK, new CabParts.BackSkin(), false, forms.back(skins.back(), sleeps() ? List.of()
                        : List.of(skins.rear(), left(skins.rear())), CabSkins.OFF + back, back)),
                sheet(COWL, new CabParts.CowlPanel(), false, forms.cowl(thick(new CabParts.CowlPanel()))),
                sheet(FLOOR, new CabParts.FloorPanel(), false, forms.floor(under(), thick(new CabParts.FloorPanel()))),
                sheet(DOOR, new CabParts.DoorSkin(), true, forms.side(skins.door().skin(), List.of(skins.door()
                        .window(), hardware().opening()), thick(new CabParts.DoorSkin()),
                        thick(new CabParts.DoorSkin()))),
                sheet(FRAME, new CabParts.DoorFrame(), true, frame(forms)),
                pane(SCREEN, new CabParts.Windscreen(), false, forms.screen(thick(new CabParts.Windscreen()))),
                pane(DOOR_WINDOW, new CabParts.DoorWindow(), true, forms.side(skins.door().window().grown(LAP),
                        List.of(), -GLUE, thick(new CabParts.DoorWindow())))));
        all.addAll(sleeps() ? sleeping(forms) : List.of(pane(REAR_WINDOW, new CabParts.BackWindow(), true,
                forms.back(skins.rear().grown(LAP), List.of(), CabSkins.OFF - GLUE,
                        thick(new CabParts.BackWindow())))));
        all.addAll(new RoofLamps(skins).pieces());
        all.addAll(hardware().pieces());
        all.addAll(new MirrorMade(skins).pieces());
        return all;
    }

    private List<Piece> sleeping(final SkinForms forms) {
        final double side = thick(new CabParts.SideSkin());
        final double locker = thick(new CabParts.LockerDoor());
        final double glass = thick(new CabParts.SideWindow());
        return List.of(
                sheet(BEHIND, new CabParts.SideSkin(), true, forms.side(skins.behind().orElseThrow(), List.of(
                        skins.window(), skins.locker().grown(CabSkins.GAP)), side, side)),
                sheet(LOCKER, new CabParts.LockerDoor(), true, forms.side(skins.locker(), List.of(), side, locker)),
                pane(SIDE_WINDOW, new CabParts.SideWindow(), true, forms.side(skins.window().grown(LAP), List.of(),
                        -GLUE, glass)),
                pane(ROOF_WINDOW, new CabParts.SideWindow(), true, forms.high(skins.high().grown(LAP), glass)));
    }

    /** What stands behind a door's skin: sheet round its edge, round its window, and across behind both. */
    private Mesh frame(final SkinForms forms) {
        final double thick = thick(new CabParts.DoorFrame());
        final double deep = skins.door().deep();
        final Traced edge = skins.door().frame();
        final Traced window = skins.door().window().grown(CLEAR);
        return new Blocks().joined(List.of(
                forms.side(edge, List.of(edge.grown(-thick)), -GLUE, deep),
                forms.side(window.grown(thick), List.of(window), -GLUE, deep),
                forms.side(edge, List.of(window), -GLUE - deep, thick)));
    }

    /** Where they are joined, to the cell and to each other. */
    List<Joint> joints() {
        final SafetyCell cell = skins.cell();
        final double top = skins.roof().seam().of(0);
        final double beam = cell.across().backBeam();
        final Traced window = skins.door().window();
        final Place glass = skins.ahead(1, 0.5);
        final List<Joint> all = new ArrayList<>(List.of(
                new Joint("hinge post", SIDE, on(50, cell.side().hinge()), Joining.BONDED),
                new Joint("roof rail", ROOF, on(top, 50), Joining.BONDED),
                new Joint(sleeps() ? "sleeper back beam 1" : "back beam", BACK, new Vec3(0, beam, skins.end()),
                        Joining.BONDED),
                new Joint("cowl beam", COWL, new Vec3(0, cell.across().cowl().up() + cell.sections().beam().deep() / 2,
                        cell.across().cowl().side() + cell.across().cowl().by()), Joining.BONDED),
                new Joint(SafetyCell.ROOT, FLOOR, new Vec3(0, under(), cell.side().lock()), Joining.BONDED),
                new Joint("hinge post", DOOR, on(50, 137.5), Joining.HINGE),
                new Joint(DOOR, FRAME, on(50, 134.4), Joining.BONDED),
                new Joint(DOOR, DOOR_WINDOW, on(window.up().getFirst(), window.on().getFirst()), Joining.BONDED),
                new Joint(SIDE, SCREEN, new Vec3(glass.across(), glass.up(), glass.along()), Joining.BONDED)));
        if (sleeps()) {
            all.addAll(List.of(
                    new Joint("sleeper side post", BEHIND, on(120, -28), Joining.BONDED),
                    new Joint(BEHIND, LOCKER, on(34, skins.locker().on().getLast()), Joining.HINGE),
                    new Joint(BEHIND, SIDE_WINDOW, edge(skins.window()), Joining.BONDED),
                    new Joint(ROOF, ROOF_WINDOW, edge(skins.high()), Joining.BONDED)));
        } else {
            all.add(new Joint(BACK, REAR_WINDOW, new Vec3(skins.rear().on().getFirst(), skins.rear().up().getFirst(),
                    skins.end() - CabSkins.OFF), Joining.BONDED));
        }
        all.addAll(new RoofLamps(skins).joints());
        all.addAll(hardware().joints());
        all.addAll(new MirrorMade(skins).joints());
        return all;
    }

    /** What its doors turn on and are opened by. */
    private HardwareMade hardware() {
        return new HardwareMade(skins);
    }

    private Vec3 edge(final Traced window) {
        return on(window.up().getFirst(), window.on().getFirst());
    }

    /** On the right side's glue, {@code up} and {@code along}. */
    private Vec3 on(final double up, final double along) {
        return new Vec3(skins.out(up), up, along);
    }

    private Piece sheet(final String name, final Leaf<?> kind, final boolean paired, final Mesh form) {
        return new Piece(name, Group.BODYWORK, kind, paired, Material.ALUMINIUM, form);
    }

    private Piece pane(final String name, final Leaf<?> kind, final boolean paired, final Mesh form) {
        return new Piece(name, Group.GLASS, kind, paired, Material.GLASS, form);
    }

    private Traced left(final Traced right) {
        return new Traced(right.on().stream().map(x -> -x).toList().reversed(), right.up().reversed());
    }

    private double under() {
        return new FrontWall(skins.cell()).floor() + GLUE;
    }

    private boolean sleeps() {
        return skins.cell().sleeper().isPresent();
    }

    private double thick(final Leaf<?> part) {
        return skins.cell().thick().of(part);
    }
}
