package pe.ffernacu.spring_reactor.service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import pe.ffernacu.spring_reactor.model.Role;
import pe.ffernacu.spring_reactor.model.User;
import pe.ffernacu.spring_reactor.repo.IGenericRepository;
import pe.ffernacu.spring_reactor.repo.IRoleRepository;
import pe.ffernacu.spring_reactor.repo.IUserRepository;
import pe.ffernacu.spring_reactor.service.IUserService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends IGenericServiceImpl<User, String> implements IUserService {

    private final IUserRepository iUserRepository;
    private final IRoleRepository iRoleRepository;
    private final BCryptPasswordEncoder bCrypt;

    @Override
    public Mono<User> saveHash(User user) {
        user.setPassword(bCrypt.encode(user.getPassword()));
        return iUserRepository.save(user);
    }

    @Override
    public Mono<pe.ffernacu.spring_reactor.security.User> searchByUser(String username) {
        return iUserRepository.findOneByUsername(username)
                .zipWhen(user -> Flux
                                .fromIterable(user.getRoles())
                                .flatMap(role -> iRoleRepository.findById(role.getId()).map(Role::getName))
                        .collectList())
                .map(tuple -> {
                    User user = tuple.getT1();
                    List<String> rolesList = tuple.getT2();

                    return new pe.ffernacu.spring_reactor.security.User(
                            user.getUsername(),
                            user.getPassword(),
                            rolesList,
                            user.isStatus()
                    );
                });
    }

    @Override
    protected IGenericRepository<User, String> getGenericRepo() {
        return iUserRepository;
    }
}
