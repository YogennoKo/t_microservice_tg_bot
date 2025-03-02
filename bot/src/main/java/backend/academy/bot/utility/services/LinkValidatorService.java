package backend.academy.bot.utility.services;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LinkValidatorService {
    private static final Logger LOGGER = LoggerFactory.getLogger(LinkValidatorService.class);
    private static final List<String> ALLOWED_DOMAINS = List.of("github.com", "stackoverflow.com");

    public static boolean isValidUrl(String url) {
        try {
            LOGGER.info("Validating URL: {}", url);
            URL parsedUrl = new URL(url);
            return ALLOWED_DOMAINS.contains(parsedUrl.getHost());
        } catch (MalformedURLException e) {
            return false;
        }
    }
}

