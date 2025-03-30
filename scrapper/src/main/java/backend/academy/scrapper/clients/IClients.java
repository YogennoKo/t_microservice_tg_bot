package backend.academy.scrapper.clients;

import reactor.core.publisher.Mono;

public interface IClients<T> {

    Mono<T> getLastUpdate(String url);

    boolean supports(String url);
}
