package backend.academy.scrapper.clients;

import reactor.core.publisher.Mono;
import java.time.Instant;

public interface IClients {

    Mono<Instant> getLastUpdate(String url);

    boolean supports(String url);
}
