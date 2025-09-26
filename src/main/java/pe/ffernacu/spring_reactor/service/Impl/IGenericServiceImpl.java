package pe.ffernacu.spring_reactor.service.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import pe.ffernacu.spring_reactor.pagination.PageSupport;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.service.IGenericService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public abstract class IGenericServiceImpl<T, ID> implements IGenericService<T, ID> {

    protected abstract IGenericRepository<T, ID> getGenericRepo();

    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    @Override
    public Mono<T> save(T t) {
        return getGenericRepo().save(t);
    }

    /**
     * flatMap: devuelve el contenido de tipo reactivo mono T
     */
    @Override
    public Mono<T> update(ID id, T t) {
        return getGenericRepo().findById(id).flatMap(m -> getGenericRepo().save(t));
    }

    @Override
    public Flux<T> findAll() {
        return getGenericRepo().findAll();
    }

    @Override
    public Mono<T> findById(ID id) {
        return getGenericRepo().findById(id);
    }

    @Override
    public Mono<Boolean> deleteById(ID id) {
        return getGenericRepo().findById(id)
                .hasElement()
                .flatMap(m -> m ? getGenericRepo().deleteById(id).thenReturn(true): Mono.just(false));
    }

    @Override
    public Mono<PageSupport<T>> getPage(Class<T> entityClass, Pageable pageable) {
        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();

        //Flux<T> data = getGenericRepo().findAll();

        Query query = new Query()
                .skip((long) page * size)
                .limit(size);

        Mono<List<T>> pageData = reactiveMongoTemplate.find(query, entityClass).collectList();
        Mono<Long> total = reactiveMongoTemplate.count(new Query(), entityClass);

        return Mono.zip(pageData, total)
                .map(tuple -> new PageSupport<>(
                        tuple.getT1(),
                        page,
                        size,
                        tuple.getT2()
                ));
    }
}
