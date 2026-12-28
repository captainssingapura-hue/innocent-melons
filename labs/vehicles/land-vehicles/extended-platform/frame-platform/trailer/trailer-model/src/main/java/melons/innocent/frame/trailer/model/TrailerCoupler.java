package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.coupling.TrailerPin;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.CouplerDeck;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What a container trailer is drawn by: the plate under its neck, what stiffens that, and the pin through it.
 *
 * @param frame the frame they are of
 * @param pin   the pin
 */
record TrailerCoupler(ContainerTrailerFrame frame, TrailerPin pin) {

    static final String PLATE = "coupler plate";
    static final String STIFFENER = "coupler stiffener";
    static final String PIN = "trailer pin";
    private static final int ROUND = 40;
    /** The collar the pin hangs by, how far round and how thick; and how much room its hole leaves it. */
    private static final double COLLAR = 6.4;
    private static final double COLLAR_HIGH = 1.2;
    private static final double ROOM = 0.02;

    TrailerCoupler(final ContainerTrailerFrame frame) {
        this(frame, new TrailerPin());
    }

    List<TrailerPiece> pieces() {
        return List.of(plate(), stiffener(), hung());
    }

    /** Where the pin comes to on a fifth wheel: the middle of the plate's underside. */
    Vec3 under() {
        return new Vec3(0, frame.level() - frame.thick().of(new FrameParts.CouplerPlate()), 0);
    }

    private TrailerPiece plate() {
        final CouplerDeck is = frame.coupler();
        final List<Spot> right = List.of(new Spot(is.half(), is.front()), new Spot(is.half(), is.broad()),
                new Spot(is.within().out(), is.broad()), new Spot(is.within().out(), is.tail()),
                new Spot(is.within().in(), is.back()));
        final List<Spot> round = new ArrayList<>(right);
        right.reversed().forEach(s -> round.add(new Spot(-s.u(), s.v())));
        return new TrailerPiece(PLATE, new FrameParts.CouplerPlate(), Group.FRAME, new Made(Material.STEEL, false),
                false, Collections.singletonMap(TrailerLadder.DRAWN, under()), List.of(new Slabs().up(round, List.of(
                new Outlines(ROUND).circle(new Spot(0, 0), pin.wide() + ROOM)), under().y(), is.level())));
    }

    /** All that is on the plate, each piece ending where the next begins. */
    private TrailerPiece stiffener() {
        final CouplerDeck is = frame.coupler();
        final CouplerDeck.Hats hats = is.hats();
        final double thick = frame.thick().of(new FrameParts.CouplerStiffener());
        final double top = is.level() + is.high();
        final Slabs slabs = new Slabs();
        final List<Mesh> forms = new ArrayList<>(List.of(hat(hats.front(), hats.first(), thick), hat(hats.second(),
                hats.back(), thick)));
        for (final int side : List.of(1, -1)) {
            forms.add(slabs.along(slabs.channel(side * is.ribs().in(), side * is.ribs().out(), is.level(), top, thick),
                    List.of(), hats.front(), is.front()));
            forms.add(slabs.box(new Vec3(side * is.beside() - thick / 2, is.level(), hats.second()),
                    new Vec3(side * is.beside() + thick / 2, top, hats.first())));
        }
        return new TrailerPiece(STIFFENER, new FrameParts.CouplerStiffener(), Group.FRAME, false, forms);
    }

    /** One of the hats, from {@code front} to {@code back}. */
    private Mesh hat(final double front, final double back, final double thick) {
        final CouplerDeck is = frame.coupler();
        final double feet = is.hats().feet();
        final double crown = is.level() + is.high() - thick;
        return new Slabs().across(new BentStrip(List.of(new Spot(front, is.level()), new Spot(front - feet, is.level()),
                new Spot(front - feet, crown), new Spot(back + feet, crown), new Spot(back + feet, is.level()),
                new Spot(back, is.level())), -thick).outline(), -is.reach(), is.reach());
    }

    /** The pin, through the plate, its collar on top. */
    private TrailerPiece hung() {
        final Vec3 on = new Vec3(0, frame.level(), 0);
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> forms = new ArrayList<>(pin.meshes(under()));
        forms.add(shapes.drum(under(), on, pin.wide()));
        forms.add(shapes.drum(on, on.plus(new Vec3(0, COLLAR_HIGH, 0)), COLLAR));
        return new TrailerPiece(PIN, new ServiceParts.TrailerPin(), Group.COUPLING, false, forms);
    }
}
