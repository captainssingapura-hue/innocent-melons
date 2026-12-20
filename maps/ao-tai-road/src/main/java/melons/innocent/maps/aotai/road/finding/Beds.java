package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Proposed;
import melons.innocent.grounds.works.under.ProposedBridge;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.RidgeGroundworks;

import java.util.List;
import java.util.Optional;

/**
 * Finds a groundwork for a part of the ridge's road on the ridge, and prints it as it is to be written down. Told from
 * where to where along a section, in metres, the section's name, and {@code bridge} if it is to be one.
 */
public final class Beds {

    private static final String SAID = "Found on the land by Beds, and kept. Its surface is had from the road.";

    public static void main(final String[] args) {
        final Base ridge = new AoTai().chart().base();
        final Part part = new Part(args[2], Double.parseDouble(args[0]), Double.parseDouble(args[1]));
        System.out.print(new SupportingText().text(args.length > 3 && args[3].equals("bridge") ? new Beds().bridged(
                ridge, part) : new Beds().found(ridge, part), SAID));
    }

    Earthwork found(final Base ridge, final Part part) {
        final String name = part.name() + ": earthwork";
        return new Proposed(name, List.of(part), undersides(ridge, part), ridge.natural(), ridge.called().datum())
                .found();
    }

    Bridge bridged(final Base ridge, final Part part) {
        return new ProposedBridge(part.name() + ": bridge", List.of(part), undersides(ridge, part), ridge.natural(),
                ridge.called().datum()).found();
    }

    /** The underside of that part, whatever it is to lie on: nothing is said of that yet. */
    private List<Strip> undersides(final Base ridge, final Part part) {
        final Sides.Side any = new Sides.Side(1, 1);
        final Sides sides = new Sides(List.of(new Sides.At(0, any, any)));
        return new RidgeGroundworks().laid(new Earthwork("any", List.of(part), Optional.empty(), sides, sides, 1), ridge
                .called().datum()).undersides();
    }
}
