package melons.innocent.frame.gearbox;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.GearWheel;
import melons.innocent.extended.gearbox.TurnedPart;
import melons.innocent.parts.core.Made;
import melons.innocent.vehiclelab.forms.Meshing;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Toothed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where a gearbox's gears are and how their teeth go between each other's: each pair on the shafts, the idler, and the
 * planets round their sun.
 *
 * @param figures what the gearbox is made to
 * @param made    what its gears are of
 */
record GearsLaid(GearboxFigures figures, Made made) {

    private static final int ROUND = 48;
    /** How much more than its shaft what is free to turn on it is, for the needles between. */
    private static final double FREE = 0.06;
    private static final double DOWN = -Math.PI / 2;

    /** Where its lay shaft is; the others are at nought. */
    Spot lay() {
        return new Spot(0, -figures.rows().apart());
    }

    /** How far across a gear of {@code pair} is for each tooth: the two of them fill what is between their shafts. */
    double module(final GearboxTeeth.Pair pair) {
        return 2 * figures.rows().apart() / (pair.upper() + pair.lay());
    }

    /** The one of {@code pair} on the input or the main shaft, {@code along} it, free on it; locked at {@code dogs}. */
    Mesh upper(final GearboxTeeth.Pair pair, final Spot along, final TurnedPart shaft, final Dogs dogs) {
        final Toothed teeth = new Toothed(pair.upper(), module(pair), figures.rows().lean(), figures.rows().slack(),
                shaft.out(along.u()) + FREE, ROUND);
        return dogged(teeth, along, 0, dogs);
    }

    /** The one on the lay shaft that turns with it, fixed on it. */
    Mesh lower(final GearboxTeeth.Pair pair, final Spot along, final TurnedPart shaft) {
        final Toothed teeth = new Toothed(pair.lay(), module(pair), -figures.rows().lean(), figures.rows().slack(),
                shaft.out((along.u() + along.v()) / 2), ROUND);
        return wheel(teeth, along, new Meshing(pair.upper(), 0).with(DOWN, pair.lay()).turned(), List.of())
                .form(lay());
    }

    /** Which sides of a gear a sleeve locks it on. */
    enum Dogs {
        AHEAD, BEHIND, BOTH
    }

    /** Those for going back, all three straight: on the lay shaft, the idler, and on the main shaft. */
    Mesh backLay(final TurnedPart shaft) {
        return wheel(back(figures.teeth().reverse().lay(), shaft.out(middle())), figures.rows().reverse(),
                0, List.of()).form(lay());
    }

    Mesh idler(final TurnedPart shaft) {
        return wheel(back(figures.teeth().idler(), shaft.out(middle()) + FREE), figures.rows().reverse(),
                idling().turned(), List.of()).form(idle());
    }

    Mesh backMain(final TurnedPart shaft) {
        final Spot at = idle();
        final double turned = idling().with(Math.atan2(-at.v(), -at.u()), figures.teeth().reverse().upper()).turned();
        return dogged(back(figures.teeth().reverse().upper(), shaft.out(middle()) + FREE), figures.rows().reverse(),
                turned, Dogs.AHEAD);
    }

    /** Where the idler's middle is: as far from each of the others as its teeth and theirs are, on the right. */
    Spot idle() {
        final double module = figures.rows().module();
        final double apart = figures.rows().apart();
        final int teeth = figures.teeth().idler();
        final double main = module * (figures.teeth().reverse().upper() + teeth) / 2;
        final double lay = module * (figures.teeth().reverse().lay() + teeth) / 2;
        final double down = (main * main - lay * lay + apart * apart) / (2 * apart);
        return new Spot(Math.sqrt(main * main - down * down), -down);
    }

    private Meshing idling() {
        final Spot way = lay().to(idle());
        return new Meshing(figures.teeth().reverse().lay(), 0).with(Math.atan2(way.v(), way.u()),
                figures.teeth().idler());
    }

    private double middle() {
        return (figures.rows().reverse().u() + figures.rows().reverse().v()) / 2;
    }

    private Toothed back(final int teeth, final double bore) {
        return new Toothed(teeth, figures.rows().module(), 0, figures.rows().slack(), bore, ROUND);
    }

    /** The planets' sun, on the main shaft's end. */
    Mesh sun(final TurnedPart shaft) {
        return wheel(planetary(figures.teeth().planets().sun(), shaft.steps().getLast().out()),
                figures.range().teeth(), 0, List.of()).form(new Spot(0, 0));
    }

    /** Planet {@code i}, on what carries it. */
    Mesh planet(final int i) {
        return wheel(planetary(figures.teeth().planets().planet(), figures.range().pin() + FREE),
                figures.range().teeth(), planetTurned(i), List.of()).form(orbit(i));
    }

    /** Where planet {@code i} is. */
    Spot orbit(final int i) {
        final GearboxTeeth.Planets of = figures.teeth().planets();
        final double out = figures.range().module() * (of.sun() + of.planet()) / 2;
        return new Spot(out * Math.cos(way(i)), out * Math.sin(way(i)));
    }

    /** How far round the ring is, for the planets' teeth to go between its. */
    double ringTurned() {
        final GearboxTeeth.Planets of = figures.teeth().planets();
        return way(0) - (way(0) - planetTurned(0)) * of.planet() / of.ring();
    }

    private double way(final int i) {
        return Math.PI * (2 * i + 1) / figures.teeth().planets().count();
    }

    private double planetTurned(final int i) {
        final GearboxTeeth.Planets of = figures.teeth().planets();
        return new Meshing(of.sun(), 0).with(way(i), of.planet()).turned();
    }

    private Toothed planetary(final int teeth, final double bore) {
        return new Toothed(teeth, figures.range().module(), 0, figures.rows().slack(), bore, ROUND);
    }

    /** What the planets turn on. */
    List<Mesh> pins() {
        final List<Mesh> all = new ArrayList<>();
        for (int i = 0; i < figures.teeth().planets().count(); i++) {
            final Spot at = orbit(i);
            all.add(new Shapes(ROUND).drum(new Vec3(at.u(), at.v(), -figures.range().carrier().to()),
                    new Vec3(at.u(), at.v(), -figures.range().output().from()), figures.range().pin()));
        }
        return all;
    }

    private Mesh dogged(final Toothed teeth, final Spot along, final double turned, final Dogs dogs) {
        final Spot dog = figures.rows().dog();
        final List<GearWheel.Disc> discs = new ArrayList<>();
        if (dogs != Dogs.BEHIND) {
            discs.add(new GearWheel.Disc(-along.u(), dog.v() - along.u(), dog.u(), teeth.bore(), Optional.empty()));
        }
        if (dogs != Dogs.AHEAD) {
            discs.add(new GearWheel.Disc(-along.v() - dog.v(), -along.v(), dog.u(), teeth.bore(), Optional.empty()));
        }
        return wheel(teeth, along, turned, discs).form(new Spot(0, 0));
    }

    private GearWheel wheel(final Toothed teeth, final Spot along, final double turned,
                            final List<GearWheel.Disc> discs) {
        return new GearWheel(List.of(new GearWheel.Row(teeth, -along.v(), -along.u(), turned)), discs, ROUND, made);
    }
}
