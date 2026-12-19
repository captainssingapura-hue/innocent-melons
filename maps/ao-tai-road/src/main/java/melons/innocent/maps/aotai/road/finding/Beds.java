package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.roads.Bed;
import melons.innocent.grounds.roads.BedText;
import melons.innocent.grounds.roads.Bedding;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.RidgeGroundworks;

/**
 * Finds the groundwork of a section of the ridge's road on the ridge, and prints it as it is to be written down. Told
 * the stretch, {@code east} or {@code west}, and the section's name.
 */
public final class Beds {

    private static final String SAID = "Found on the land by Beds, and kept: the bed across from left to right, east,"
            + " north and up, in metres.";

    public static void main(final String[] args) {
        System.out.print(new Beds().text(new RidgeGroundworks.Under("", Integer.parseInt(args[0]), "west".equals(
                args[1])), args[2]));
    }

    String text(final RidgeGroundworks.Under under, final String name) {
        final Base ridge = new AoTai().chart().base();
        final Bed bed = new Bedding(new RidgeGroundworks().section(under, name), ridge.natural(), ridge.called()
                .datum()).found();
        return new BedText().text(bed, SAID);
    }
}
