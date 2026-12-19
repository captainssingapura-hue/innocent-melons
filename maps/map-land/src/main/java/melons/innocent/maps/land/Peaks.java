package melons.innocent.maps.land;

import javafx.scene.paint.Color;
import melons.innocent.grounds.core.Summits;
import melons.innocent.grounds.walk.Naming;
import melons.innocent.grounds.works.Base;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * A land's peaks: its summits, found from its own height as the signs over them are, each by the name whoever names
 * them has for it and the height it is known by, or else by the land's; and the named places besides that are no
 * summits. The higher first, so that theirs are the names there is room for.
 *
 * @param named    those with a name
 * @param nameless summits nobody has named
 */
public record Peaks(List<Spot> named, List<Spot> nameless) implements Layer {

    private static final double METRE = 100;
    private static final Color INK = Color.web("#22303c");
    private static final Color PEAK = Color.web("#a3341f");
    /** How near the map must be for the nameless to be shown. */
    private static final double NEAR = 0.045;
    private static final double OVER = 14;
    private static final double SIZE = 4.5;

    public Peaks {
        named = List.copyOf(named);
        nameless = List.copyOf(nameless);
    }

    /** The peaks of {@code base}, named by {@code naming}, and {@code besides} them those places not named yet. */
    public Peaks(final Base base, final Naming naming, final List<Spot> besides) {
        this(new Found(base, naming, besides));
    }

    private Peaks(final Found found) {
        this(found.named, found.nameless);
    }

    /** What there is, told apart. */
    private static final class Found {

        private final List<Spot> named = new ArrayList<>();
        private final List<Spot> nameless = new ArrayList<>();

        Found(final Base base, final Naming naming, final List<Spot> besides) {
            final Set<String> names = new HashSet<>();
            for (final Summits.Summit summit : new Summits(base.natural()).all()) {
                final Optional<Naming.Name> name = naming.of(summit).filter(one -> !one.name().isBlank());
                final double metres = (summit.high() + base.called().datum()) / METRE;
                final Spot spot = new Spot(name.map(Naming.Name::name).orElse(""), summit.across() / METRE,
                        summit.along() / METRE, name.map(Naming.Name::metres).filter(OptionalDouble::isPresent)
                        .orElse(OptionalDouble.of(metres)));
                (name.isPresent() ? named : nameless).add(spot);
                names.add(spot.name());
            }
            besides.stream().filter(spot -> !names.contains(spot.name())).forEach(named::add);
            named.sort(Comparator.comparingDouble((Spot spot) -> spot.metres().orElse(0)).reversed());
        }
    }

    @Override
    public String name() {
        return "Peaks";
    }

    @Override
    public void draw(final Sheet sheet) {
        final boolean near = sheet.at().scale() >= NEAR;
        if (near) {
            nameless.forEach(spot -> marked(sheet, spot, INK));
        }
        named.forEach(spot -> marked(sheet, spot, PEAK));
        // a peak there is no room to write the name of is marked all the same, so that it is looked at nearer
        named.forEach(spot -> written(sheet, spot, 13, true));
        if (near) {
            nameless.forEach(spot -> written(sheet, spot, 10.5, false));
        }
    }

    private void marked(final Sheet sheet, final Spot spot, final Color colour) {
        final double across = sheet.across(spot.x());
        final double down = sheet.down(spot.z());
        if (sheet.sees(across, down, SIZE)) {
            sheet.on().setFill(colour);
            sheet.on().fillPolygon(new double[] {across - SIZE, across, across + SIZE}, new double[] {down + SIZE * 0.7,
                down - SIZE, down + SIZE * 0.7}, 3);
        }
    }

    private void written(final Sheet sheet, final Spot spot, final double size, final boolean bold) {
        final String high = spot.metres().isPresent() ? String.format("%.0f", spot.metres().getAsDouble()) : "";
        sheet.write((spot.name() + " " + high).trim(), sheet.across(spot.x()), sheet.down(spot.z()) - OVER, 0, size,
                bold, INK);
    }
}
