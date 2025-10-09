package pe.ffernacu.spring_reactor.service;

import pe.ffernacu.spring_reactor.model.Menu;
import reactor.core.publisher.Flux;

public interface IMenuService extends IGenericService<Menu, String>{

    Flux<Menu> getMenus(String[] roles);
}
