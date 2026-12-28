package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Mount;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * What a front suspension is carried by, each side: a tower a coil round its damper pushes up against; and where it is
 * on wishbones, what those are hinged in; or what a live axle is held by.
 *
 * @param tower the coil's tower
 * @param upper the upper wishbone's two brackets, the front one first; none where there is none
 * @param lower the lower wishbone's, likewise
 * @param live  what a live axle is held by; nothing where there is none
 */
public record FrontMounts(SpringTower tower, List<ArmBracket> upper, List<ArmBracket> lower,
                          Optional<LiveMounts> live) {

    public FrontMounts {
        upper = List.copyOf(upper);
        lower = List.copyOf(lower);
    }

    /**
     * The light pickup's, the bottom of its rails' straight middle {@code ground} over the ground: two wishbones and
     * a coil round its damper. Where they are along and how high is read off the drawing of the frame from the side,
     * to about a centimetre, and how far out the tower is off the one from above. How far out the wishbones' bolts are
     * is chosen: the upper's as the drawing from above has its cheeks, the lower's under the rail, where neither shows
     * it; the upper's rear one lower, so the nose dips less under braking. The coil has to lean some eighteen degrees
     * out, from the tower's top down, to clear the rail.
     */
    public FrontMounts(final double ground) {
        this(new SpringTower(0.9, 50.8, ground + 47.5, 21, 4.5, 42, 60.7, 12, 7, 5.2),
                List.of(new ArmBracket("front upper arm bracket", new FrameParts.UpperArmBracket(), 15.3, 50,
                        ground + 40.5, 5, 44.5, 4, 5.5, 1.5),
                new ArmBracket("rear upper arm bracket", new FrameParts.UpperArmBracket(), -13.5, 50, ground + 38.5, 5,
                        44.5, 4, 5.5, 1.5)),
                List.of(new ArmBracket("front lower arm bracket", new FrameParts.LowerArmBracket(), 25.3, 42.5,
                        ground + 0.3, 11.5, 38.6, 2.8, 8, 1.7),
                new ArmBracket("rear lower arm bracket", new FrameParts.LowerArmBracket(), -15.4, 44, ground + 0.3, 9,
                        40.6, 2.8, 8, 1.7)), Optional.empty());
    }

    /** Whether it is on wishbones. */
    public boolean wishbones() {
        return !upper.isEmpty();
    }

    /** All of the wishbones' brackets. */
    public List<ArmBracket> brackets() {
        return Stream.concat(upper().stream(), lower().stream()).toList();
    }

    /** Where each meets the rail. */
    public List<Mount> mounts() {
        return Stream.of(Stream.of(new Mount(SpringTower.NAME, tower().along(), true)),
                brackets().stream().map(b -> new Mount(b.name(), b.along(), true)),
                live.stream().flatMap(l -> l.mounts().stream())).flatMap(s -> s).toList();
    }
}
