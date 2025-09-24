package pe.ffernacu.spring_reactor.repo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * NoRepositoryBean: anula cientar funciones que no necesita para su funcionamiento
 * @param <T>
 * @param <ID>
 */
@NoRepositoryBean
public interface IGenericRepository<T, ID> extends ReactiveMongoRepository<T, ID> {
}
