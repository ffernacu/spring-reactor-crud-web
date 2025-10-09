package pe.ffernacu.spring_reactor.repo;

import org.springframework.data.mongodb.repository.Query;
import pe.ffernacu.spring_reactor.model.Menu;
import reactor.core.publisher.Flux;

public interface IMenuRepository extends IGenericRepository<Menu, String>{

    @Query("{ 'roles' : { $in: ?0 } }")
    Flux<Menu> getMenu(String[] roles);
}
