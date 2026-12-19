package melons.innocent.tenancies.brands;

import melons.innocent.tenancies.core.Colour;
import melons.innocent.tenancies.core.Emblem;
import melons.innocent.tenancies.core.Wording;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The brands of a commercial street of the kind every old town in China has, each an invented look-alike standing in
 * the place of a chain of its trade, and never any real brand's name or mark: milk tea, coffee, ice cream, fast food
 * and convenience stores; the snack stalls every such street has, which are no brands, each by what it sells in
 * Chinese with the English under; and five stores of outdoor clothes and gear. The real names, where anybody wants
 * them, are for a file outside the repository to say ({@link Overrides}).
 */
public record Brands() {

    private Colour rgb(final double red, final double green, final double blue) {
        return new Colour(red, green, blue);
    }

    private Colour white() {
        return rgb(1, 1, 1);
    }

    private Colour dark() {
        return rgb(0.12, 0.12, 0.13);
    }

    private Colour red() {
        return rgb(0.84, 0.08, 0.1);
    }

    /** {@code brand} with {@code emoji} for its emblem, drawn in the colour of its main line. */
    private Brand marked(final Brand brand, final String emoji) {
        return new Brand(brand.name(), brand.design().marked(new Emblem(emoji, brand.design().letters())));
    }

    private Brand lit(final String name, final String second, final Colour face, final Colour letters,
                      final Colour under) {
        return new Brand(name, new Design(Style.LIT_BOX, new Wording(name, second), face, letters, under, dark(), "",
                white(), white()));
    }

    private Brand off(final String name, final String second, final Colour letters, final Colour fascia,
                      final boolean slatted) {
        return new Brand(name, new Design(slatted ? Style.SLATTED : Style.STAND_OFF, new Wording(name, second),
                fascia, letters, letters, fascia, "", white(), white()));
    }

    /** A snack stall: what it sells in Chinese as its main line, the English under, on a bright lit box. */
    private Brand stall(final String name, final String chinese, final Colour face, final Colour letters) {
        return new Brand(name, new Design(Style.LIT_BOX, new Wording(chinese, name), face, letters, letters, dark(),
                "", white(), white()));
    }

    /** The milk tea shops. */
    public List<Brand> tea() {
        return List.of(marked(lit("MISHU", "蜜树冰城", red(), white(), white()), "\u26C4"),
                marked(off("GULIN", "古林茶", rgb(0.07, 0.3, 0.17), rgb(0.93, 0.89, 0.78), false),
                        "\uD83C\uDF75"),
                lit("CHAQIANLI", "茶千里", rgb(0.1, 0.3, 0.75), white(), white()),
                lit("AUNTIE HU", "沪上姑妈", rgb(0.95, 0.52, 0.66), white(), white()),
                off("SHULIN", "书林仙草", rgb(0.98, 0.82, 0.2), dark(), false),
                lit("YIHEFANG", "益和坊", rgb(0.14, 0.55, 0.3), white(), white()));
    }

    /** The coffee shops, and one of milk tea among them. */
    public List<Brand> coffee() {
        final Brand deer = off("Lucky Deer coffee", "瑞鹿咖啡", white(), rgb(0.72, 0.38, 0.24), true);
        return List.of(lit("KOKO", "可可都好", rgb(0.95, 0.55, 0.1), white(), white()),
                off("CHAJI", "霸王茶记", white(), rgb(0.45, 0.07, 0.08), true),
                marked(disced(deer, "LD", rgb(0.1, 0.3, 0.72), white()), "\uD83E\uDD8C"),
                off("Kotti Coffee", "酷迪咖啡", red(), rgb(0.96, 0.96, 0.94), false),
                marked(lit("Happy Cup", "幸福咖", rgb(0.55, 0.08, 0.1), white(), white()), "\u2615"));
    }

    /** The ice cream shop and the fast food shops of a single bay. */
    public List<Brand> food() {
        return List.of(marked(disced(lit("DK", "冰雪皇后", red(), white(), white()), "DK", red(), white()),
                        "\uD83C\uDF66"),
                lit("Wallis", "华来士", red(), white(), rgb(1, 0.82, 0.2)),
                off("Tastian", "塔思亭", rgb(0.9, 0.72, 0.3), rgb(0.42, 0.06, 0.08), false));
    }

    /** The two fast food restaurants of several bays and two storeys. */
    public List<Brand> restaurants() {
        final Colour gold = rgb(1, 0.78, 0.1);
        return List.of(marked(disced(lit("McDaniels", "麦当乐", red(), gold, gold), "M", red(), gold),
                        "\uD83C\uDF54"),
                marked(disced(lit("KFG", "肯德吉", red(), white(), white()), "KFG", red(), white()),
                        "\uD83D\uDC14"));
    }

    /** {@code brand} with a projecting disc of {@code letters} in {@code face} and {@code colour}. */
    private Brand disced(final Brand brand, final String letters, final Colour face, final Colour colour) {
        return new Brand(brand.name(), brand.design().disced(letters, face, colour));
    }

    /** The convenience stores. */
    public List<Brand> convenience() {
        final Brand meiyiju = lit("Meiyiju", "美宜居", rgb(0.1, 0.3, 0.75), white(), white());
        return List.of(new Brand("Meiyiju", meiyiju.design().coloured(rgb(0.1, 0.3, 0.75), white(), white(),
                        red())),
                lit("Lawsen", "罗盛", rgb(0.12, 0.35, 0.8), white(), white()),
                lit("FamilyMore", "全佳", white(), rgb(0.08, 0.55, 0.3), rgb(0.08, 0.55, 0.3)),
                lit("7-Twelve", "便利店", white(), rgb(0.95, 0.45, 0.08), rgb(0.06, 0.5, 0.28)));
    }

    /** The snack stalls. */
    public List<Brand> stalls() {
        return List.of(stall("ONE METRE SKEWER", "一米大肉串", rgb(0.98, 0.5, 0.08), white()),
                stall("CHICKEN WING RICE", "鸡翅包饭", rgb(0.99, 0.84, 0.15), rgb(0.75, 0.06, 0.06)),
                marked(stall("GIANT SQUID", "轰炸大鱿鱼", rgb(0.1, 0.35, 0.8), rgb(1, 0.86, 0.2)), "\uD83E\uDD91"),
                stall("CHANGSHA SAUSAGE", "长沙大香肠", red(), rgb(1, 0.86, 0.2)),
                stall("STINKY TOFU", "臭豆腐", rgb(0.1, 0.55, 0.25), white()));
    }

    /** The stores of outdoor clothes and gear, each with a mountain for its emblem. */
    public List<Brand> outdoor() {
        final String mountain = "\uD83C\uDFD4";
        return List.of(
                marked(off("Summit Outfitters", "峰顶户外", white(), rgb(0.16, 0.16, 0.17), false), mountain),
                marked(off("Khumbu Gear", "昆布装备", rgb(0.95, 0.5, 0.1), rgb(0.22, 0.22, 0.24), false), mountain),
                marked(off("Base Camp Equipment", "大本营装备", white(), rgb(0.08, 0.14, 0.3), false), mountain),
                marked(off("High Pass Apparel", "高山口服饰", rgb(0.7, 0.9, 0.3), rgb(0.08, 0.22, 0.12), false),
                        mountain),
                marked(off("Icefall Trekking", "冰瀑徒步", rgb(0.7, 0.88, 1), rgb(0.2, 0.25, 0.3), false),
                        mountain));
    }

    /** Every one of them. */
    public List<Brand> all() {
        return Stream.of(tea(), coffee(), food(), restaurants(), convenience(), stalls(),
                outdoor()).flatMap(List::stream).toList();
    }

    /** The one called {@code name}, whatever its case. */
    public Optional<Brand> named(final String name) {
        return all().stream().filter(one -> one.name().toLowerCase(Locale.ROOT).equals(name.strip().toLowerCase(
                Locale.ROOT))).findFirst();
    }
}
