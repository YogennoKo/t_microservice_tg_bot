package backend.academy.bot.utility.services;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LinkValidatorService {

    private static final List<String> ALLOWED_DOMAINS = List.of("github.com", "stackoverflow.com");

    public static boolean isValidUrl(String url) {
        try {
            log.info("Validating URL: {}", url);
            URL parsedUrl = new URL(url);
            return ALLOWED_DOMAINS.contains(parsedUrl.getHost());
        } catch (MalformedURLException e) {
            return false;
        }
    }
}
