package melons.innocent.grounds.real;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Fetches a place's ski runs and lifts from OpenStreetMap's public Overpass service into the cache, once, and lists
 * what the cache then holds: each run with its grade, its length and how far our land falls along it, and each lift.
 * The place is said as for the other fetchers ({@code -Dreal.north=} and the rest).
 */
public final class PistesFetch {

    private PistesFetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final Place place = new Place();
        final MappedPistes pistes = new MappedPistes(place);
        if (!pistes.had()) {
            Files.createDirectories(pistes.file().getParent());
            final String box = String.format(Locale.ROOT, "(%.4f,%.4f,%.4f,%.4f)", pistes.south(), pistes.west(),
                    pistes.north(), pistes.east());
            final String asked = "[out:json][timeout:120];(way[\"piste:type\"]" + box + ";way[\"aerialway\"]" + box
                    + ";);out geom;";
            try (HttpClient client = HttpClient.newHttpClient()) {
                final HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(
                        "https://overpass-api.de/api/interpreter")).header("User-Agent", "pistes-fetch")
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString("data=" + URLEncoder.encode(asked,
                                StandardCharsets.UTF_8))).build(), HttpResponse.BodyHandlers.ofString(
                                        StandardCharsets.UTF_8));
                if (answer.statusCode() != 200) {
                    System.out.println("refused: " + answer.statusCode());
                    return;
                }
                Files.writeString(pistes.file(), answer.body(), StandardCharsets.UTF_8);
            }
        }
        final Elevation land = new Elevation();
        for (final MappedPistes.Mapped mapped : pistes.all()) {
            final MappedWaters.At top = mapped.points().getFirst();
            final MappedWaters.At foot = mapped.points().getLast();
            System.out.println(String.format(Locale.ROOT, "%-8s %-14s %6.0f m  from %5.0f m to %5.0f m  %s",
                    mapped.sort(), mapped.kind(), mapped.length(place), land.metres(top.north(), top.east()),
                    land.metres(foot.north(), foot.east()), mapped.name()));
        }
    }
}
