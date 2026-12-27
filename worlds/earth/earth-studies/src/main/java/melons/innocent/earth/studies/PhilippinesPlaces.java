package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the Philippines is checked by. */
record PhilippinesPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Basco", Place.Kind.TOWN, new Spot(20.45, 121.97)),
                new Place("Baguio", Place.Kind.TOWN, new Spot(16.41, 120.59)),
                new Place("Bontoc", Place.Kind.TOWN, new Spot(17.09, 120.98)),
                new Place("Banaue", Place.Kind.TOWN, new Spot(16.91, 121.06)),
                new Place("Kabugao", Place.Kind.TOWN, new Spot(18.02, 121.18)),
                new Place("Laoag", Place.Kind.TOWN, new Spot(18.2, 120.59)),
                new Place("Vigan", Place.Kind.TOWN, new Spot(17.57, 120.39)),
                new Place("San Fernando La Union", Place.Kind.TOWN, new Spot(16.62, 120.32)),
                new Place("Tuguegarao", Place.Kind.TOWN, new Spot(17.61, 121.73)),
                new Place("Ilagan", Place.Kind.TOWN, new Spot(17.15, 121.89)),
                new Place("Santiago", Place.Kind.TOWN, new Spot(16.69, 121.55)),
                new Place("Aparri", Place.Kind.TOWN, new Spot(18.36, 121.64)),
                new Place("Baler", Place.Kind.TOWN, new Spot(15.76, 121.56)),
                new Place("Infanta", Place.Kind.TOWN, new Spot(14.74, 121.65)),
                new Place("Palanan", Place.Kind.TOWN, new Spot(17.06, 122.43)),
                new Place("Cabanatuan", Place.Kind.TOWN, new Spot(15.49, 120.97)),
                new Place("Tarlac", Place.Kind.TOWN, new Spot(15.48, 120.6)),
                new Place("Manila", Place.Kind.TOWN, new Spot(14.6, 121)),
                new Place("Dagupan", Place.Kind.TOWN, new Spot(16.04, 120.34)),
                new Place("Iba", Place.Kind.TOWN, new Spot(15.33, 119.98)),
                new Place("Pinatubo", Place.Kind.TOWN, new Spot(15.14, 120.35)),
                new Place("Olongapo", Place.Kind.TOWN, new Spot(14.83, 120.28)),
                new Place("Tagaytay", Place.Kind.TOWN, new Spot(14.11, 120.96)),
                new Place("Lucena", Place.Kind.TOWN, new Spot(13.94, 121.61)),
                new Place("Batangas", Place.Kind.TOWN, new Spot(13.76, 121.06)),
                new Place("San Pablo", Place.Kind.TOWN, new Spot(14.07, 121.32)),
                new Place("Naga", Place.Kind.TOWN, new Spot(13.62, 123.19)),
                new Place("Legazpi", Place.Kind.TOWN, new Spot(13.14, 123.73)),
                new Place("Daet", Place.Kind.TOWN, new Spot(14.11, 122.95)),
                new Place("Masbate", Place.Kind.TOWN, new Spot(12.37, 123.62)),
                new Place("Virac", Place.Kind.TOWN, new Spot(13.58, 124.23)),
                new Place("Calapan", Place.Kind.TOWN, new Spot(13.41, 121.18)),
                new Place("San Jose Mindoro", Place.Kind.TOWN, new Spot(12.35, 121.07)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Romblon", Place.Kind.TOWN, new Spot(12.58, 122.27)),
                new Place("Puerto Princesa", Place.Kind.TOWN, new Spot(9.75, 118.74)),
                new Place("Coron", Place.Kind.TOWN, new Spot(12.008, 120.208)),
                new Place("El Nido", Place.Kind.TOWN, new Spot(11.2, 119.42)),
                new Place("Iloilo", Place.Kind.TOWN, new Spot(10.7, 122.56)),
                new Place("Bacolod", Place.Kind.TOWN, new Spot(10.67, 122.95)),
                new Place("Kalibo", Place.Kind.TOWN, new Spot(11.7, 122.37)),
                new Place("Dumaguete", Place.Kind.TOWN, new Spot(9.31, 123.3)),
                new Place("Cebu", Place.Kind.TOWN, new Spot(10.32, 123.9)),
                new Place("Carmen Bohol", Place.Kind.TOWN, new Spot(9.82, 124.2)),
                new Place("Tacloban", Place.Kind.TOWN, new Spot(11.24, 125)),
                new Place("Borongan", Place.Kind.TOWN, new Spot(11.61, 125.43)),
                new Place("Ormoc", Place.Kind.TOWN, new Spot(11.01, 124.61)),
                new Place("Catbalogan", Place.Kind.TOWN, new Spot(11.775, 124.892)),
                new Place("Tandag", Place.Kind.TOWN, new Spot(9.075, 126.192)),
                new Place("Mati", Place.Kind.TOWN, new Spot(6.958, 126.225)),
                new Place("Bislig", Place.Kind.TOWN, new Spot(8.21, 126.32)),
                new Place("Butuan", Place.Kind.TOWN, new Spot(8.95, 125.54)),
                new Place("Tagum", Place.Kind.TOWN, new Spot(7.45, 125.81)),
                new Place("Davao", Place.Kind.TOWN, new Spot(7.07, 125.6)),
                new Place("San Francisco Agusan", Place.Kind.TOWN, new Spot(8.51, 125.97)),
                new Place("Malaybalay", Place.Kind.TOWN, new Spot(8.15, 125.13)),
                new Place("Marawi", Place.Kind.TOWN, new Spot(8, 124.29)),
                new Place("Apo peak", Place.Kind.TOWN, new Spot(7, 125.27)),
                new Place("Cagayan de Oro", Place.Kind.TOWN, new Spot(8.48, 124.65)),
                new Place("Cotabato", Place.Kind.TOWN, new Spot(7.22, 124.25)),
                new Place("Koronadal", Place.Kind.TOWN, new Spot(6.5, 124.85)),
                new Place("Midsayap", Place.Kind.TOWN, new Spot(7.19, 124.53)),
                new Place("General Santos", Place.Kind.TOWN, new Spot(6.108, 125.158)),
                new Place("Lake Sebu", Place.Kind.TOWN, new Spot(6.22, 124.7)),
                new Place("Upi", Place.Kind.TOWN, new Spot(7.01, 124.16)),
                new Place("Zamboanga", Place.Kind.TOWN, new Spot(6.92, 122.08)),
                new Place("Dipolog", Place.Kind.TOWN, new Spot(8.59, 123.34)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Pagadian", Place.Kind.TOWN, new Spot(7.83, 123.44)),
                new Place("Jolo", Place.Kind.TOWN, new Spot(6.05, 121)),
                new Place("El Nido, Bacuit bay", Place.Kind.LIMESTONE_TOWERS, new Spot(11.15, 119.38)),
                new Place("Coron island", Place.Kind.LIMESTONE_TOWERS, new Spot(11.92, 120.22)),
                new Place("Chocolate Hills, cone karst", Place.Kind.OTHER_LIMESTONE, new Spot(9.8, 124.17)));
    }
}
