package melons.innocent.frame.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.List;
import java.util.stream.Stream;

/**
 * What the light pickup's front suspension is carried by, each side: two wishbones and a coil round its damper. Where
 * they are along and how high is read off the drawing of the frame from the side, to about a centimetre, and how far
 * out the tower is off the one from above. How far out the wishbones' bolts are is chosen: the upper's as the drawing
 * from above has its cheeks, the lower's under the rail, where neither shows it. The coil has to lean some eighteen
 * degrees out, from the tower's top down, to clear the rail.
 *
 * @param ground how high the bottom of the rails' straight middle stands over the ground
 */
public record FrontMounts(double ground) {

    public SpringTower tower() {
        return new SpringTower(0.9, 50.8, ground + 47.5, 21, 4.5, 42, 60.7, 12, 7, 5.2);
    }

    /** The upper wishbone's two, the front one first: the rear one lower, so the nose dips less under braking. */
    public List<ArmBracket> upper() {
        return List.of(new ArmBracket("front upper arm bracket", new FrameParts.UpperArmBracket(), 15.3, 50,
                        ground + 40.5, 5, 44.5, 4, 5.5, 1.5),
                new ArmBracket("rear upper arm bracket", new FrameParts.UpperArmBracket(), -13.5, 50, ground + 38.5, 5,
                        44.5, 4, 5.5, 1.5));
    }

    /** The lower wishbone's two, the front one first. */
    public List<ArmBracket> lower() {
        return List.of(new ArmBracket("front lower arm bracket", new FrameParts.LowerArmBracket(), 25.3, 42.5,
                        ground + 0.3, 11.5, 38.6, 2.8, 8, 1.7),
                new ArmBracket("rear lower arm bracket", new FrameParts.LowerArmBracket(), -15.4, 44, ground + 0.3, 9,
                        40.6, 2.8, 8, 1.7));
    }

    /** All four brackets. */
    public List<ArmBracket> brackets() {
        return Stream.concat(upper().stream(), lower().stream()).toList();
    }

    /** Where each meets the rail. */
    public List<Mount> mounts() {
        return Stream.concat(Stream.of(new Mount(SpringTower.NAME, tower().along(), true)),
                brackets().stream().map(b -> new Mount(b.name(), b.along(), true))).toList();
    }
}
