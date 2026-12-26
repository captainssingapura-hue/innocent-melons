package melons.innocent.grounds.views;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

/**
 * A browser run with no window, to take one picture of one page: it is started, told to open the page, left as long
 * as the page takes to draw, asked for what is on its screen, and stopped. One point of the page is one point of the
 * picture, whatever the screen is set to. The page's own controls are hidden first, its credit line left. The browser is Chrome or Edge where they are usually installed, or
 * whatever {@code -Dviews.browser=} names. It signs in to nothing and keeps its own empty profile.
 *
 * @param wide  how wide its window is, in points
 * @param high  how high
 * @param waits how long a page is left to draw, in milliseconds
 */
public record Headless(int wide, int high, long waits) {

    private static final int PORT = 9_417;
    /**
     * What the page is told before its picture is taken: whatever is laid over what it draws on is hidden, its search
     * box, buttons and side bar, but for what lies along its very foot, where a map says whose its pictures are.
     */
    private static final String BARED = "for (const one of document.body.querySelectorAll('*')) {"
            + " if (one.tagName === 'CANVAS' || one.querySelector('canvas')) { continue; }"
            + " const box = one.getBoundingClientRect();"
            + " one.style.visibility = box.height > 0 && box.height <= 30 && box.top >= innerHeight - 32"
            + " ? 'visible' : 'hidden'; }";

    /** A window of 1,600 by 1,000, a page left 13 seconds. */
    public Headless() {
        this(1_600, 1_000, 13_000);
    }

    /** The browser's program, if one is found. */
    public Path browser() {
        final String named = System.getProperty("views.browser");
        return (named != null ? List.of(named) : List.of("C:/Program Files/Google/Chrome/Application/chrome.exe",
                "C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe",
                "C:/Program Files/Microsoft/Edge/Application/msedge.exe")).stream().map(Path::of)
                .filter(Files::isRegularFile).findFirst().orElseThrow(() -> new IllegalStateException(
                        "no browser was found to run with no window: name one with -Dviews.browser="));
    }

    /** What the page at {@code address} shows once it has drawn, as a PNG's bytes. */
    public byte[] pictured(final String address, final Path profile) throws IOException, InterruptedException {
        final Process running = new ProcessBuilder(browser().toString(), "--headless=new", "--no-first-run",
                "--user-data-dir=" + profile, "--window-size=" + wide + "," + high,
                "--force-device-scale-factor=1", "--hide-scrollbars", "--enable-gpu", "--ignore-gpu-blocklist",
                "--remote-debugging-port=" + PORT, "about:blank").redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        try (HttpClient client = HttpClient.newHttpClient()) {
            final Talking talking = new Talking();
            final WebSocket socket = client.newWebSocketBuilder().buildAsync(URI.create(socket(client)), talking)
                    .join();
            talking.asked(socket, 1, "Page.enable", "{}");
            talking.asked(socket, 2, "Page.navigate", "{\"url\":\"" + address + "\"}");
            Thread.sleep(waits);
            talking.asked(socket, 3, "Runtime.evaluate", "{\"expression\":\"" + BARED + "\"}");
            Thread.sleep(1_500);
            final String answered = talking.asked(socket, 4, "Page.captureScreenshot", "{\"format\":\"png\"}");
            socket.sendClose(WebSocket.NORMAL_CLOSURE, "done");
            final int from = answered.indexOf("\"data\":\"");
            if (from < 0) {
                throw new IOException("the browser gave no picture: " + answered.substring(0, Math.min(200,
                        answered.length())));
            }
            return Base64.getDecoder().decode(answered.substring(from + 8, answered.indexOf('"', from + 8)));
        } finally {
            running.destroy();
            running.waitFor(5, TimeUnit.SECONDS);
        }
    }

    /** Where the browser's page is talked to: asked of the browser until it answers, for twenty seconds. */
    private String socket(final HttpClient client) throws IOException, InterruptedException {
        for (int tried = 0; tried < 40; tried++) {
            Thread.sleep(500);
            try {
                final String listed = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + PORT
                        + "/json")).build(), HttpResponse.BodyHandlers.ofString()).body();
                final int page = listed.indexOf("\"type\": \"page\"");
                final int from = listed.indexOf("\"webSocketDebuggerUrl\": \"", Math.max(0, page));
                if (page >= 0 && from >= 0) {
                    return listed.substring(from + 25, listed.indexOf('"', from + 25));
                }
            } catch (final IOException notYet) {
                // the browser is not listening yet
            }
        }
        throw new IOException("the browser did not start listening");
    }

    /** What the browser says back, gathered piece by piece, each answer handed to whoever asked by its number. */
    private static final class Talking implements WebSocket.Listener {

        private final StringBuilder gathered = new StringBuilder();
        private final java.util.Map<Integer, CompletableFuture<String>> waiting =
                new java.util.concurrent.ConcurrentHashMap<>();

        String asked(final WebSocket socket, final int number, final String method, final String with) {
            final CompletableFuture<String> answer = new CompletableFuture<>();
            waiting.put(number, answer);
            socket.sendText("{\"id\":" + number + ",\"method\":\"" + method + "\",\"params\":" + with + "}", true)
                    .join();
            return answer.orTimeout(60, TimeUnit.SECONDS).join();
        }

        @Override
        public CompletionStage<?> onText(final WebSocket socket, final CharSequence data, final boolean last) {
            gathered.append(data);
            if (last) {
                final String whole = gathered.toString();
                gathered.setLength(0);
                waiting.forEach((number, answer) -> {
                    if (whole.startsWith("{\"id\":" + number + ",")) {
                        answer.complete(whole);
                    }
                });
            }
            socket.request(1);
            return null;
        }
    }
}
