package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Edges;
import melons.innocent.frame.spec.Mount;

import java.util.List;

/**
 * The figures one size of ladder frame is made to, placed: along from the front axle, up from the ground. What a frame
 * of any size is said by; which steel it is made of and how it is pressed is said apart ({@link PickupFrame}).
 */
interface FrameLayout {

    /** The rail's inner and outer sides, out from the frame's middle. */
    Edges across();

    /** The rail's bottom and top, over the ground. */
    Edges upright();

    /** The rail's middle piece: all of the rail that is straight and level, whatever the wheelbase. */
    MiddlePiece middle();

    /** The rail's front piece, what its body stands on and {@code carried} meeting its sides. */
    EndPiece front(List<Mount> carried);

    /** The rail's rear piece, likewise. */
    EndPiece rear(List<Mount> carried);

    /** The crossmembers between the front rails, from the front. */
    List<Crossmember> frontCrossmembers();

    /** The crossmembers between the rear rails, from the front. */
    List<Crossmember> rearCrossmembers();

    /** What carries the radiator's support, and later the front of the body. */
    BodyMount frontBodyMount();

    /** What the front suspension is carried by. */
    FrontMounts suspension();

    /** What the rear suspension is carried by, of {@code kind}; refused where it is not made for that. */
    RearMounts rearMounts(RearKind kind);

    /** What its engine and what goes with it are held by. */
    Fittings fittings();
}
