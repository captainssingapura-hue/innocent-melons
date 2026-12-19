package melons.innocent.tenancies.brands;

import melons.innocent.tenancies.core.Colour;
import melons.innocent.tenancies.core.Projecting;
import melons.innocent.tenancies.core.Sign;
import melons.innocent.tenancies.core.Signage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverridesTest {

    private final Brands brands = new Brands();
    private final Brand deer = brands.named("lucky deer COFFEE").orElseThrow();
    private final Brand mishu = brands.named("MISHU").orElseThrow();

    @Test
    void aFileOfItsOwnChangesExactlyTheSignsItNamesAndABadLineIsSaidWhileTheRestApply(@TempDir final Path folder)
            throws IOException {
        final Path file = folder.resolve("street.signs");
        Files.write(file, List.of("# a comment, then a blank line", "",
                "brand | Lucky Deer coffee | main = Any Name | second = 任何名字 | back = #a8603f | disc = AN",
                "address | bay 2 | style = lit box | face = #1d4f9a | emblem = none",
                "brand | MISHU | colour = #ffffff",
                "nonsense",
                "address | bay 3 | face = blue | second = 第三"), StandardCharsets.UTF_8);
        final Overrides overrides = new SignsFile(file).overrides();
        assertEquals(3, overrides.problems().size(), String.join("\n", overrides.problems()));
        assertTrue(overrides.problems().get(0).startsWith("line 5: there is no field 'colour'"));
        assertTrue(overrides.problems().get(1).startsWith("line 6:"));
        assertTrue(overrides.problems().get(2).startsWith("line 7: 'blue' is no colour"));
        final Signage named = overrides.signage("bay 1", deer);
        final Sign.StandOff off = assertInstanceOf(Sign.StandOff.class, named.sign());
        assertEquals("Any Name", off.wording().main());
        assertEquals("任何名字", off.wording().second());
        assertEquals(new Colour(0xa8 / 255.0, 0x60 / 255.0, 0x3f / 255.0), off.fascia());
        assertEquals("AN", ((Projecting.Disc) named.projecting()).letters());
        assertTrue(named.emblem().any(), "its emblem kept");
        final Signage second = overrides.signage("bay 2", deer);
        final Sign.LitBox lit = assertInstanceOf(Sign.LitBox.class, second.sign());
        assertEquals("Any Name", lit.wording().main(), "its brand's line, then its address's");
        assertFalse(second.emblem().any(), "its emblem cleared");
        assertEquals(mishu.design().signage(), overrides.signage("bay 1", mishu), "a bad line changes nothing");
        assertEquals(mishu.design().signage(), overrides.signage("bay 3", mishu), "nor does a line with a bad field");
        assertEquals(List.of("line 4 names no address there is, bay 2"), overrides.missed(Set.of("Lucky Deer coffee"),
                Set.of("bay 1")));
    }

    @Test
    void aFileThatIsNotThereSaysNothing(@TempDir final Path folder) {
        final Overrides none = new SignsFile(folder.resolve("none.signs")).overrides();
        assertEquals(List.of(), none.problems());
        assertEquals(deer.design().signage(), none.signage("anywhere", deer));
    }

    @Test
    void anOverrideMaySetAnEmblemAndItsColour() {
        final Signage marked = new Overrides(List.of("brand | KOKO | emblem = \uD83C\uDF75 | emblem colour = #00ff00"))
                .signage("anywhere", brands.named("KOKO").orElseThrow());
        assertEquals("\uD83C\uDF75", marked.emblem().glyph());
        assertEquals(new Colour(0, 1, 0), marked.emblem().colour());
    }

    @Test
    void noRealChainsNameIsAmongTheBrands() {
        final List<String> real = List.of("MIXUE", "GUMING", "CHABAIDAO", "AUNTEA", "SHUYI", "YIHETANG", "COCO",
                "CHAGEE", "LUCKIN", "COTTI", "LUCKY CUP", "DAIRY QUEEN", "WALLACE", "TASTIEN", "KFC", "MCDONALD",
                "MEIYIJIA", "LAWSON", "FAMILYMART", "7-ELEVEN", "蜜雪", "古茗", "瑞幸", "库迪", "肯德基", "麦当劳",
                "罗森", "全家", "美宜佳", "沪上阿姨", "书亦", "益禾堂", "霸王茶姬", "华莱士", "塔斯汀");
        for (final Brand brand : brands.all()) {
            final String said = (brand.name() + " " + brand.design().wording().main() + " "
                    + brand.design().wording().second()).toUpperCase(Locale.ROOT);
            real.forEach(name -> assertFalse(said.contains(name), brand.name() + " says " + name));
        }
        assertEquals(30, brands.all().size());
        assertEquals(30, brands.all().stream().map(brand -> brand.name().toLowerCase(Locale.ROOT)).distinct()
                .count());
    }
}
