package backend.academy.bot.utility.services;

import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LinkValidatorService {

    private static final Pattern GITHUB_PATTERN =
            Pattern.compile("https://github.com/([^/]+)/([^/]+)/(pull|issues)/(\\d+)");
    private static final Pattern STACK_OVERFLOW_PATTERN =
            Pattern.compile("https://stackoverflow.com/questions/(\\d+)(/.*)?");

    public static boolean isValidUrl(String url) {
        log.info("Validating URL: {}", url);
        return GITHUB_PATTERN.matcher(url).matches()
                || STACK_OVERFLOW_PATTERN.matcher(url).matches();
    }
}
