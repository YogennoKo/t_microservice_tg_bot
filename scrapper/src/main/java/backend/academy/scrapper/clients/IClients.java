package backend.academy.scrapper.clients;

import java.time.Instant;
import reactor.core.publisher.Mono;

public interface IClients {

    Mono<Instant> getLastUpdate(String url);

    boolean supports(String url);
}
