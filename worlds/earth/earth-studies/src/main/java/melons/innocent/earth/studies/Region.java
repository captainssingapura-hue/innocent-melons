package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * A region: whatever its study's borders and the sea close in round its seeds.
 *
 * @param name     what it is called
 * @param after    whose division it is taken from, or that it is our own
 * @param seeds    spots inside it, one in each piece of it the sea parts from the others
 * @param ground   what it is made of
 * @param climate  how warm and how wet it is
 * @param ice      what ice there was on it when there was most
 * @param typical  the landforms it has everywhere
 * @param inPlaces those it has only here and there, which want a second sign before any is taken to be there
 * @param colour   what it is shown in, as red, green and blue
 */
public record Region(String name, String after, List<Spot> seeds, String ground, Climate climate, String ice,
                     List<String> typical, List<String> inPlaces, int colour) {

    public Region {
        seeds = List.copyOf(seeds);
        typical = List.copyOf(typical);
        inPlaces = List.copyOf(inPlaces);
        if (seeds.isEmpty()) {
            throw new IllegalArgumentException("a region is found from a spot inside it: " + name);
        }
    }
}
