package melons.innocent.grounds.real;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fetches into the cache whatever elevation files a place needs and the cache has not, from the Copernicus DEM's
 * public store: {@code mvn -pl ground-real exec:java -Dground.main=Fetch}. Each is some 40 MB. Nothing fetched is ever
 * put in the repository; ATTRIBUTION.md beside this module says whose the data is.
 */
public final class Fetch {

    private Fetch() {
    }

    public static void main(final String[] args) throws IOException, InterruptedException {
        final Elevation elevation = new Elevation();
        final Place place = new Place();
        Files.createDirectories(elevation.cache());
        try (HttpClient client = HttpClient.newHttpClient()) {
            for (int north = place.southmost(); north <= place.northmost(); north++) {
                for (int east = place.westmost(); east <= place.eastmost(); east++) {
                    final String name = elevation.named(north, east);
                    final Path file = elevation.cache().resolve(name + ".tif");
                    if (elevation.has(north, east)) {
                        System.out.println("had already: " + file);
                    } else {
                        final HttpResponse<Path> answer = client.send(HttpRequest.newBuilder(URI.create(
                                "https://copernicus-dem-30m.s3.amazonaws.com/" + name + "/" + name + ".tif")).build(),
                                HttpResponse.BodyHandlers.ofFile(file));
                        System.out.println(answer.statusCode() + " " + file + " " + Files.size(file) + " bytes");
                    }
                }
            }
        }
    }
}
