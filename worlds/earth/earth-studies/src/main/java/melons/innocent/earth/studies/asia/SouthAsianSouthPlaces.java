package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the peninsula of India and Sri Lanka is checked by. */
record SouthAsianSouthPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Bhuj", Place.Kind.TOWN, new Spot(23.24, 69.67)),
                new Place("Rapar", Place.Kind.TOWN, new Spot(23.57, 70.64)),
                new Place("Rajkot", Place.Kind.TOWN, new Spot(22.3, 70.8)),
                new Place("Junagadh", Place.Kind.TOWN, new Spot(21.52, 70.46)),
                new Place("Bhavnagar", Place.Kind.TOWN, new Spot(21.76, 72.15)),
                new Place("Ahmedabad", Place.Kind.TOWN, new Spot(23.02, 72.57)),
                new Place("Vadodara", Place.Kind.TOWN, new Spot(22.31, 73.18)),
                new Place("Surat", Place.Kind.TOWN, new Spot(21.17, 72.83)),
                new Place("Bhopal", Place.Kind.TOWN, new Spot(23.26, 77.41)),
                new Place("Indore", Place.Kind.TOWN, new Spot(22.72, 75.86)),
                new Place("Jhansi", Place.Kind.TOWN, new Spot(25.45, 78.57)),
                new Place("Kota", Place.Kind.TOWN, new Spot(25.18, 75.83)),
                new Place("Jabalpur", Place.Kind.TOWN, new Spot(23.17, 79.95)),
                new Place("Jalgaon", Place.Kind.TOWN, new Spot(21.01, 75.56)),
                new Place("Pachmarhi", Place.Kind.TOWN, new Spot(22.47, 78.43)),
                new Place("Khandwa", Place.Kind.TOWN, new Spot(21.83, 76.35)),
                new Place("Pune", Place.Kind.TOWN, new Spot(18.52, 73.95)),
                new Place("Aurangabad", Place.Kind.TOWN, new Spot(19.88, 75.34)),
                new Place("Nagpur", Place.Kind.TOWN, new Spot(21.15, 78.95)),
                new Place("Solapur", Place.Kind.TOWN, new Spot(17.66, 75.91)),
                new Place("Akola", Place.Kind.TOWN, new Spot(20.7, 77)),
                new Place("Mahabaleshwar", Place.Kind.TOWN, new Spot(17.92, 73.66)),
                new Place("Madikeri", Place.Kind.TOWN, new Spot(12.42, 75.74)),
                new Place("Ooty", Place.Kind.TOWN, new Spot(11.41, 76.7)),
                new Place("Munnar", Place.Kind.TOWN, new Spot(10.09, 77.06)),
                new Place("Mumbai", Place.Kind.TOWN, new Spot(19.1, 72.88)),
                new Place("Panaji", Place.Kind.TOWN, new Spot(15.48, 73.85)),
                new Place("Mangaluru", Place.Kind.TOWN, new Spot(12.9, 74.86)),
                new Place("Kochi", Place.Kind.TOWN, new Spot(9.96, 76.29)),
                new Place("Thiruvananthapuram", Place.Kind.TOWN, new Spot(8.52, 76.94)),
                new Place("Bengaluru", Place.Kind.TOWN, new Spot(12.97, 77.59)),
                new Place("Mysuru", Place.Kind.TOWN, new Spot(12.3, 76.65)),
                new Place("Hubballi", Place.Kind.TOWN, new Spot(15.36, 75.12)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Chitradurga", Place.Kind.TOWN, new Spot(14.23, 76.4)),
                new Place("Hyderabad", Place.Kind.TOWN, new Spot(17.38, 78.48)),
                new Place("Warangal", Place.Kind.TOWN, new Spot(17.98, 79.6)),
                new Place("Karimnagar", Place.Kind.TOWN, new Spot(18.44, 79.13)),
                new Place("Kurnool", Place.Kind.TOWN, new Spot(15.83, 78.04)),
                new Place("Kadapa", Place.Kind.TOWN, new Spot(14.47, 78.82)),
                new Place("Tirupati", Place.Kind.TOWN, new Spot(13.63, 79.42)),
                new Place("Coimbatore", Place.Kind.TOWN, new Spot(11.02, 76.96)),
                new Place("Salem", Place.Kind.TOWN, new Spot(11.66, 78.15)),
                new Place("Dindigul", Place.Kind.TOWN, new Spot(10.36, 77.98)),
                new Place("Chennai", Place.Kind.TOWN, new Spot(13.08, 80.27)),
                new Place("Vijayawada", Place.Kind.TOWN, new Spot(16.51, 80.65)),
                new Place("Thanjavur", Place.Kind.TOWN, new Spot(10.79, 79.14)),
                new Place("Visakhapatnam", Place.Kind.TOWN, new Spot(17.7, 83.25)),
                new Place("Bhubaneswar", Place.Kind.TOWN, new Spot(20.27, 85.84)),
                new Place("Puducherry", Place.Kind.TOWN, new Spot(11.93, 79.83)),
                new Place("Koraput", Place.Kind.TOWN, new Spot(18.81, 82.71)),
                new Place("Phulbani", Place.Kind.TOWN, new Spot(20.48, 84.23)),
                new Place("Sambalpur", Place.Kind.TOWN, new Spot(21.47, 83.97)),
                new Place("Ranchi", Place.Kind.TOWN, new Spot(23.34, 85.31)),
                new Place("Rewa", Place.Kind.TOWN, new Spot(24.53, 81.3)),
                new Place("Ambikapur", Place.Kind.TOWN, new Spot(23.12, 83.2)),
                new Place("Jamshedpur", Place.Kind.TOWN, new Spot(22.8, 86.2)),
                new Place("Raipur", Place.Kind.TOWN, new Spot(21.25, 81.63)),
                new Place("Bilaspur", Place.Kind.TOWN, new Spot(22.08, 82.14)),
                new Place("Durg", Place.Kind.TOWN, new Spot(21.19, 81.28)),
                new Place("Jagdalpur", Place.Kind.TOWN, new Spot(19.08, 82.02)),
                new Place("Chandrapur", Place.Kind.TOWN, new Spot(19.96, 79.3)),
                new Place("Gondia", Place.Kind.TOWN, new Spot(21.46, 80.19)),
                new Place("Colombo", Place.Kind.TOWN, new Spot(6.93, 79.86)),
                new Place("Anuradhapura", Place.Kind.TOWN, new Spot(8.31, 80.4)),
                new Place("Jaffna", Place.Kind.TOWN, new Spot(9.66, 80.02)),
                new Place("Batticaloa", Place.Kind.TOWN, new Spot(7.72, 81.69)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Hambantota", Place.Kind.TOWN, new Spot(6.13, 81.12)),
                new Place("Kandy", Place.Kind.TOWN, new Spot(7.29, 80.63)),
                new Place("Nuwara Eliya", Place.Kind.TOWN, new Spot(6.97, 80.77)),
                new Place("Port Blair", Place.Kind.TOWN, new Spot(11.65, 92.73)),
                new Place("Belum caves", Place.Kind.OTHER_LIMESTONE, new Spot(15.1, 78.11)));
    }
}
