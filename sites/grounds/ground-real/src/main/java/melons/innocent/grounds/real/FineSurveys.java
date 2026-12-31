package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Refined;
import melons.innocent.grounds.core.Refining;
import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.HeightGrid;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
     * What has been surveyed more finely of {@code land}, the heights of {@code place} over {@code base} metres, as
     * grids to be put in it one after another, their points {@code apart} centimetres each way.
     */
    FinerHeights in(final Heights land, final Place place, final double base, final double apart) {
        final List<HeightGrid> grids = new ArrayList<>();
        Heights now = land;
        for (final SurveySheets sheets : all()) {
            final FineSurvey survey = new FineSurvey(place, base, sheets);
            if (survey.round().isPresent()) {
                grids.add(new Refining(now, survey, survey.round().get(), apart).grid(base));
                now = new Refined(now, grids.getLast());
            }
        }
        return new FinerHeights(grids);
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
