package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The surveys countries have made of their own ground more finely than the whole Earth is measured, as many as the
 * cache has: every file in a folder beside the Earth's heights whose name says it holds such, as in {@code
 * <whose>-dtm-<how fine>}. Each file says itself where it lies. Their terms are said in ATTRIBUTION.md; nothing of
 * them is in the repository.
 *
 * @param cache where the folders are: {@code -Dsurveys.cache=}, or a folder in the user's home
 */
record FineSurveys(Path cache) {

    private static final String FOLDERS = "*-dtm-*";

    FineSurveys() {
        this(Path.of(System.getProperty("surveys.cache", Path.of(System.getProperty("user.home"), ".innocent-melons",
                "elevation").toString())));
    }

    /**
     * {@code land}, the heights of {@code place} over {@code base} metres, with what has been surveyed of it more
     * finely in it, at points {@code apart} centimetres each way; as it was, where nothing has.
     */
    Heights in(final Heights land, final Place place, final double base, final double apart) {
        Heights now = land;
        for (final Path file : files()) {
            final FineSurvey survey = new FineSurvey(place, base, new SurveyFile(file));
            if (survey.round().isPresent()) {
                now = new Refined(now, survey, survey.round().get(), apart);
            }
        }
        return now;
    }

    private List<Path> files() {
        final List<Path> files = new ArrayList<>();
        if (Files.isDirectory(cache)) {
            try (DirectoryStream<Path> folders = Files.newDirectoryStream(cache, FOLDERS)) {
                for (final Path folder : folders) {
                    try (DirectoryStream<Path> all = Files.newDirectoryStream(folder, "*.tif")) {
                        all.forEach(files::add);
                    }
                }
            } catch (final IOException failed) {
                throw new UncheckedIOException(failed);
            }
        }
        files.sort(null);
        return files;
    }
}
