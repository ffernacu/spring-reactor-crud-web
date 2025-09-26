package pe.ffernacu.spring_reactor.service;

import org.springframework.data.domain.Pageable;
import pe.ffernacu.spring_reactor.pagination.PageSupport;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IGenericService<T, ID> {
    Mono<T> save(T t);
    Mono<T> update(ID id, T T);
    Flux<T> findAll();
    Mono<T> findById(ID id);
    Mono<Boolean> deleteById(ID id);
    Mono<PageSupport<T>> getPage(Class<T> entityClass, Pageable pageable);
}
