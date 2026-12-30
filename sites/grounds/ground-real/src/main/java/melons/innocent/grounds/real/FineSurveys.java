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
 * <whose>-dtm-<how fine>}, or {@code -lidar-}. Each file says itself where it lies, and those of a folder that lie side
 * by side are one survey, whole across where they meet. Their terms are said in ATTRIBUTION.md; nothing of
 * them is in the repository.
 *
 * @param cache where the folders are: {@code -Dsurveys.cache=}, or a folder in the user's home
 */
record FineSurveys(Path cache) {

    private static final String FOLDERS = "*-{dtm,lidar}-*";
    private static final String FILES = "*.tif";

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
        for (final SurveySheets sheets : all()) {
            final FineSurvey survey = new FineSurvey(place, base, sheets);
            if (survey.round().isPresent()) {
                now = new Refined(now, survey, survey.round().get(), apart);
            }
        }
        return now;
    }

    private List<SurveySheets> all() {
        final List<SurveySheets> all = new ArrayList<>();
        for (final Path folder : in(cache, FOLDERS)) {
            final List<List<SurveyFile>> surveys = new ArrayList<>();
            for (final Path path : in(folder, FILES)) {
                final SurveyFile file = new SurveyFile(path);
                surveys.stream().filter(survey -> file.besides(survey.getFirst())).findFirst().orElseGet(() -> {
                    surveys.add(new ArrayList<>());
                    return surveys.getLast();
                }).add(file);
            }
            surveys.stream().map(SurveySheets::new).forEach(all::add);
        }
        return all;
    }

    /** What is in a folder that is called so, by name; nothing, where there is no such folder. */
    private List<Path> in(final Path folder, final String called) {
        final List<Path> found = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            try (DirectoryStream<Path> all = Files.newDirectoryStream(folder, called)) {
                all.forEach(found::add);
            } catch (final IOException failed) {
                throw new UncheckedIOException(failed);
            }
        }
        found.sort(null);
        return found;
    }
}
