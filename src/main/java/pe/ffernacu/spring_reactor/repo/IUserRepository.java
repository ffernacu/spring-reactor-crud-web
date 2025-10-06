package pe.ffernacu.spring_reactor.repo;

import pe.ffernacu.spring_reactor.model.User;
import reactor.core.publisher.Mono;

public interface IUserRepository extends IGenericRepository<User, String>{
    //@Query("{username : ?1}") //query jqpl
    Mono<User> findOneByUsername(String username); //query derivado
}
