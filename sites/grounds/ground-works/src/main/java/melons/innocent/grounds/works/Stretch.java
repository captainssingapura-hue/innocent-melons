package melons.innocent.grounds.works;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Massed;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;

import java.util.List;
import java.util.stream.Stream;

/**
 * A groundwork along a land and what lies on it, road sections or parts of them, worked out, each from what was stated
 * of it beforehand. It digs, and it has earth of its own; what it supports is on it.
 *
 * @param name   the groundwork's name
 * @param dug    what it digs out of the land, in the land's frame, in lengths one after another; none, where it only
 *               stands on that
 * @param banked its own earth, in as many lengths
 * @param laid   what lies on it, each by its name
 * @param earth  the top of its own earth, all of it, in the land's frame: of its faces only what is over the land as
 *               nature left it is among those it has; nothing, where all of it is
 * @param takes  what ground it takes for its own, in the land's frame
 */
public record Stretch(String name, List<Dug> dug, Body banked, List<Laid> laid, List<Flat> earth, Claim takes) {

    /**
     * Something of it, as it is met and as it is seen.
     *
     * @param at    where in the land's frame its own begins
     * @param solid its shape, in its own frame
     * @param faces its faces, in its own frame
     */
    public record Body(Spot at, Massed solid, Faces faces) {
    }

    /** Something that lies on it. */
    public record Laid(String name, Body body) {
    }

    public Stretch {
        dug = List.copyOf(dug);
        laid = List.copyOf(laid);
        earth = List.copyOf(earth);
        takes = takes.sharing(Stream.concat(dug.stream().flatMap(one -> one.flats().stream()), earth.stream())
                .toList());
    }

    /** One all of whose faces are among those it has. */
    public Stretch(final String name, final List<Dug> dug, final Body banked, final List<Laid> laid) {
        this(name, dug, banked, laid, List.of());
    }

    /** One that says nothing of the ground it takes: what it digs, and what earth of its own is over the land. */
    public Stretch(final String name, final List<Dug> dug, final Body banked, final List<Laid> laid,
                   final List<Flat> earth) {
        this(name, dug, banked, laid, earth, new Claim().dug(dug).and(Part.Is.RAISED, earth));
    }
}
