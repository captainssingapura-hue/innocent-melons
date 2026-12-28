package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What keeps a crank turning evenly from one cylinder's push to the next, and what its clutch is pressed on: a heavy
 * disc bolted behind the crank by a boss, hollowed behind for the clutch's own middle, its edge stepped for the ring
 * its starter turns it by.
 *
 * @param radius how far round it is, inside that ring
 * @param thick  how thick its disc is
 * @param boss   its boss: how far round, and how long
 * @param bore   how far round the hole in its middle is
 * @param hollow what is hollowed behind: how far round, and how deep
 * @param crank  the holes for the bolts that hold it to the crank
 * @param clutch the holes for those that hold the clutch to it
 * @param ring   the ring its starter turns it by
 * @param set    how far behind its disc's front that is
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record Flywheel(double radius, double thick, Spot boss, double bore, Spot hollow, GearWheel.Holes crank,
                       GearWheel.Holes clutch, StarterRing ring, double set, int round, Made made) {
    public Flywheel {
        if (hollow.v() >= thick || hollow.u() >= radius || bore >= boss.u() || boss.u() > hollow.u()) {
            throw new IllegalArgumentException("a disc of " + radius + " by " + thick + " hollowed by " + hollow);
        }
    }

    /**
     * It, called {@code name}, about the engine's own line, its boss's front {@code front} along it. Its points: its
     * front; where its ring's front is; and the middle of what its clutch is pressed on.
     */
    public Part part(final String name, final double front) {
        final double disc = front - boss.v();
        final double floor = disc - thick + hollow.v();
        final Optional<GearWheel.Holes> bolts = Optional.of(crank);
        final List<GearWheel.Disc> discs = new ArrayList<>(List.of(
                new GearWheel.Disc(disc, front, boss.u(), bore, bolts),
                new GearWheel.Disc(floor, disc, hollow.u(), bore, bolts),
                new GearWheel.Disc(disc - thick, disc, radius, hollow.u(), Optional.of(clutch))));
        return new GearWheel(List.of(), discs, round, made).part(name, new Spot(0, 0), List.of(
                new Point("front", new Vec3(0, 0, front)), new Point("ring", new Vec3(0, 0, disc - set)),
                new Point("clutch", new Vec3(0, 0, disc - thick))), new EngineParts.Flywheel());
    }

    /** Its ring, on it, called {@code name}. Its point: its front. */
    public Part ring(final String name, final double front) {
        return ring.part(name, radius, front - boss.v() - set, round);
    }
}
