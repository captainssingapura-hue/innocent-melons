package melons.innocent.extended.driveline;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * How big an automatic gearbox is, in centimetres; along it, from where it is bolted to the engine.
 *
 * @param bell      how far round its bell is there, inside the ring it is bolted by
 * @param casing    its casting from the bell to its back: so far along, so far round
 * @param bulkhead  where the wall behind its converter is
 * @param ribs      how far round the first of its ribs is
 * @param length    how long its case is, where the transfer case begins
 * @param out       where its output shaft ends
 * @param back      how far round what it is bolted to the transfer case by is
 * @param shaft     how far round its output shaft is
 * @param pan       its oil pan
 * @param pad       how far under its line the pad it rests on begins
 * @param converter the torque converter in its bell
 */
public record GearboxSize(double bell, List<Spot> casing, double bulkhead, double ribs, double length, double out,
                          double back, double shaft, Pan pan, double pad, Converter converter) {

    /**
     * An oil pan.
     *
     * @param from  where it begins
     * @param to    where it ends
     * @param wide  how wide it is
     * @param rim   how far under the gearbox's line its rim is
     * @param floor how far under that its floor is
     */
    public record Pan(double from, double to, double wide, double rim, double floor) {
    }

    /**
     * A torque converter: a shell round what turns in it, which is not drawn.
     *
     * @param round how far round it is
     * @param ahead where the widest of it begins
     * @param behind where that ends
     * @param to    where its shell ends
     * @param hub   where its hub does
     * @param wall  how thick its shell is, enough for it to weigh as much as with all that is in it
     */
    public record Converter(double round, double ahead, double behind, double to, double hub, double wall) {
    }

    public GearboxSize {
        casing = List.copyOf(casing);
    }

    /** A light pickup's: as long as its ten-speed is listed, 36 inches with its shaft; the rest chosen. */
    public GearboxSize() {
        this(18.5, List.of(new Spot(0, 18.5), new Spot(5, 18.5 - 0.6), new Spot(13, 15.6), new Spot(20, 13.2),
                        new Spot(48, 12.4), new Spot(70, 11), new Spot(74, 9.2), new Spot(86, 8.6)), 19.5, 13.1, 86,
                91.4, 10.5, 2.2, new Pan(24, 69, 27, 9.5, 18), 8.2, new Converter(13, 4.4, 10, 12, 18, 1.3));
    }
}
