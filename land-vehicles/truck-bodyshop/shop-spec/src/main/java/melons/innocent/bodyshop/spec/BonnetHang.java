package melons.innocent.bodyshop.spec;

/**
 * What a bonnet tips on and what it rests on, the right ones, in centimetres in the truck's frame; all chosen.
 *
 * @param out     how far out its hinges are
 * @param pin     where the right one's pin is, on the truck's middle
 * @param foot    where that one's bracket is bolted on, there too
 * @param round   how far round the pin is
 * @param ears    how far apart the bracket's ears are, from middle to middle
 * @param inside  how far up the nose an arm is bolted, from its lower edge
 * @param rest    where the right rest is bolted on, on the cab's cowl beam
 * @param reach   how far ahead of that its rubber's middle is
 * @param rubber  how far round that is
 * @param high    and how high
 */
public record BonnetHang(double out, Place pin, Place foot, double round, double ears, double inside, Place rest,
                         double reach, double rubber, double high) {

    /** The day cab's. */
    BonnetHang() {
        this(55, new Place(0, 93.5, 123.5), new Place(0, 88.15, 118.5), 0.8, 5, 6.2, new Place(40, 195.2, -37.6),
                14, 2.2, 3);
    }
}
