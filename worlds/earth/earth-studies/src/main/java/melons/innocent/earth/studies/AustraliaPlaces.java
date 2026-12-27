package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Australia is checked by. */
record AustraliaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Cooktown", Place.Kind.TOWN, new Spot(-15.48, 145.24)),
                new Place("Coen", Place.Kind.TOWN, new Spot(-13.95, 143.2)),
                new Place("Laura", Place.Kind.TOWN, new Spot(-15.56, 144.45)),
                new Place("Townsville", Place.Kind.TOWN, new Spot(-19.28, 146.78)),
                new Place("Charters Towers", Place.Kind.TOWN, new Spot(-20.08, 146.26)),
                new Place("Georgetown", Place.Kind.TOWN, new Spot(-18.29, 143.95)),
                new Place("Cairns", Place.Kind.TOWN, new Spot(-16.94, 145.74)),
                new Place("Emerald", Place.Kind.TOWN, new Spot(-23.53, 148.16)),
                new Place("Rockhampton", Place.Kind.TOWN, new Spot(-23.38, 150.5)),
                new Place("Biloela", Place.Kind.TOWN, new Spot(-24.4, 150.51)),
                new Place("Gladstone", Place.Kind.TOWN, new Spot(-23.86, 151.25)),
                new Place("Brisbane", Place.Kind.TOWN, new Spot(-27.47, 153.02)),
                new Place("Armidale", Place.Kind.TOWN, new Spot(-30.51, 151.66)),
                new Place("Toowoomba", Place.Kind.TOWN, new Spot(-27.56, 151.95)),
                new Place("Tamworth", Place.Kind.TOWN, new Spot(-31.09, 150.93)),
                new Place("Coffs Harbour", Place.Kind.TOWN, new Spot(-30.3, 153.1)),
                new Place("Sydney", Place.Kind.TOWN, new Spot(-33.87, 151.15)),
                new Place("Bathurst", Place.Kind.TOWN, new Spot(-33.42, 149.58)),
                new Place("Lithgow", Place.Kind.TOWN, new Spot(-33.48, 150.15)),
                new Place("Newcastle", Place.Kind.TOWN, new Spot(-32.92, 151.74)),
                new Place("Dubbo", Place.Kind.TOWN, new Spot(-32.25, 148.6)),
                new Place("Canberra", Place.Kind.TOWN, new Spot(-35.28, 149.13)),
                new Place("Cooma", Place.Kind.TOWN, new Spot(-36.24, 149.12)),
                new Place("Bright", Place.Kind.TOWN, new Spot(-36.73, 146.96)),
                new Place("Ballarat", Place.Kind.TOWN, new Spot(-37.45, 143.85)),
                new Place("Sale", Place.Kind.TOWN, new Spot(-38.1, 147.07)),
                new Place("Bega", Place.Kind.TOWN, new Spot(-36.67, 149.84)),
                new Place("Hamilton Victoria", Place.Kind.TOWN, new Spot(-37.74, 142.02)),
                new Place("Colac", Place.Kind.TOWN, new Spot(-38.34, 143.59)),
                new Place("Warrnambool", Place.Kind.TOWN, new Spot(-38.37, 142.49)),
                new Place("Queenstown Tasmania", Place.Kind.TOWN, new Spot(-42.08, 145.56)),
                new Place("Strahan", Place.Kind.TOWN, new Spot(-42.15, 145.34)),
                new Place("Hobart", Place.Kind.TOWN, new Spot(-42.87, 147.3)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Launceston", Place.Kind.TOWN, new Spot(-41.44, 147.14)),
                new Place("Swansea", Place.Kind.TOWN, new Spot(-42.12, 148.06)),
                new Place("Normanton", Place.Kind.TOWN, new Spot(-17.67, 141.08)),
                new Place("Burketown", Place.Kind.TOWN, new Spot(-17.74, 139.55)),
                new Place("Weipa", Place.Kind.TOWN, new Spot(-12.66, 141.9)),
                new Place("Kowanyama", Place.Kind.TOWN, new Spot(-15.47, 141.75)),
                new Place("Longreach", Place.Kind.TOWN, new Spot(-23.44, 144.25)),
                new Place("Winton", Place.Kind.TOWN, new Spot(-22.39, 143.04)),
                new Place("Quilpie", Place.Kind.TOWN, new Spot(-26.61, 144.27)),
                new Place("Blackall", Place.Kind.TOWN, new Spot(-24.42, 145.46)),
                new Place("Birdsville", Place.Kind.TOWN, new Spot(-25.9, 139.35)),
                new Place("Oodnadatta", Place.Kind.TOWN, new Spot(-27.55, 135.45)),
                new Place("Marree", Place.Kind.TOWN, new Spot(-29.65, 138.06)),
                new Place("Moomba", Place.Kind.TOWN, new Spot(-28.11, 140.2)),
                new Place("Bourke", Place.Kind.TOWN, new Spot(-30.09, 145.94)),
                new Place("Cobar", Place.Kind.TOWN, new Spot(-31.5, 145.83)),
                new Place("Charleville", Place.Kind.TOWN, new Spot(-26.4, 146.24)),
                new Place("Moree", Place.Kind.TOWN, new Spot(-29.46, 149.84)),
                new Place("Roma", Place.Kind.TOWN, new Spot(-26.57, 148.79)),
                new Place("Mildura", Place.Kind.TOWN, new Spot(-34.2, 142.15)),
                new Place("Griffith", Place.Kind.TOWN, new Spot(-34.29, 146.05)),
                new Place("Horsham", Place.Kind.TOWN, new Spot(-36.71, 142.2)),
                new Place("Mount Gambier", Place.Kind.TOWN, new Spot(-37.83, 140.78)),
                new Place("Ivanhoe", Place.Kind.TOWN, new Spot(-32.9, 144.3)),
                new Place("Echuca", Place.Kind.TOWN, new Spot(-36.13, 144.75)),
                new Place("Darwin", Place.Kind.TOWN, new Spot(-12.42, 130.89)),
                new Place("Katherine", Place.Kind.TOWN, new Spot(-14.47, 132.27)),
                new Place("Kununurra", Place.Kind.TOWN, new Spot(-15.77, 128.74)),
                new Place("Jabiru", Place.Kind.TOWN, new Spot(-12.67, 132.83)),
                new Place("Timber Creek", Place.Kind.TOWN, new Spot(-15.66, 130.48)),
                new Place("Mount Elizabeth", Place.Kind.TOWN, new Spot(-16.4, 126.1)),
                new Place("Kalumburu", Place.Kind.TOWN, new Spot(-14.3, 126.64)),
                new Place("Warmun", Place.Kind.TOWN, new Spot(-17.02, 128.18)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Borroloola", Place.Kind.TOWN, new Spot(-16.07, 136.3)),
                new Place("Ngukurr", Place.Kind.TOWN, new Spot(-14.73, 134.73)),
                new Place("Mount Isa", Place.Kind.TOWN, new Spot(-20.73, 139.49)),
                new Place("Cloncurry", Place.Kind.TOWN, new Spot(-20.71, 140.5)),
                new Place("Tennant Creek", Place.Kind.TOWN, new Spot(-19.65, 134.19)),
                new Place("Camooweal", Place.Kind.TOWN, new Spot(-19.92, 138.12)),
                new Place("Elliott", Place.Kind.TOWN, new Spot(-17.55, 133.54)),
                new Place("Alice Springs", Place.Kind.TOWN, new Spot(-23.7, 133.88)),
                new Place("Uluru", Place.Kind.TOWN, new Spot(-25.34, 131.03)),
                new Place("Warburton", Place.Kind.TOWN, new Spot(-26.13, 126.58)),
                new Place("Hermannsburg", Place.Kind.TOWN, new Spot(-23.94, 132.78)),
                new Place("Telfer", Place.Kind.TOWN, new Spot(-21.71, 122.2)),
                new Place("Broome", Place.Kind.TOWN, new Spot(-17.96, 122.25)),
                new Place("Kunawarritji", Place.Kind.TOWN, new Spot(-22.33, 124.75)),
                new Place("Neale Junction", Place.Kind.TOWN, new Spot(-28.3, 125.82)),
                new Place("Maralinga", Place.Kind.TOWN, new Spot(-30.15, 131.58)),
                new Place("Newman", Place.Kind.TOWN, new Spot(-23.36, 119.73)),
                new Place("Tom Price", Place.Kind.TOWN, new Spot(-22.69, 117.79)),
                new Place("Marble Bar", Place.Kind.TOWN, new Spot(-21.17, 119.74)),
                new Place("Karratha", Place.Kind.TOWN, new Spot(-20.75, 116.85)),
                new Place("Perth", Place.Kind.TOWN, new Spot(-31.95, 115.86)),
                new Place("Geraldton", Place.Kind.TOWN, new Spot(-28.78, 114.63)),
                new Place("Carnarvon", Place.Kind.TOWN, new Spot(-24.88, 113.68)),
                new Place("Onslow", Place.Kind.TOWN, new Spot(-21.65, 115.11)),
                new Place("Kalgoorlie", Place.Kind.TOWN, new Spot(-30.75, 121.47)),
                new Place("Wiluna", Place.Kind.TOWN, new Spot(-26.6, 120.22)),
                new Place("Merredin", Place.Kind.TOWN, new Spot(-31.48, 118.28)),
                new Place("Meekatharra", Place.Kind.TOWN, new Spot(-26.59, 118.5)),
                new Place("Albany", Place.Kind.TOWN, new Spot(-35, 117.86)),
                new Place("Eucla", Place.Kind.TOWN, new Spot(-31.68, 128.88)),
                new Place("Forrest", Place.Kind.TOWN, new Spot(-30.85, 128.1)),
                new Place("Cook", Place.Kind.TOWN, new Spot(-30.62, 130.41)),
                new Place("Port Lincoln", Place.Kind.TOWN, new Spot(-34.72, 135.85)));
    }

    private List<Place> fourth() {
        return List.of(
                new Place("Ceduna", Place.Kind.TOWN, new Spot(-32.12, 133.69)),
                new Place("Whyalla", Place.Kind.TOWN, new Spot(-33.03, 137.54)),
                new Place("Wudinna", Place.Kind.TOWN, new Spot(-33.05, 135.46)),
                new Place("Adelaide", Place.Kind.TOWN, new Spot(-34.93, 138.6)),
                new Place("Broken Hill", Place.Kind.TOWN, new Spot(-31.95, 141.46)),
                new Place("Leigh Creek", Place.Kind.TOWN, new Spot(-30.59, 138.4)),
                new Place("Woomera", Place.Kind.TOWN, new Spot(-31.2, 136.82)),
                new Place("Uluru, one dome of sandstone", Place.Kind.OTHER_PILLARS, new Spot(-25.345, 131.035)),
                new Place("Purnululu, striped towers of sandstone", Place.Kind.OTHER_PILLARS, new Spot(-17.45, 128.4)),
                new Place("Chillagoe", Place.Kind.LIMESTONE_TOWERS, new Spot(-17.15, 144.5)),
                new Place("Gregory, Judbarra limestone", Place.Kind.OTHER_LIMESTONE, new Spot(-16.05, 130.4)),
                new Place("Twelve Apostles, stacks of limestone", Place.Kind.OTHER_LIMESTONE, new Spot(-38.66, 143.1)),
                new Place("Windjana gorge, old reef", Place.Kind.OTHER_LIMESTONE, new Spot(-17.41, 124.95)));
    }
}
