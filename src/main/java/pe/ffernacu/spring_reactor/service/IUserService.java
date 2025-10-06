package pe.ffernacu.spring_reactor.service;

import pe.ffernacu.spring_reactor.model.User;
import reactor.core.publisher.Mono;

public interface IUserService extends IGenericService<User, String>{
    Mono<User> saveHash(User user);
    Mono<pe.ffernacu.spring_reactor.security.User> searchByUser(String username);
}
