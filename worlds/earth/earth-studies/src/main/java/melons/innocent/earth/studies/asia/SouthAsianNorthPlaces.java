package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the north of South Asia is checked by. */
record SouthAsianNorthPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Chitral", Place.Kind.TOWN, new Spot(35.85, 71.79)),
                new Place("Kalam", Place.Kind.TOWN, new Spot(35.49, 72.58)),
                new Place("Dir", Place.Kind.TOWN, new Spot(35.21, 71.88)),
                new Place("Gilgit", Place.Kind.TOWN, new Spot(35.92, 74.31)),
                new Place("Skardu", Place.Kind.TOWN, new Spot(35.3, 75.63)),
                new Place("Leh", Place.Kind.TOWN, new Spot(34.16, 77.58)),
                new Place("Hunza", Place.Kind.TOWN, new Spot(36.32, 74.65)),
                new Place("Srinagar", Place.Kind.TOWN, new Spot(34.08, 74.8)),
                new Place("Dharamshala", Place.Kind.TOWN, new Spot(32.22, 76.32)),
                new Place("Muzaffarabad", Place.Kind.TOWN, new Spot(34.37, 73.47)),
                new Place("Kullu", Place.Kind.TOWN, new Spot(31.96, 77.11)),
                new Place("Kathmandu", Place.Kind.TOWN, new Spot(27.71, 85.32)),
                new Place("Pokhara", Place.Kind.TOWN, new Spot(28.21, 83.99)),
                new Place("Dehradun", Place.Kind.TOWN, new Spot(30.32, 78.03)),
                new Place("Shimla", Place.Kind.TOWN, new Spot(31.1, 77.17)),
                new Place("Almora", Place.Kind.TOWN, new Spot(29.6, 79.66)),
                new Place("Thimphu", Place.Kind.TOWN, new Spot(27.47, 89.64)),
                new Place("Gangtok", Place.Kind.TOWN, new Spot(27.33, 88.61)),
                new Place("Mongar", Place.Kind.TOWN, new Spot(27.27, 91.24)),
                new Place("Rawalpindi", Place.Kind.TOWN, new Spot(33.55, 73.03)),
                new Place("Chakwal", Place.Kind.TOWN, new Spot(32.93, 72.86)),
                new Place("Peshawar", Place.Kind.TOWN, new Spot(34.01, 71.58)),
                new Place("Kohat", Place.Kind.TOWN, new Spot(33.58, 71.44)),
                new Place("Bannu", Place.Kind.TOWN, new Spot(32.99, 70.6)),
                new Place("Loralai", Place.Kind.TOWN, new Spot(30.37, 68.6)),
                new Place("Khuzdar", Place.Kind.TOWN, new Spot(27.81, 66.61)),
                new Place("Zhob", Place.Kind.TOWN, new Spot(31.34, 69.45)),
                new Place("Quetta", Place.Kind.TOWN, new Spot(30.18, 67)),
                new Place("Dalbandin", Place.Kind.TOWN, new Spot(28.89, 64.41)),
                new Place("Panjgur", Place.Kind.TOWN, new Spot(27.2, 64.1)),
                new Place("Turbat", Place.Kind.TOWN, new Spot(26, 63.04)),
                new Place("Gwadar", Place.Kind.TOWN, new Spot(25.14, 62.33)),
                new Place("Lahore", Place.Kind.TOWN, new Spot(31.55, 74.34)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Multan", Place.Kind.TOWN, new Spot(30.2, 71.48)),
                new Place("Amritsar", Place.Kind.TOWN, new Spot(31.63, 74.87)),
                new Place("Faisalabad", Place.Kind.TOWN, new Spot(31.42, 73.08)),
                new Place("Ludhiana", Place.Kind.TOWN, new Spot(30.9, 75.86)),
                new Place("Sialkot", Place.Kind.TOWN, new Spot(32.49, 74.53)),
                new Place("Hyderabad of Sindh", Place.Kind.TOWN, new Spot(25.4, 68.36)),
                new Place("Larkana", Place.Kind.TOWN, new Spot(27.56, 68.21)),
                new Place("Sukkur", Place.Kind.TOWN, new Spot(27.7, 68.86)),
                new Place("Thatta", Place.Kind.TOWN, new Spot(24.75, 67.92)),
                new Place("Jaisalmer", Place.Kind.TOWN, new Spot(26.91, 70.91)),
                new Place("Bikaner", Place.Kind.TOWN, new Spot(28.02, 73.31)),
                new Place("Jodhpur", Place.Kind.TOWN, new Spot(26.24, 73.02)),
                new Place("Umerkot", Place.Kind.TOWN, new Spot(25.36, 69.74)),
                new Place("Udaipur", Place.Kind.TOWN, new Spot(24.58, 73.71)),
                new Place("Ajmer", Place.Kind.TOWN, new Spot(26.45, 74.64)),
                new Place("Alwar", Place.Kind.TOWN, new Spot(27.55, 76.6)),
                new Place("Delhi", Place.Kind.TOWN, new Spot(28.65, 77.22)),
                new Place("Lucknow", Place.Kind.TOWN, new Spot(26.85, 80.95)),
                new Place("Patna", Place.Kind.TOWN, new Spot(25.61, 85.14)),
                new Place("Varanasi", Place.Kind.TOWN, new Spot(25.32, 82.99)),
                new Place("Kanpur", Place.Kind.TOWN, new Spot(26.45, 80.33)),
                new Place("Janakpur", Place.Kind.TOWN, new Spot(26.73, 85.93)),
                new Place("Dhaka", Place.Kind.TOWN, new Spot(23.81, 90.41)),
                new Place("Kolkata", Place.Kind.TOWN, new Spot(22.57, 88.36)),
                new Place("Khulna", Place.Kind.TOWN, new Spot(22.81, 89.56)),
                new Place("Rangpur", Place.Kind.TOWN, new Spot(25.75, 89.25)),
                new Place("Sylhet", Place.Kind.TOWN, new Spot(24.9, 91.87)),
                new Place("Siliguri", Place.Kind.TOWN, new Spot(26.71, 88.43)),
                new Place("Guwahati", Place.Kind.TOWN, new Spot(26.14, 91.74)),
                new Place("Dibrugarh", Place.Kind.TOWN, new Spot(27.48, 94.91)),
                new Place("Tezpur", Place.Kind.TOWN, new Spot(26.65, 92.79)),
                new Place("Shillong", Place.Kind.TOWN, new Spot(25.58, 91.89)),
                new Place("Tura", Place.Kind.TOWN, new Spot(25.51, 90.2)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Diphu", Place.Kind.TOWN, new Spot(25.84, 93.43)),
                new Place("Mawsmai caves", Place.Kind.OTHER_LIMESTONE, new Spot(25.24, 91.73)));
    }
}
