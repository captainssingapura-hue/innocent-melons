package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Mount;

import java.util.List;
import java.util.stream.Stream;

/**
 * What an independent rear axle is carried by, each side: its subframe's two mounts under the rail; the shelf its spring
 * pushes up against and the bracket its damper is hinged in, both out from the rail. The rails and the crossmembers
 * are the same whichever rear axle there is; only these are its own. All chosen: the subframe under the straight of
 * the rail over the axle, the bracket's top under the bed's floor.
 *
 * @param axle   where the rear axle is along the frame, ahead of the front one: less than nought
 * @param ground how high the bottom of the rails' straight middle stands over the ground
 */
public record IndependentMounts(double axle, double ground) implements RearMounts {

    /** What the front one of a side's subframe mounts is called, and the back one. */
    public static final String FRONT = "front subframe mount";
    public static final String BACK = "back subframe mount";
    public static final String DAMPER = "rear damper bracket";

    /** The subframe's two mounts, the front one first. */
    public List<SubframeMount> subframe() {
        return List.of(new SubframeMount(FRONT, axle + 35, 45.5, ground + 17.1, 8, 3.3, 0.9),
                new SubframeMount(BACK, axle - 31, 45, ground + 20, 8, 3.3, 0.9));
    }

    public SpringShelf shelf() {
        return new SpringShelf(axle - 15, 57.2, ground + 29.6, 18, 2, 65.5, 4, 5);
    }

    public ArmBracket damper() {
        return new ArmBracket(DAMPER, new FrameParts.DamperBracket(), axle - 16.3, 67.7, ground + 36.6, 5, 44.5, 2.8, 5,
                1.5);
    }

    @Override
    public List<Mount> mounts() {
        return Stream.concat(subframe().stream().map(m -> new Mount(m.name(), m.along(), true)),
                Stream.of(new Mount(SpringShelf.NAME, shelf().along(), true),
                        new Mount(DAMPER, damper().along(), true))).toList();
    }
}
