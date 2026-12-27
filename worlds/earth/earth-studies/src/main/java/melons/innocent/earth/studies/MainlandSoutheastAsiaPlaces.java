package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the mainland of Southeast Asia is checked by. */
record MainlandSoutheastAsiaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Aizawl", Place.Kind.TOWN, new Spot(23.73, 92.72)),
                new Place("Imphal", Place.Kind.TOWN, new Spot(24.81, 93.94)),
                new Place("Kohima", Place.Kind.TOWN, new Spot(25.67, 94.11)),
                new Place("Hakha", Place.Kind.TOWN, new Spot(22.64, 93.61)),
                new Place("Mindat", Place.Kind.TOWN, new Spot(21.37, 93.97)),
                new Place("Sittwe", Place.Kind.TOWN, new Spot(20.158, 92.892)),
                new Place("Mrauk U", Place.Kind.TOWN, new Spot(20.59, 93.19)),
                new Place("Kyaukpyu", Place.Kind.TOWN, new Spot(19.43, 93.55)),
                new Place("Putao", Place.Kind.TOWN, new Spot(27.33, 97.41)),
                new Place("Sumprabum", Place.Kind.TOWN, new Spot(26.55, 97.57)),
                new Place("Myitkyina", Place.Kind.TOWN, new Spot(25.38, 97.4)),
                new Place("Bhamo", Place.Kind.TOWN, new Spot(24.26, 97.23)),
                new Place("Kalay", Place.Kind.TOWN, new Spot(23.19, 94.06)),
                new Place("Katha", Place.Kind.TOWN, new Spot(24.18, 96.33)),
                new Place("Hkamti", Place.Kind.TOWN, new Spot(26, 95.69)),
                new Place("Mandalay", Place.Kind.TOWN, new Spot(21.97, 96.08)),
                new Place("Magway", Place.Kind.TOWN, new Spot(20.15, 94.93)),
                new Place("Shwebo", Place.Kind.TOWN, new Spot(22.57, 95.7)),
                new Place("Meiktila", Place.Kind.TOWN, new Spot(20.88, 95.86)),
                new Place("Naypyidaw", Place.Kind.TOWN, new Spot(19.75, 96.1)),
                new Place("Pyay", Place.Kind.TOWN, new Spot(18.82, 95.22)),
                new Place("Toungoo", Place.Kind.TOWN, new Spot(18.94, 96.43)),
                new Place("Yangon", Place.Kind.TOWN, new Spot(16.85, 96.17)),
                new Place("Pathein", Place.Kind.TOWN, new Spot(16.78, 94.73)),
                new Place("Bago", Place.Kind.TOWN, new Spot(17.34, 96.48)),
                new Place("Mawlamyine", Place.Kind.TOWN, new Spot(16.49, 97.63)),
                new Place("Taunggyi", Place.Kind.TOWN, new Spot(20.79, 97.04)),
                new Place("Lashio", Place.Kind.TOWN, new Spot(22.93, 97.75)),
                new Place("Kengtung", Place.Kind.TOWN, new Spot(21.29, 99.6)),
                new Place("Mogok", Place.Kind.TOWN, new Spot(22.92, 96.51)),
                new Place("Loikaw", Place.Kind.TOWN, new Spot(19.67, 97.21)),
                new Place("Mae Hong Son", Place.Kind.TOWN, new Spot(19.3, 97.97)),
                new Place("Doi Inthanon", Place.Kind.TOWN, new Spot(18.59, 98.49)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Hpapun", Place.Kind.TOWN, new Spot(18.07, 97.45)),
                new Place("Dawei", Place.Kind.TOWN, new Spot(14.08, 98.2)),
                new Place("Myeik", Place.Kind.TOWN, new Spot(12.44, 98.6)),
                new Place("Hua Hin", Place.Kind.TOWN, new Spot(12.57, 99.95)),
                new Place("Sangkhla Buri", Place.Kind.TOWN, new Spot(15.15, 98.45)),
                new Place("Chiang Mai", Place.Kind.TOWN, new Spot(18.79, 98.99)),
                new Place("Lampang", Place.Kind.TOWN, new Spot(18.29, 99.5)),
                new Place("Nan", Place.Kind.TOWN, new Spot(18.78, 100.77)),
                new Place("Chiang Rai", Place.Kind.TOWN, new Spot(19.91, 99.83)),
                new Place("Phrae", Place.Kind.TOWN, new Spot(18.14, 100.14)),
                new Place("Bangkok", Place.Kind.TOWN, new Spot(13.75, 100.5)),
                new Place("Phitsanulok", Place.Kind.TOWN, new Spot(16.82, 100.26)),
                new Place("Nakhon Sawan", Place.Kind.TOWN, new Spot(15.7, 100.13)),
                new Place("Kamphaeng Phet", Place.Kind.TOWN, new Spot(16.48, 99.52)),
                new Place("Ratchaburi", Place.Kind.TOWN, new Spot(13.54, 99.82)),
                new Place("Prachinburi", Place.Kind.TOWN, new Spot(14.05, 101.37)),
                new Place("Phetchabun", Place.Kind.TOWN, new Spot(16.42, 101.15)),
                new Place("Loei", Place.Kind.TOWN, new Spot(17.49, 101.72)),
                new Place("Lom Sak", Place.Kind.TOWN, new Spot(16.78, 101.24)),
                new Place("Khon Kaen", Place.Kind.TOWN, new Spot(16.43, 102.83)),
                new Place("Nakhon Ratchasima", Place.Kind.TOWN, new Spot(14.97, 102.1)),
                new Place("Udon Thani", Place.Kind.TOWN, new Spot(17.41, 102.79)),
                new Place("Vientiane", Place.Kind.TOWN, new Spot(17.97, 102.6)),
                new Place("Savannakhet", Place.Kind.TOWN, new Spot(16.55, 104.75)),
                new Place("Pakse", Place.Kind.TOWN, new Spot(15.12, 105.8)),
                new Place("Ubon", Place.Kind.TOWN, new Spot(15.24, 104.85)),
                new Place("Thakhek", Place.Kind.TOWN, new Spot(17.4, 104.83)),
                new Place("Chaiyaphum", Place.Kind.TOWN, new Spot(15.81, 102.03)),
                new Place("Chanthaburi", Place.Kind.TOWN, new Spot(12.61, 102.1)),
                new Place("Rayong", Place.Kind.TOWN, new Spot(12.68, 101.27)),
                new Place("Sa Kaeo", Place.Kind.TOWN, new Spot(13.82, 102.06)),
                new Place("Aural peak", Place.Kind.TOWN, new Spot(12.03, 104.17)),
                new Place("Bokor", Place.Kind.TOWN, new Spot(10.63, 104.02)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Koh Kong", Place.Kind.TOWN, new Spot(11.62, 103)),
                new Place("Phnom Penh", Place.Kind.TOWN, new Spot(11.56, 104.92)),
                new Place("Siem Reap", Place.Kind.TOWN, new Spot(13.36, 103.86)),
                new Place("Battambang", Place.Kind.TOWN, new Spot(13.1, 103.2)),
                new Place("Stung Treng", Place.Kind.TOWN, new Spot(13.52, 105.97)),
                new Place("Kratie", Place.Kind.TOWN, new Spot(12.49, 106.02)),
                new Place("Can Tho", Place.Kind.TOWN, new Spot(10.03, 105.78)),
                new Place("Ca Mau", Place.Kind.TOWN, new Spot(9.18, 105.15)),
                new Place("Rach Gia", Place.Kind.TOWN, new Spot(10.008, 105.092)),
                new Place("Bien Hoa", Place.Kind.TOWN, new Spot(10.95, 106.83)),
                new Place("Tay Ninh", Place.Kind.TOWN, new Spot(11.31, 106.1)),
                new Place("Phan Thiet", Place.Kind.TOWN, new Spot(10.94, 108.1)),
                new Place("Pleiku", Place.Kind.TOWN, new Spot(13.98, 108)),
                new Place("Buon Ma Thuot", Place.Kind.TOWN, new Spot(12.67, 108.04)),
                new Place("Da Lat", Place.Kind.TOWN, new Spot(11.94, 108.44)),
                new Place("Kon Tum", Place.Kind.TOWN, new Spot(14.35, 108)),
                new Place("Sen Monorom", Place.Kind.TOWN, new Spot(12.46, 107.19)),
                new Place("Hue", Place.Kind.TOWN, new Spot(16.46, 107.59)),
                new Place("Quy Nhon", Place.Kind.TOWN, new Spot(13.77, 109.22)),
                new Place("Vinh", Place.Kind.TOWN, new Spot(18.68, 105.68)),
                new Place("Dong Hoi", Place.Kind.TOWN, new Spot(17.47, 106.6)),
                new Place("Quang Ngai", Place.Kind.TOWN, new Spot(15.12, 108.8)),
                new Place("Phan Rang", Place.Kind.TOWN, new Spot(11.57, 108.99)),
                new Place("Paksong", Place.Kind.TOWN, new Spot(15.18, 106.23)),
                new Place("Sepon", Place.Kind.TOWN, new Spot(16.7, 106.21)),
                new Place("Attapeu", Place.Kind.TOWN, new Spot(14.81, 106.83)),
                new Place("A Luoi", Place.Kind.TOWN, new Spot(16.27, 107.23)),
                new Place("Luang Prabang", Place.Kind.TOWN, new Spot(19.89, 102.13)),
                new Place("Phonsavan", Place.Kind.TOWN, new Spot(19.45, 103.2)),
                new Place("Luang Namtha", Place.Kind.TOWN, new Spot(21, 101.4)),
                new Place("Sam Neua", Place.Kind.TOWN, new Spot(20.42, 104.05)),
                new Place("Sa Pa", Place.Kind.TOWN, new Spot(22.34, 103.84)),
                new Place("Son La", Place.Kind.TOWN, new Spot(21.33, 103.9)));
    }

    private List<Place> fourth() {
        return List.of(
                new Place("Dien Bien Phu", Place.Kind.TOWN, new Spot(21.39, 103.02)),
                new Place("Yen Bai", Place.Kind.TOWN, new Spot(21.7, 104.87)),
                new Place("Hanoi", Place.Kind.TOWN, new Spot(21.02, 105.84)),
                new Place("Nam Dinh", Place.Kind.TOWN, new Spot(20.42, 106.17)),
                new Place("Ninh Binh", Place.Kind.TOWN, new Spot(20.25, 105.97)),
                new Place("Surat Thani", Place.Kind.TOWN, new Spot(9.14, 99.33)),
                new Place("Hat Yai", Place.Kind.TOWN, new Spot(7.01, 100.47)),
                new Place("Phuket", Place.Kind.TOWN, new Spot(7.89, 98.39)),
                new Place("Nakhon Si Thammarat", Place.Kind.TOWN, new Spot(8.43, 99.96)),
                new Place("Cameron Highlands", Place.Kind.TOWN, new Spot(4.47, 101.38)),
                new Place("Gua Musang", Place.Kind.TOWN, new Spot(4.88, 101.97)),
                new Place("Tahan peak", Place.Kind.TOWN, new Spot(4.63, 102.23)),
                new Place("Klang", Place.Kind.TOWN, new Spot(3.04, 101.45)),
                new Place("Alor Setar", Place.Kind.TOWN, new Spot(6.12, 100.37)),
                new Place("Malacca", Place.Kind.TOWN, new Spot(2.2, 102.25)),
                new Place("Teluk Intan", Place.Kind.TOWN, new Spot(4.03, 101.02)),
                new Place("Kuala Lumpur", Place.Kind.TOWN, new Spot(3.14, 101.69)),
                new Place("Kuantan", Place.Kind.TOWN, new Spot(3.81, 103.32)),
                new Place("Kota Bharu", Place.Kind.TOWN, new Spot(6.12, 102.24)),
                new Place("Kluang", Place.Kind.TOWN, new Spot(2.03, 103.32)),
                new Place("Singapore", Place.Kind.TOWN, new Spot(1.35, 103.82)),
                new Place("Kuala Terengganu", Place.Kind.TOWN, new Spot(5.325, 103.142)),
                new Place("Phang Nga bay", Place.Kind.LIMESTONE_TOWERS, new Spot(8.35, 98.5)),
                new Place("Trang An, Ninh Binh", Place.Kind.LIMESTONE_TOWERS, new Spot(20.25, 105.9)),
                new Place("Vang Vieng", Place.Kind.LIMESTONE_TOWERS, new Spot(18.92, 102.43)),
                new Place("Phong Nha", Place.Kind.OTHER_LIMESTONE, new Spot(17.55, 106.25)),
                new Place("Hpa-an", Place.Kind.LIMESTONE_TOWERS, new Spot(16.85, 97.65)),
                new Place("Kinta valley, Ipoh", Place.Kind.LIMESTONE_TOWERS, new Spot(4.57, 101.12)),
                new Place("Phu Phra Bat, sandstone", Place.Kind.OTHER_PILLARS, new Spot(17.73, 102.36)));
    }
}
