import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TagCounter {
    private static final Logger log = LogManager.getLogger("tagcounter");

    private static final Pattern TAG_PATTERN =
            Pattern.compile("<\\s*([a-zA-Z][a-zA-Z0-9:-]*)\\b");

    public static Map<String, Integer> countTags(String url) throws IOException, InterruptedException {
        log.info("Downloading HTML: {}", url);

        String html = download(url);

        Matcher m = TAG_PATTERN.matcher(html);
        Map<String, Integer> freq = new HashMap<>();

        while (m.find()) {
            String tag = m.group(1).toLowerCase(Locale.ROOT);
            if (tag.equals("!doctype") || tag.equals("!--")) continue;
            freq.merge(tag, 1, Integer::sum);
        }

        log.debug("Unique tags counted: {}", freq.size());
        return freq;
    }

    public static void printLexicographic(Map<String, Integer> freq) {
        new TreeMap<>(freq).forEach((tag, count) ->
                System.out.printf("%-20s : %d%n", tag, count)
        );
    }

    public static void printByFrequency(Map<String, Integer> freq) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(freq.entrySet());
        list.sort(Comparator
                .comparingInt((Map.Entry<String, Integer> e) -> e.getValue())
                .thenComparing(Map.Entry::getKey));

        for (var e : list) {
            System.out.printf("%-20s : %d%n", e.getKey(), e.getValue());
        }
    }

    private static String download(String url) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        log.debug("HTTP status: {}", resp.statusCode());

        if (resp.statusCode() >= 400) {
            log.warn("HTTP error {} while downloading {}", resp.statusCode(), url);
            throw new IOException("HTTP помилка: " + resp.statusCode());
        }
        return resp.body();
    }
}
