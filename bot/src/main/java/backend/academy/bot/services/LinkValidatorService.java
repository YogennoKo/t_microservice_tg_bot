package backend.academy.bot.services;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

public class LinkValidatorService {

    private static final List<String> ALLOWED_DOMAINS = List.of("github.com", "stackoverflow.com");

    public static boolean isValidUrl(String url) {
        try {
            URL parsedUrl = new URL(url);
            return ALLOWED_DOMAINS.contains(parsedUrl.getHost());
        } catch (MalformedURLException e) {
            return false;
        }
    }
}

