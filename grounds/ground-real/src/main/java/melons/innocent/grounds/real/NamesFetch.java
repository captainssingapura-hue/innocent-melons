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
 * Fetches the peaks OpenStreetMap has within the place asked for into the names' cache, from the public Overpass
 * service: {@code -Dground.main=NamesFetch}, with the options a real place's walk takes. It asks for the peaks
 * between the place's corners and sends nothing else. What it has already it leaves.
 */
public final class NamesFetch {

    private NamesFetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final Names names = new Names(new Place());
        if (names.had()) {
            System.out.println("had already: " + names.file());
            return;
        }
        Files.createDirectories(names.file().getParent());
        final String asked = String.format(Locale.ROOT, "[out:json][timeout:90];node[\"natural\"=\"peak\"]"
                + "(%.4f,%.4f,%.4f,%.4f);out;", names.south(), names.west(), names.north(), names.east());
        try (HttpClient client = HttpClient.newHttpClient()) {
            final HttpResponse<String> answer = client.send(HttpRequest.newBuilder(URI.create(
                    "https://overpass-api.de/api/interpreter")).header("User-Agent", "peaks-fetch")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString("data=" + URLEncoder.encode(asked,
                            StandardCharsets.UTF_8))).build(), HttpResponse.BodyHandlers.ofString(
                                    StandardCharsets.UTF_8));
            if (answer.statusCode() != 200) {
                System.out.println("refused: " + answer.statusCode());
                return;
            }
            Files.writeString(names.file(), answer.body(), StandardCharsets.UTF_8);
            System.out.println(answer.statusCode() + " " + names.file() + " " + Files.size(names.file()) + " bytes, "
                    + names.peaks().size() + " peaks");
        }
    }
}
