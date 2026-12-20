package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.earth.Earthwork;
import melons.innocent.grounds.works.earth.EarthworkText;
import melons.innocent.grounds.works.earth.Proposed;
import melons.innocent.grounds.works.earth.Sides;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.RidgeGroundworks;

import java.util.List;
import java.util.Optional;

/**
 * Finds an earthwork for a part of the ridge's road on the ridge, and prints it as it is to be written down. Told from
 * where to where along a section, in metres, and the section's name.
 */
public final class Beds {

    private static final String SAID = "Found on the land by Beds, and kept. Its surface is had from the road.";

    public static void main(final String[] args) {
        System.out.print(new EarthworkText().text(new Beds().found(new AoTai().chart().base(), new Earthwork.Part(
                args[2], Double.parseDouble(args[0]), Double.parseDouble(args[1]))), SAID));
    }

    Earthwork found(final Base ridge, final Earthwork.Part part) {
        final double datum = ridge.called().datum();
        // how its sides go is what is looked for: nothing is said of that yet
        final Sides.Side any = new Sides.Side(1, 1);
        final Sides sides = new Sides(List.of(new Sides.At(0, any, any)));
        final String name = part.name() + ": earthwork";
        return new Proposed(name, List.of(part), new RidgeGroundworks().laid(new Earthwork(name, List.of(part), Optional
                .empty(), sides, sides, 1), datum).undersides(), ridge.natural(), datum).found();
    }
}
