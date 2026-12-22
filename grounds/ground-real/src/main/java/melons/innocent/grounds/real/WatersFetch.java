package melons.innocent.grounds.real;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Fetches the water OpenStreetMap has within the place asked for into the waters' cache, from the public Overpass
 * service, and lists it: {@code -Dground.main=WatersFetch}, with the options a real place's walk takes. It asks for
 * what is water or a waterway between the place's corners and sends nothing else. What it has already it leaves, and
 * lists all the same: each standing water with how much ground it takes up and how high our own land is at its
 * middle, and how much runs.
 */
public final class WatersFetch {

    private WatersFetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final Place place = new Place();
        final MappedWaters waters = new MappedWaters(place);
        if (!waters.had()) {
            Files.createDirectories(waters.file().getParent());
            final String box = String.format(Locale.ROOT, "(%.4f,%.4f,%.4f,%.4f)", waters.south(), waters.west(),
                    waters.north(), waters.east());
            final String asked = "[out:json][timeout:120];(way[\"natural\"=\"water\"]" + box
                    + ";relation[\"natural\"=\"water\"]" + box + ";way[\"waterway\"]" + box + ";);out geom;";
            try (HttpClient client = HttpClient.newHttpClient()) {
                final HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(
                        "https://overpass-api.de/api/interpreter")).header("User-Agent", "waters-fetch")
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("data=" + URLEncoder.encode(asked,
                                StandardCharsets.UTF_8))).build(), HttpResponse.BodyHandlers.ofString(
                                        StandardCharsets.UTF_8));
                if (answer.statusCode() != 200) {
                    System.out.println("refused: " + answer.statusCode());
                    return;
                }
                Files.writeString(waters.file(), answer.body(), StandardCharsets.UTF_8);
                System.out.println(answer.statusCode() + " " + waters.file() + " " + Files.size(waters.file())
                        + " bytes");
            }
        }
        final Elevation elevation = new Elevation();
        final List<MappedWaters.Water> all = waters.all();
        final List<MappedWaters.Water> standing = all.stream().filter(water -> water.lies()
                == MappedWaters.Lies.STANDING).sorted(Comparator.comparingDouble((MappedWaters.Water water) -> -water
                        .area(place))).toList();
        System.out.println(standing.size() + " standing, " + (all.size() - standing.size()) + " running");
        for (final MappedWaters.Water water : standing) {
            final MappedWaters.At middle = water.middle();
            System.out.println(String.format(Locale.ROOT, "%9.0f m2  %.5f N %.5f E  land %5.0f m  %s  %s", water.area(
                    place), middle.north(), middle.east(), elevation.metres(middle.north(), middle.east()), water
                            .sort(), water.name()));
        }
        all.stream().filter(water -> water.lies() == MappedWaters.Lies.RUNNING).map(MappedWaters.Water::sort)
                .distinct().sorted().forEach(sort -> System.out.println(String.format(Locale.ROOT,
                        "%s: %d lines, %.1f km, %d named", sort, all.stream().filter(water -> water.sort().equals(
                                sort)).count(), all.stream().filter(water -> water.sort().equals(sort)).mapToDouble(
                                        water -> water.length(place)).sum() / 1_000, all.stream().filter(water -> water
                                                .sort().equals(sort) && !water.name().isEmpty()).count())));
    }
}
