package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.regions.Mark;
import melons.innocent.earth.regions.OnLand;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Study;

import java.io.IOException;
import java.lang.System.Logger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Studies as the land has them, kept on this computer as text so that they need not be found again: one file to each
 * study. A file found from other borders, heights or rules, or that cannot be read, is made anew. All of them can be
 * thrown away at any time.
 *
 * @param folder where they are kept
 */
public record Kept(Path folder) {

    private static final Logger LOGGER = System.getLogger(Kept.class.getName());

    /** Those in the folder {@code -Dearth.regions=} says, or in the user's home. */
    public Kept() {
        this(Path.of(System.getProperty("earth.regions", System.getProperty("user.home")
                + "/.innocent-melons/earth-regions")));
    }

    /** A study on an Earth as high as {@code relief}: out of its file, or found and then kept there. */
    public OnLand of(final Study drawn, final Relief relief) {
        final String mark = new Mark(drawn, relief).said();
        final Optional<OnLand> before = read(drawn).filter(told -> told.mark().equals(mark)).map(Told::land);
        if (before.isPresent()) {
            final OnLand land = new OnLand(fitted(drawn, before.get().study().borders()), before.get().cells());
            if (!land.study().equals(before.get().study())) {
                // something is told otherwise now, but nothing lies elsewhere
                write(land, mark);
            }
            return land;
        }
        final OnLand land = new OnLand(drawn, relief);
        if (land.gaps().isEmpty()) {
            write(land, mark);
        }
        return land;
    }

    /** The file of a study. */
    Path file(final Study study) {
        return folder.resolve(study.name().chars().mapToObj(one -> Character.isLetterOrDigit(one) ? Character.toString(
                Character.toLowerCase(one)) : "-").collect(Collectors.joining()) + ".txt");
    }

    /** What is told of the study now, with its borders where they were found. */
    private Study fitted(final Study drawn, final List<Border> found) {
        return new Study(drawn.name(), drawn.said(), drawn.middle(), drawn.wide(), IntStream.range(0, found.size())
                .mapToObj(one -> new Border(drawn.borders().get(one).name(), drawn.borders().get(one).follows(), drawn
                        .borders().get(one).over(), found.get(one).line())).toList(), drawn.regions(), drawn.places(),
                drawn.read());
    }

    private Optional<Told> read(final Study study) {
        final Path file = file(study);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            final Told told = new FromText(Files.readString(file)).told();
            final Study there = told.land().study();
            return Optional.of(told).filter(one -> there.borders().size() == study.borders().size() && there.regions()
                    .size() == study.regions().size());
        } catch (final IOException | IllegalArgumentException broken) {
            LOGGER.log(Logger.Level.WARNING, "regions kept in " + file + " are found again", broken);
            return Optional.empty();
        }
    }

    /** Written beside its place first, so that no half of a file is ever there. Without it all goes on, but slower. */
    private void write(final OnLand land, final String mark) {
        try {
            Files.createDirectories(folder);
            final Path part = Files.createTempFile(folder, "regions", ".part");
            Files.writeString(part, new AsText(land, mark).text());
            Files.move(part, file(land.study()), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (final IOException failed) {
            LOGGER.log(Logger.Level.WARNING, "regions could not be kept in " + folder, failed);
        }
    }
}
