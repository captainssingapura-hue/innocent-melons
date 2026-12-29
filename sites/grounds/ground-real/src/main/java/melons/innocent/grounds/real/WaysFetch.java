package melons.innocent.grounds.real;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Fetches the roads, railways, airfields, racing circuits and plantations OpenStreetMap has within the place asked for
 * into the ways' cache, from the public Overpass service: {@code -Dground.main=WaysFetch}, with the options a real
 * place's walk takes. It asks for what is between the place's corners and sends nothing else. What it has already it
 * leaves.
 */
public final class WaysFetch {

    private WaysFetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final MappedWays ways = new MappedWays(new Place());
        if (ways.had()) {
            System.out.println("had already: " + ways.file());
            return;
        }
        Files.createDirectories(ways.file().getParent());
        final String box = ways.corners("(%.4f,%.4f,%.4f,%.4f)");
        final String asked = "[out:json][timeout:150];(way[\"highway\"]" + box + ";way[\"railway\"=\"rail\"]" + box
                + ";way[\"aeroway\"]" + box + ";relation[\"aeroway\"]" + box + ";way[\"leisure\"=\"sports_centre\"]"
                + box + ";way[\"landuse\"=\"raceway\"]" + box + ";way[\"landuse\"=\"orchard\"]" + box
                + ";relation[\"landuse\"=\"orchard\"]" + box + ";);out geom;";
        try (HttpClient client = HttpClient.newHttpClient()) {
            final HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(
                    "https://overpass-api.de/api/interpreter")).header("User-Agent", "ways-fetch")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString("data=" + URLEncoder.encode(asked,
                            StandardCharsets.UTF_8))).build(), HttpResponse.BodyHandlers.ofString(
                                    StandardCharsets.UTF_8));
            if (answer.statusCode() != 200) {
                System.out.println("refused: " + answer.statusCode());
                return;
            }
            Files.writeString(ways.file(), answer.body(), StandardCharsets.UTF_8);
            System.out.println(answer.statusCode() + " " + ways.file() + " " + Files.size(ways.file()) + " bytes, "
                    + ways.all().size() + " ways");
        }
    }
}
