package pe.ffernacu.spring_reactor.service.Impl;

import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.service.IGenericService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public abstract class IGenericServiceImpl<T, ID> implements IGenericService<T, ID> {

    protected abstract IGenericRepository<T, ID> getGenericRepo();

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
}
